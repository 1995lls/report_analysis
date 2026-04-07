package io.renren.modules.work.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.renren.common.page.PageData;
import io.renren.common.service.impl.CrudServiceImpl;
import io.renren.modules.work.dao.*;
import io.renren.modules.work.dto.IndustryMajorRuleDTO;
import io.renren.modules.work.dto.WorkOrdersDTO;
import io.renren.modules.work.entity.*;
import io.renren.modules.work.service.IndustryHandlerService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 总表处理行业 - 数据库严格匹配版
 */
@Service
public class IndustryHandlerServiceImpl extends CrudServiceImpl<WorkOrdersDao, WorkOrdersEntity, WorkOrdersDTO> implements IndustryHandlerService {

    // === 新增规则表DAO ===
    @Resource
    private IndustryMajorRuleDao majorRuleDao;        // 新增：行业大类规则表
    @Resource
    private IndustryMinorRuleDao minorRuleDao;        // 新增：行业小类规则表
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
    /** 所有规则 */
    private List<IndustryMinorRuleEntity> allRules;

    /** 大类 → 规则 */
    private Map<String, List<IndustryMinorRuleEntity>> rulesByMajor;

    /** * 工业强特征 (已优化)
     * 移除了 "有限公司", "加工厂" 这种在建筑、服务业也通用的词。
     * 保留了绝对指向工业生产环境的词。
     */
    private static final List<String> INDUSTRIAL_FORCE_WORDS = Arrays.asList(
            "生产线", "工业园", "冶炼", "化工厂", "制药厂", "造纸厂"
            // 移除了: "有限公司", "锅炉"(供暖也有), "印刷机"(打印店也有), "屠宰"(农业也有), "钢结构"(建筑也有), "加工厂"
    );

    @PostConstruct
    public void init() {
        allRules = minorRuleDao.selectEnabled();
        allRules.forEach(IndustryMinorRuleEntity::init);

        rulesByMajor = allRules.stream()
                .collect(Collectors.groupingBy(IndustryMinorRuleEntity::getMajorCategory));
    }
    // ================= 批量 =================

    @Override
    @Transactional
    public void analyzeAndUpdateIndustry() {

        List<WorkOrdersEntity> list = workOrdersDao.selectList(null);
        if (list.isEmpty()) return;

        List<WorkOrdersEntity> updates = new ArrayList<>();

        for (WorkOrdersEntity wo : list) {
            updates.add(analyzeOne(wo));
        }

        updateBatchById(updates, 500);
    }
    // ================= 工业兜底 =================

    private boolean hitIndustrialForce(String text) {
        return INDUSTRIAL_FORCE_WORDS.stream().anyMatch(text::contains);
    }

    // ================= 单条分析逻辑优化 =================

    private WorkOrdersEntity analyzeOne(WorkOrdersEntity wo) {
        String text = buildWeightedText(wo);
        WorkOrdersEntity upd = new WorkOrdersEntity();
        upd.setId(wo.getId());

        // 1. 评分计算 (先算分，不再先进行一票否决)
        Map<String, Integer> majorScore = new HashMap<>();

        // 遍历大类规则进行评分
        // 注意：这里需要稍微修改逻辑，如果大类DAO能提供 exclude 检查最好
        // 假设 allRules 里不仅有小类，我们这里主要依靠小类累加，或者需要加载大类规则
        // 现有逻辑是：遍历所有小类规则，累加到大类
        for (IndustryMinorRuleEntity r : allRules) {
            if (r.hit(text)) {
                majorScore.merge(r.getMajorCategory(), r.getScore(), Integer::sum);
            }
        }

        // 2. 特殊逻辑：只有当没有任何分类命中，或者命中分数极低时，才考虑强制兜底
        // 或者将 "强特征" 作为一个巨大的加分项，而不是直接返回
        if (hitIndustrialForce(text)) {
            majorScore.merge("制造业", 1000, Integer::sum); // 给予制造业巨额加分，而不是直接返回
        }

        if (majorScore.isEmpty()) {
            upd.setIndustryMajorType("其他");
            upd.setIndustryType("");
            return upd;
        }

        // 3. 排序取出前两名
        List<Map.Entry<String, Integer>> majors = majorScore.entrySet()
                .stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .toList();

        // 4. 大类裁决 (冲突检测阈值建议拉大，比如相差 10 分以内才算冲突)
        if (majors.size() > 1 && majors.get(0).getValue() - majors.get(1).getValue() < 10) {
            // 特殊处理：如果是 制造业 vs 建筑业，且包含 "施工"、"工地"，倾向于 建筑业
            String major1 = majors.get(0).getKey();
            String major2 = majors.get(1).getKey();
            if ((major1.equals("建筑业") || major2.equals("建筑业")) && text.contains("施工")) {
                upd.setIndustryMajorType("建筑业"); // 强制纠偏
                upd.setIndustryType(detectMinorInMajor("建筑业", text));
                return upd;
            }

            upd.setIndustryMajorType("");
            upd.setIndustryType("");
            return upd;
        }

        String major = majors.get(0).getKey();

        // 5. 大类内裁决小类
        String minor = detectMinorInMajor(major, text);

        upd.setIndustryMajorType(major);
        upd.setIndustryType(minor);

        return upd;
    }

    // ================= 小类裁决 =================

    private String detectMinorInMajor(String major, String text) {

        List<IndustryMinorRuleEntity> rules = rulesByMajor.get(major);
        if (rules == null) return "";

        Map<String, Integer> scoreMap = new HashMap<>();

        for (IndustryMinorRuleEntity r : rules) {
            if (r.hit(text)) {
                scoreMap.merge(r.getMinorCategory(), r.getScore(), Integer::sum);
            }
        }

        if (scoreMap.isEmpty()) return "";

        return scoreMap.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .get()
                .getKey();
    }

    // ================= 文本构建优化 =================

    private String buildWeightedText(WorkOrdersEntity wo) {
        StringBuilder sb = new StringBuilder();

        // 投诉对象 (权重 x2)
        if (StrUtil.isNotBlank(wo.getReportTarget())) {
            sb.append(wo.getReportTarget()).append(" ").append(wo.getReportTarget()).append(" ");
        }

        // 投诉内容 (权重最高 x3 -> 这是最准确的描述)
        if (StrUtil.isNotBlank(wo.getReportContent())) {
            sb.append(wo.getReportContent()).append(" ");
            sb.append(wo.getReportContent()).append(" ");
        }

        // 处理结果 (权重降低 x1 -> 执法回复通常包含官方套话，干扰较大)
        // 例如：回复说"经查该工厂...", 但其实可能是个违建的小作坊
        if (StrUtil.isNotBlank(wo.getHandleResult())) {
            sb.append(wo.getHandleResult()).append(" ");
        }

        return sb.toString();
    }
}
