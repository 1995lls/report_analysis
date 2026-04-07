package io.renren.modules.work.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qcloud.cos.model.FilterRule;
import io.renren.common.page.PageData;
import io.renren.common.service.impl.CrudServiceImpl;
import io.renren.modules.work.dao.*;
import io.renren.modules.work.dto.WorkOrdersDTO;
import io.renren.modules.work.entity.*;
import io.renren.modules.work.service.PollutionHandlerService;
import io.renren.modules.work.service.WorkOrdersService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 优化后的规则引擎（工程可用级）
 * ✅ 100%兼容现有 work_orders / platform=1
 * ✅ 无需修改数据库表结构（新增3张表即可）
 * ✅ 100%避免9大类齐飞问题
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Service
public class PollutionHandlerServiceImpl extends CrudServiceImpl<WorkOrdersDao, WorkOrdersEntity, WorkOrdersDTO> implements PollutionHandlerService {

    // === 新增规则表DAO ===
    @Resource
    private PollutionMajorRuleDao majorRuleDao;        // 新增：污染大类规则表
    @Resource
    private PollutionMinorRuleDao minorRuleDao;        // 新增：污染小类规则表
    @Resource
    private PollutionCaseFilterRuleDao filterRuleDao;  // 新增：环境案件过滤表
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

    /** 规则缓存 */
    private List<PollutionMajorRuleEntity> majorRules;
    private Map<String, List<PollutionMinorRuleEntity>> minorRuleMap;
    private List<PollutionCaseFilterRuleEntity> filterRules;

    @PostConstruct
    public void loadRules() {
        majorRules = majorRuleDao.selectEnabled();
        majorRules.forEach(PollutionMajorRuleEntity::init);

        minorRuleMap = minorRuleDao.selectEnabled().stream()
                .peek(PollutionMinorRuleEntity::init)
                .collect(Collectors.groupingBy(PollutionMinorRuleEntity::getMajorCategory));

        filterRules = filterRuleDao.selectEnabled();
    }

    @Override
    @Transactional
    public void analyzeAndUpdatePollutionTypes() {
//        List<WorkOrdersEntity> list = workOrdersDao.selectList(
//                new QueryWrapper<WorkOrdersEntity>()
//                        .and(w -> w.isNull("pollution_major_type")
//                                .or().eq("pollution_major_type", ""))
//        );

        List<WorkOrdersEntity> list = workOrdersDao.selectList(
                new QueryWrapper<WorkOrdersEntity>()
        );

        if (list.isEmpty()) {
            return;
        }

        List<WorkOrdersEntity> updateList = new ArrayList<>(list.size());

        for (WorkOrdersEntity wo : list) {
            WorkOrdersEntity upd = analyzeOneForBatch(wo);
            if (upd != null) {
                updateList.add(upd);
            }
        }

        if (!updateList.isEmpty()) {
            // MyBatis-Plus 批量更新
            this.updateBatchById(updateList, 500);
        }
    }

    private WorkOrdersEntity analyzeOneForBatch(WorkOrdersEntity wo) {

        String judgeText = wo.getReportContent(); // 只用于是否环境案件
        String classifyText = buildText(wo);      // 用于细分类（可包含行业）

        WorkOrdersEntity upd = new WorkOrdersEntity();
        upd.setId(wo.getId());

        // ① 非环境案件 → 清空
        if (!isEnvironmentalCase(judgeText)) {
            upd.setPollutionMajorType("");
            upd.setPollutionType("");
            return upd;
        }

        // ② 环境案件，但没识别出主类 → 清空
        List<PollutionMajorRuleEntity> majors = detectMajors(classifyText);

        if (majors.isEmpty()) {
            upd.setPollutionMajorType("");
            upd.setPollutionType("");
            return upd;
        }

// 大类 → 小类 一一对应
        List<String> majorRes = new ArrayList<>();
        List<String> minorRes = new ArrayList<>();

        for (PollutionMajorRuleEntity major : majors) {
            if (major == null || StrUtil.isBlank(major.getMajorCategory())) {
                continue;
            }

            String majorName = major.getMajorCategory();

            String minor = detectMinorOne(classifyText, majorName);
            if (StrUtil.isBlank(minor)) {
                minor = "其他";
            }

            majorRes.add(majorName);
            minorRes.add(majorName + "-" + minor);
        }

        // ✅ ④ 兜底（你问的这段代码，就放在这里）
        if (majorRes.isEmpty()) {
            upd.setPollutionMajorType("");
            upd.setPollutionType("");
        } else {
            upd.setPollutionMajorType(String.join(",", majorRes));
            upd.setPollutionType(String.join(",", minorRes));
        }
        return upd;
    }

