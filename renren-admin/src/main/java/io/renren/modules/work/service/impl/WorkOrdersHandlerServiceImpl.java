package io.renren.modules.work.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.renren.common.page.PageData;
import io.renren.common.service.impl.CrudServiceImpl;
import io.renren.modules.work.dao.DrinkingWaterSourceDao;
import io.renren.modules.work.dao.WorkOrdersDao;
import io.renren.modules.work.dao.AddressDictDao;
import io.renren.modules.work.dto.WorkOrdersDTO;
import io.renren.modules.work.entity.DrinkingWaterSourceEntity;
import io.renren.modules.work.entity.WorkOrdersEntity;
import io.renren.modules.work.entity.AddressDictEntity;
import io.renren.modules.work.service.WorkOrdersHandlerService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class WorkOrdersHandlerServiceImpl
        extends CrudServiceImpl<WorkOrdersDao, WorkOrdersEntity, WorkOrdersDTO>
        implements WorkOrdersHandlerService {

    @Resource
    private AddressDictDao addressDictDao;

    @Resource
    private DrinkingWaterSourceDao drinkingWaterSourceDao;

    @Resource
    private WorkOrdersDao workOrdersDao;

    @Override
    public QueryWrapper<WorkOrdersEntity> getWrapper(Map<String, Object> params){
        String acceptNo = (String)params.get("acceptNo");
        QueryWrapper<WorkOrdersEntity> wrapper = new QueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(acceptNo), "accept_no", acceptNo);


        return wrapper;
    }
    @Override
    public PageData<WorkOrdersDTO> page(Map<String, Object> params) {
        IPage<WorkOrdersEntity> page = baseDao.selectPage(getPage(params, "id", true),
                getWrapper(params)
        );

        return getPageData(page, WorkOrdersDTO.class);
    }
    /* ================= 定时任务调用 ================= */
    // === 在类成员变量区域添加 ===
