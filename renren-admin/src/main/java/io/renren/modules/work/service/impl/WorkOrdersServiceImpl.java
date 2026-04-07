package io.renren.modules.work.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.renren.common.page.PageData;
import io.renren.common.service.impl.CrudServiceImpl;
import io.renren.modules.sys.dto.SysDictDataDTO;
import io.renren.modules.sys.entity.SysDictDataEntity;
import io.renren.modules.work.dao.WorkOrdersDao;
import io.renren.modules.work.dto.WorkOrdersDTO;
import io.renren.modules.work.entity.WorkInformationOrdersEntity;
import io.renren.modules.work.entity.WorkOrdersEntity;
import io.renren.modules.work.service.WorkOrdersService;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * 总表汇总
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Service
public class WorkOrdersServiceImpl extends CrudServiceImpl<WorkOrdersDao, WorkOrdersEntity, WorkOrdersDTO> implements WorkOrdersService {

    /**
     * 事件所属州市
     */
    private String eventCity;
    /**
     * 事件所属区县
     */
    private String eventDistrict;
    private Logger logger = LoggerFactory.getLogger(getClass());

    private static class ProvincialRule {
        private final String targetName;
        private final List<String> includeKeywords;
        private final List<String> excludeKeywords;
        private final int priority;

        private ProvincialRule(String targetName, List<String> includeKeywords, List<String> excludeKeywords, int priority) {
            this.targetName = targetName;
            this.includeKeywords = includeKeywords;
            this.excludeKeywords = excludeKeywords;
            this.priority = priority;
        }
    }

    private static final List<ProvincialRule> PROVINCIAL_RULES = List.of(
            new ProvincialRule("省生态环境厅",
                    List.of("生态环境", "环保", "环境保护", "污染防治", "扬尘污染", "洱海管理", "河道管理"),
                    List.of(),
                    10),
            new ProvincialRule("省林业和草原局",
                    List.of("林业和草原", "林草", "自然保护区", "湿地", "管护局", "林场", "国家公园", "森林"),
                    List.of(),
                    20),
            new ProvincialRule("省自然资源厅",
                    List.of("自然资源", "国土资源", "不动产", "矿产", "测绘", "规划"),
                    List.of(),
                    30),
            new ProvincialRule("省卫生健康委",
                    List.of("卫生健康", "卫生局", "医院", "中医院", "妇幼保健院", "急救中心", "卫生监督", "疾控", "卫生院", "医疗"),
                    List.of("医保"),
                    40),
            new ProvincialRule("省住房城乡建设厅",
                    List.of("住房和城乡建设", "住房与城乡建设", "住建", "城市管理", "城乡管理", "城管", "综合行政执法", "综合执法", "执法局", "执法大队", "环卫", "环境卫生", "市容", "绿化", "市政", "房地产", "路灯", "停车", "燃气", "建筑业", "质安", "住保", "供排水", "路网办", "城市建设", "建设处", "建设管理", "街道办事处", "街道", "镇人民政府", "镇政府", "乡人民政府", "乡政府", "人民政府", "政府办", "热线办公室", "热线办", "网格化监督指挥中心", "网格中心"),
                    List.of("公安", "派出所", "交警", "交管", "市场监督", "卫生健康", "医院", "水务", "自来水", "供水", "农业", "文旅", "旅游", "景区"),
                    50),
            new ProvincialRule("省公安厅",
                    List.of("公安厅", "公安局", "公安分局", "公安", "派出所", "警务室", "110", "交警", "交管", "交通警察", "巡特警", "治安", "刑侦", "刑警", "网安", "经侦", "禁毒", "看守所"),
                    List.of(),
                    55),
            new ProvincialRule("省交通运输厅",
                    List.of("交通运输", "交运", "公路", "路政", "运政", "海事", "港航", "公交", "客运", "机场", "铁路", "地铁", "运输集团"),
                    List.of("公安局", "公安分局", "派出所", "公安", "交警", "交管", "交通警察"),
                    60),
            new ProvincialRule("省农业农村厅",
                    List.of("农业农村", "农业局", "畜牧", "兽医", "渔业", "农机", "乡村振兴", "三农", "高标准农田", "农村"),
                    List.of(),
                    70),
            new ProvincialRule("省水利厅",
                    List.of("水利", "水务", "供水", "自来水", "水业", "引水", "河道", "河湖", "水库", "灌区", "排水", "排涝"),
                    List.of("污水处理厂"),
                    80),
            new ProvincialRule("省商务厅",
                    List.of("商务", "商贸", "投资促进", "招商", "外贸", "口岸", "经合", "市场监督", "市场监管"),
                    List.of(),
                    90),
            new ProvincialRule("省文化和旅游厅",
                    List.of("文化和旅游", "文旅", "旅游", "景区", "古城保护", "文化遗产", "博物馆", "文化馆", "旅游度假区", "广播电视", "体育"),
                    List.of(),
                    100)
    );

    @Override
    public QueryWrapper<WorkOrdersEntity> getWrapper(Map<String, Object> params){
        String acceptNo = (String)params.get("acceptNo");
        String eventCity = (String)params.get("eventCity");
        String eventDistrict = (String)params.get("eventDistrict");
        String pollutionMajorType = (String)params.get("pollutionMajorType");
        String platform = (String)params.get("platform");
        String pollutionType = (String)params.get("pollutionType");
        String industryType = (String)params.get("industryType");
        String startTime = (String)params.get("startTime");
        String endTime = (String)params.get("endTime");

        QueryWrapper<WorkOrdersEntity> wrapper = new QueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(acceptNo), "accept_no", acceptNo);
        wrapper.eq(StrUtil.isNotBlank(pollutionMajorType), "pollution_major_type", pollutionMajorType);
        wrapper.eq(StrUtil.isNotBlank(pollutionType), "pollution_type", pollutionType);
        wrapper.eq(StrUtil.isNotBlank(platform), "platform", platform);
        wrapper.eq(StrUtil.isNotBlank(industryType), "industry_type", industryType);
        wrapper.eq(StrUtil.isNotBlank(eventCity), "event_city", eventCity);
        wrapper.eq(StrUtil.isNotBlank(eventDistrict), "event_district", eventDistrict);
        if (!startTime.isBlank()){
            wrapper.between("report_time",startTime+" 00:00:00",endTime+" 23:59:59");
        }