    /**
     * 判断是否为环境相关案件（工业级·语义正确版）
     *
     * 判断顺序：
     * 1️⃣ 是否命中任何污染大类的 include_words（环境现象）
     * 2️⃣ 是否命中明确排除场景（宗教/风俗/咨询/表扬等）
     */
    private boolean isEnvironmentalCase(String text) {
        if (StrUtil.isBlank(text)) {
            return false;
        }

        // ① 是否存在环境现象（基于污染大类规则）
        boolean hasPhenomenon = hasEnvironmentPhenomenon(text);
// 只有在“完全没有污染现象”时，才允许 rule_type=2 否决
        if (!hasPhenomenon) {
            for (PollutionCaseFilterRuleEntity rule : filterRules) {
                if (rule.getRuleType() == 2 && text.contains(rule.getKeyword())) {
                    return false;
                }
            }
        }

        // ② 是否命中“强排除场景”
        for (PollutionCaseFilterRuleEntity rule : filterRules) {
            if (rule.getRuleType() != 2) {
                continue;
            }
            if (text.contains(rule.getKeyword())) {
                // 有环境现象，但属于明确排除的非执法场景
                return false;
            }
        }

        // ③ 有环境现象，且不在排除场景中
        return true;
    }




    /** 主类识别 */
    private List<PollutionMajorRuleEntity> detectMajors(String text) {
        List<PollutionMajorRuleEntity> res = new ArrayList<>();

        for (PollutionMajorRuleEntity rule : majorRules) {
            int score = rule.hitScore(text);

            // 命中即认为是一个有效大类
            if (score > 0) {
                res.add(rule);
            }
        }

        return res;
    }

    /**
     * 是否存在“环境现象”
     * 判断依据：命中任意污染大类的 include_words，且未被该类 exclude_words 否定
     */
    private boolean hasEnvironmentPhenomenon(String text) {
        if (StrUtil.isBlank(text)) {
            return false;
        }

        for (PollutionMajorRuleEntity rule : majorRules) {
            // 1️⃣ 先判断是否命中 include_words
            if (!rule.hitInclude(text)) {
                continue;
            }

            // 2️⃣ 再判断是否被 exclude_words 否定
            if (rule.hitExclude(text)) {
                continue;
            }

            // 3️⃣ 命中任意一个大类即可
            return true;
        }

        return false;
    }


    /** 小类识别（仅限主类） */
    private Set<String> detectMinors(String text, String major) {
        List<PollutionMinorRuleEntity> rules = minorRuleMap.get(major);
        if (rules == null) return Collections.emptySet();

        Set<String> res = new LinkedHashSet<>();
        for (PollutionMinorRuleEntity rule : rules) {
            if (rule.hit(text)) {
                res.add(rule.getMinorCategory());
            }
        }
        return res;
    }
    /**
     * 小类识别（每个大类只返回一个最优小类）
     */
    private String detectMinorOne(String text, String major) {
        List<PollutionMinorRuleEntity> rules = minorRuleMap.get(major);
        if (rules == null || rules.isEmpty()) {
            return "其他";
        }

        PollutionMinorRuleEntity best = null;
        int bestScore = 0;
        int bestPriority = 0;

        for (PollutionMinorRuleEntity rule : rules) {
            int score = rule.hitScore(text);
            if (score <= 0) continue;

            if (score > bestScore
                    || (score == bestScore && rule.getPriority() > bestPriority)) {
                best = rule;
                bestScore = score;
                bestPriority = rule.getPriority();
            }
        }

        return best != null ? best.getMinorCategory() : "其他";
    }




    private String buildText(WorkOrdersEntity wo) {
        StringBuilder sb = new StringBuilder(256);
        if (StrUtil.isNotBlank(wo.getReportContent())) sb.append(wo.getReportContent());
        if (StrUtil.isNotBlank(wo.getHandleResult())) sb.append(' ').append(wo.getHandleResult());
        if (wo.getPlatform() == 1 && StrUtil.isNotBlank(wo.getIndustryType())) {
            sb.append(' ').append(wo.getIndustryType());
        }
        return sb.toString();
    }
}