// 预编译正则：匹配空白字符
    private static final Pattern PATTERN_WHITESPACE = Pattern.compile("\\s+");
    // 预编译正则：匹配云南省前缀
    private static final Pattern PATTERN_PREFIX_YUNNAN = Pattern.compile("^云南省?");


    private Map<String, String> zoneMap = new HashMap<>();

    @PostConstruct
    public void initZoneMap() {
        this.zoneMap = buildZoneMapFromDict();
    }
    private Map<String, String> buildZoneMapFromDict() {

        Map<String, String> result = new HashMap<>();

        // 1. 找所有“疑似功能区”的节点（不限定 level）
        List<AddressDictEntity> zoneCandidates =
                addressDictDao.selectList(
                        new LambdaQueryWrapper<AddressDictEntity>()
                                .and(w -> w
                                        .like(AddressDictEntity::getKeyword, "经开")
                                        .or().like(AddressDictEntity::getKeyword, "开发")
                                        .or().like(AddressDictEntity::getKeyword, "高新")
                                        .or().like(AddressDictEntity::getKeyword, "度假")
                                        .or().like(AddressDictEntity::getKeyword, "新区")
                                        .or().like(AddressDictEntity::getKeyword, "工业园")
                                )
                );

        if (CollUtil.isEmpty(zoneCandidates)) {
            return result;
        }

        for (AddressDictEntity zone : zoneCandidates) {

            // 2. 找它下面的街道
            List<AddressDictEntity> towns =
                    addressDictDao.selectByParentCode(zone.getCode());

            if (CollUtil.isEmpty(towns)) {
                continue;
            }

            // 3. 看这些街道最终落在哪个“区县”
            Map<String, Long> districtCounter =
                    towns.stream()
                            .collect(Collectors.groupingBy(
                                    AddressDictEntity::getParentCode,
                                    Collectors.counting()
                            ));

            Map.Entry<String, Long> max =
                    districtCounter.entrySet().stream()
                            .max(Map.Entry.comparingByValue())
                            .orElse(null);

            if (max == null) continue;

            long total = towns.size();
            long dominant = max.getValue();

            // 4. 90% 规则，避免误判
            if (dominant * 1.0 / total < 0.9) {
                continue;
            }

            AddressDictEntity district =
                    addressDictDao.selectByCode(max.getKey());

            if (district == null || district.getLevel() != 2) {
                continue;
            }

            // 5. 生成映射：功能区词 → 区县全名
            String zoneKeyword = normalizeZoneKeyword(zone.getKeyword());
            result.put(zoneKeyword, district.getFullName());
        }

        return result;
    }
    public void clearYunnanProvincialCity() {
        UpdateWrapper<WorkOrdersEntity> uw = new UpdateWrapper<>();
        uw.eq("event_city", "云南省级").set("event_city", null);
        baseDao.update(null, uw);
    }
    private String normalizeZoneKeyword(String keyword) {
        if (StrUtil.isBlank(keyword)) return null;

        return keyword
                .replace("市", "")
                .replace("自治州", "")
                .replace("地区", "");
    }
    // === 优化 normalizeFunctionalZone 方法 ===
    private String normalizeFunctionalZone(String addr) {
        if (StrUtil.isBlank(addr) || CollUtil.isEmpty(zoneMap)) {
            return addr;
        }

        // 优化点：每次都遍历 Map 效率尚可（因功能区数量不多），但必须保证顺序。
        // 建议在 initZoneMap 构建 result 时，就使用 LinkedHashMap 并排好序，
        // 或者在这里做一次 Keys 的排序缓存（为了代码简洁，这里展示逻辑流）：

        // 1. 获取所有 Key 并按长度降序排序（长的在前）
        // 注意：为了性能，建议将 sortedKeys 做成类的成员变量缓存起来，不要每次调用都 sort
        List<String> sortedKeys = zoneMap.keySet().stream()
                .sorted((a, b) -> b.length() - a.length())
                .collect(Collectors.toList());

        String tempAddr = addr;
        for (String key : sortedKeys) {
            if (tempAddr.contains(key)) {
                String targetDistrict = zoneMap.get(key);

                // 2. 只有当替换后的词不仅仅是重复同一个词时才替换
                // (防止：经开区 -> 官渡区，但原句本来就是 "官渡区经开区...")
                // 简单策略：直接替换
                tempAddr = tempAddr.replace(key, targetDistrict);

                // 3. 找到一个匹配后，通常建议停止，防止多重映射造成混乱
                // (例如：既匹配了"经开区"又匹配了"工业园"，导致地址乱套)
                // 根据业务需求，通常 break 是更安全的选择
                break;
            }
        }
        return tempAddr;
    }


    @Transactional
    @Override
    public int batchFillEventDistrict() {

        LambdaQueryWrapper<WorkOrdersEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(WorkOrdersEntity::getDetailedAddress)
                .and(w -> w
                        .isNull(WorkOrdersEntity::getEventCity)
                        .or()
                        .isNull(WorkOrdersEntity::getEventDistrict)
                        .or()
                        .isNull(WorkOrdersEntity::getEventTown)
                );

        List<WorkOrdersEntity> list = baseDao.selectList(wrapper);
        if (CollUtil.isEmpty(list)) {
            return 0;
        }

        List<AddressDictEntity> cityList = addressDictDao.selectByLevel(1);
        List<AddressDictEntity> districtList = addressDictDao.selectByLevel(2);

        // 构建 cityMap 和 districtByCityMap 用于快速查找
        Map<String, AddressDictEntity> cityKeywordMap = cityList.stream()
                .collect(Collectors.toMap(AddressDictEntity::getKeyword, Function.identity(), (a, b) -> a));

        Map<String, List<AddressDictEntity>> districtByParentCode = districtList.stream()
                .collect(Collectors.groupingBy(AddressDictEntity::getParentCode));

        int updated = 0;

        for (WorkOrdersEntity entity : list) {
            String originalAddr = entity.getDetailedAddress();
            if (StrUtil.isBlank(originalAddr)) continue;

            String cleanAddr = PATTERN_WHITESPACE.matcher(originalAddr).replaceAll("");
            cleanAddr = PATTERN_PREFIX_YUNNAN.matcher(cleanAddr).replaceAll("");

//  新增：功能区归一化（在解析前）
            cleanAddr = normalizeFunctionalZone(cleanAddr);

            AddressParseResult result = parseAddressEnhanced(
                    cleanAddr,
                    cityList,
                    districtList,
                    cityKeywordMap,
                    districtByParentCode,
                    entity.getEventCity() // 传入已有 city 辅助解析
            );

            boolean needUpdate = false;

            if (StrUtil.isNotBlank(result.city) && StrUtil.isBlank(entity.getEventCity())) {
                entity.setEventCity(result.city);
                needUpdate = true;
            }
            if (StrUtil.isNotBlank(result.district) && StrUtil.isBlank(entity.getEventDistrict())) {
                entity.setEventDistrict(result.district);
                needUpdate = true;
            }
            if (StrUtil.isNotBlank(result.town) && StrUtil.isBlank(entity.getEventTown())) {
                entity.setEventTown(result.town);
                needUpdate = true;
            }
            if(StrUtil.isNotBlank(entity.getDetailedAddress()) && entity.getDetailedAddress().equals("云南省滇中产业新区空港新区")) {
                entity.setEventCity("昆明市");
                entity.setEventDistrict("官渡区");
                entity.setEventTown("大板桥街道");
                needUpdate = true;
            }
            if (needUpdate) {
                baseDao.updateById(entity);
                updated++;
            }
        }
        this.clearYunnanProvincialCity();
        return updated;
    }

    /* ================= 增强版地址解析 ================= */
    private AddressParseResult parseAddressEnhanced(
            String addr,
            List<AddressDictEntity> cityList,
            List<AddressDictEntity> districtList,
            Map<String, AddressDictEntity> cityKeywordMap,
            Map<String, List<AddressDictEntity>> districtByParentCode,
            String existingEventCity) {

        if (StrUtil.isBlank(addr)) {
            return new AddressParseResult(null, null, null);
        }

        AddressDictEntity matchedCity = null;
        AddressDictEntity matchedDistrict = null;
        AddressDictEntity matchedTown = null;

        // === 1. 优先：从 detailed_address 中匹配区县（含功能区）===
        matchedDistrict = districtList.stream()
                .filter(d -> addr.contains(d.getKeyword()))
                .sorted((a, b) -> b.getKeyword().length() - a.getKeyword().length())
                .findFirst()
                .orElse(null);

        if (matchedDistrict != null) {
            // 由区县反推城市
            for (AddressDictEntity c : cityList) {
                if (c.getCode().equals(matchedDistrict.getParentCode())) {
                    matchedCity = c;
                    break;
                }
            }
        }

        // === 2. 如果还没匹配到 city，尝试直接匹配 city ===
        if (matchedCity == null) {
            matchedCity = cityList.stream()
                    .filter(c -> addr.contains(c.getKeyword()))
                    .sorted((a, b) -> b.getKeyword().length() - a.getKeyword().length())
                    .findFirst()
                    .orElse(null);
        }

        // === 3. 【新增】如果 detailed_address 没匹配到 district，但已有 eventCity，则在该 city 下匹配 district ===
        if (matchedDistrict == null && StrUtil.isNotBlank(existingEventCity)) {
            // 提取 city keyword（如 "昆明市" -> "昆明"）
            String cityKeyword = existingEventCity
                    .replace("市", "")
                    .replace("自治州", "")
                    .replace("地区", "");

            AddressDictEntity knownCity = cityKeywordMap.get(cityKeyword);
            if (knownCity != null) {
                // 在该 city 下的所有 district 中匹配
                List<AddressDictEntity> districtsInCity = districtByParentCode.get(knownCity.getCode());
                if (CollUtil.isNotEmpty(districtsInCity)) {
                    matchedDistrict = districtsInCity.stream()
                            .filter(d -> addr.contains(d.getKeyword()))
                            .sorted((a, b) -> b.getKeyword().length() - a.getKeyword().length())
                            .findFirst()
                            .orElse(null);
                    // 若匹配成功，city 就用已知的
                    if (matchedDistrict != null) {
                        matchedCity = knownCity;
                    }
                }
            }
        }

        // === 4. 匹配乡镇（仅当 district 已知）===
        if (matchedDistrict != null) {
            List<AddressDictEntity> towns = addressDictDao.selectByParentCode(matchedDistrict.getCode());
            matchedTown = towns.stream()
                    .filter(t -> addr.contains(t.getKeyword()))
                    .sorted((a, b) -> b.getKeyword().length() - a.getKeyword().length())
                    .findFirst()
                    .orElse(null);
        }

        return new AddressParseResult(
                matchedCity != null ? matchedCity.getFullName() : null,
                matchedDistrict != null ? matchedDistrict.getFullName() : null,
                matchedTown != null ? matchedTown.getFullName() : null
        );
    }

    /* ================= 内部类（保持不变） ================= */
    private static class AddressParseResult {
        String city;
        String district;
        String town;

        AddressParseResult(String city, String district, String town) {
            this.city = city;
            this.district = district;
            this.town = town;
        }
    }

    /** 九大高原湖泊 */
    private static final List<String> PLATEAU_LAKES = List.of(
            "滇池", "洱海", "抚仙湖", "程海",
            "泸沽湖", "杞麓湖", "异龙湖", "星云湖", "阳宗海"
    );

    /** 重金属关键词 */
    private static final List<String> HEAVY_METALS = List.of(
            "铅", "汞", "铬", "砷", "铊", "锑", "锰", "锌", "铜"
    );

    /** 作风问题关键词 */
    private static final List<String> WORKSTYLE_ISSUES = List.of(
            "不作为",
            "乱作为",
            "慢作为",
            "推诿",
            "敷衍",
            "吃拿卡要",
            "刁难",
            "失职",
            "渎职",
            "态度恶劣",
            "服务态度差",
            "久拖不办",
            "不履职"
    );

    @Override
    public void handleInvolveFlags() {

        List<WorkOrdersEntity> orders =
                workOrdersDao.selectUnHandledOrders();

        if (CollUtil.isEmpty(orders)) {
            return;
        }

        List<DrinkingWaterSourceEntity> waterSources =
                drinkingWaterSourceDao.selectAll();

        for (WorkOrdersEntity order : orders) {

            String text = buildFullText(order);

            boolean involveWater = matchDrinkingWater(text, waterSources);
            boolean involveLake = matchKeywords(text, PLATEAU_LAKES);
            boolean involvePhosphogypsum = text.contains("磷石膏");
            boolean involveHeavyMetal = matchKeywords(text, HEAVY_METALS);
            boolean involveWorkstyle = matchKeywords(text, WORKSTYLE_ISSUES);

            workOrdersDao.updateInvolveFlags(
                    order.getId(),
                    involveWater ? 1 : 0,
                    involveLake ? 1 : 0,
                    involvePhosphogypsum ? 1 : 0,
                    involveHeavyMetal ? 1 : 0,
                    involveWorkstyle ? 1 : 0
            );
        }
    }

    /** 拼接全文 */
    private String buildFullText(WorkOrdersEntity order) {
        return StrUtil.join(" ",
                StrUtil.blankToDefault(order.getReportContent(), ""),
                StrUtil.blankToDefault(order.getAdditionalDescription(), ""),
                StrUtil.blankToDefault(order.getHandleResult(), "")
        );
    }

    /** 饮用水源地匹配（修正版） */
    private boolean matchDrinkingWater(String text,
                                       List<DrinkingWaterSourceEntity> sources) {

        for (DrinkingWaterSourceEntity src : sources) {
            String rawName = src.getSourceName();
            if (StrUtil.isBlank(rawName)) {
                continue;
            }

            String coreName = extractCoreWaterName(rawName);

            // 核心名至少2个字，避免“河/泉”类误判
            if (StrUtil.isBlank(coreName) || coreName.length() < 2) {
                continue;
            }

            // 只匹配“专有名词”
            if (text.contains(coreName)) {
                return true;
            }
        }
        return false;
    }
    /** 提取水源地专有名称 */
    private String extractCoreWaterName(String fullName) {

        String name = fullName.trim();

        for (String suffix : WATER_SOURCE_SUFFIX) {
            if (name.endsWith(suffix)) {
                name = name.substring(0, name.length() - suffix.length());
                break;
            }
        }

        return name.trim();
    }
    /** 水源地通用后缀（不参与判别） */
    private static final List<String> WATER_SOURCE_SUFFIX = List.of(
            "饮用水水源地",
            "饮用水源地",
            "水源地",
            "水库",
            "河",
            "江",
            "湖",
            "泉",
            "地下水"
    );


    /** 通用关键词匹配 */
    private boolean matchKeywords(String text, List<String> keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) {
                return true;
            }
        }
        return false;
    }

}