        return wrapper;
    }
    @Override
    public PageData<WorkOrdersDTO> page(Map<String, Object> params) {
        IPage<WorkOrdersEntity> page = baseDao.selectPage(getPage(params, "id", true),
                getWrapper(params)
        );

        return getPageData(page, WorkOrdersDTO.class);
    }

    @Override
    @Transactional
    public void fillReportTimeFromAcceptNo() {

        long lastId = 0L;
        int pageSize = 1000;

        while (true) {

            List<WorkOrdersEntity> list = baseDao.selectList(
                    new QueryWrapper<WorkOrdersEntity>()
                            .gt("id", lastId)
                            .eq("platform",1)
                            .orderByAsc("id")
                            .last("LIMIT " + pageSize)
            );

            if (list.isEmpty()) {
                break;
            }

            for (WorkOrdersEntity wo : list) {
                Date reportTime = parseReportTime(wo.getAcceptNo());
                if (reportTime != null) {
                    wo.setReportTime(reportTime);
                }
            }

            this.updateBatchById(list, pageSize);
            lastId = list.get(list.size() - 1).getId();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void classifyProvincialUnitByContractorUnit() {

        long lastId = 0L;
        int pageSize = 1000;
        int totalUpdated = 0;

        while (true) {
            List<WorkOrdersEntity> list = baseDao.selectList(
                    new QueryWrapper<WorkOrdersEntity>()
                            .gt("id", lastId)
                            .isNotNull("contractor_unit")
                            .ne("contractor_unit", "")
                            .and(wrapper -> wrapper.isNull("provincial_unit_name").or().eq("provincial_unit_name", ""))
                            .orderByAsc("id")
                            .last("LIMIT " + pageSize)
            );

            if (list == null || list.isEmpty()) {
                break;
            }

            for (WorkOrdersEntity item : list) {
                String provincialUnitName = matchProvincialUnit(item.getContractorUnit());
                if (StrUtil.isNotBlank(provincialUnitName)) {
                    baseDao.update(null,
                            new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<WorkOrdersEntity>()
                                    .eq("id", item.getId())
                                    .set("provincial_unit_name", provincialUnitName)
                                    .set("provincial_unit_level", 1)
                    );
                    totalUpdated++;
                }
            }

            lastId = list.get(list.size() - 1).getId();
        }

        logger.info("承办单位省级归口分类完成，累计更新 {} 条", totalUpdated);
    }

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * 从 acceptNo 中提取 reportTime
     * 规则：从第一个非字母字符开始，提取 yyyyMMdd
     * 不合法直接返回 null
     */
    private Date parseReportTime(String acceptNo) {

        if (StrUtil.isBlank(acceptNo)) {
            return null;
        }

        int len = acceptNo.length();
        int idx = -1;

        // 1. 找第一个非字母的位置
        for (int i = 0; i < len; i++) {
            if (!Character.isLetter(acceptNo.charAt(i))) {
                idx = i;
                break;
            }
        }

        // 2. 长度校验：至少还能取 8 位
        if (idx < 0 || idx + 8 > len) {
            return null;
        }

        // 3. 截取 yyyyMMdd
        String dateStr = acceptNo.substring(idx, idx + 8);

        // 4. 快速数字校验
        for (int i = 0; i < 8; i++) {
            char c = dateStr.charAt(i);
            if (c < '0' || c > '9') {
                return null;
            }
        }

        // 5. 严格解析日期
        try {
            LocalDate date = LocalDate.parse(dateStr, DATE_FORMATTER);
            return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
        } catch (Exception e) {
            return null;
        }
    }

    private String matchProvincialUnit(String contractorUnit) {
        String normalized = normalizeUnit(contractorUnit);
        if (StrUtil.isBlank(normalized)) {
            return null;
        }

        List<ProvincialRule> sortedRules = new ArrayList<>(PROVINCIAL_RULES);
        sortedRules.sort(Comparator.comparingInt(rule -> rule.priority));

        for (ProvincialRule rule : sortedRules) {
            boolean includeMatched = rule.includeKeywords.stream().anyMatch(normalized::contains);
            if (!includeMatched) {
                continue;
            }

            boolean excludeMatched = rule.excludeKeywords.stream().anyMatch(normalized::contains);
            if (excludeMatched) {
                continue;
            }

            return rule.targetName;
        }
        return null;
    }

    private String normalizeUnit(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        return value.replace(" ", "")
                .replace("　", "")
                .replace("（", "(")
                .replace("）", ")")
                .replace("【", "(")
                .replace("】", ")")
                .replace("市人民政府", "人民政府")
                .replace("区人民政府", "人民政府")
                .replace("县人民政府", "人民政府")
                .trim();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void normalizeRegionData() {
        int districtCount = baseDao.normalizeDistrict();
        int cityCount = baseDao.normalizeCityByDistrict();
        logger.info("区县名称规范化完成，event_district更新 {} 条，event_city更新 {} 条", districtCount, cityCount);
    }
}
