package io.renren.modules.work.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.renren.common.page.PageData;
import io.renren.common.service.impl.CrudServiceImpl;
import io.renren.modules.work.dao.IndustryCategoryDao;
import io.renren.modules.work.dao.WorkOrdersDao;
import io.renren.modules.work.dto.WorkOrdersDTO;
import io.renren.modules.work.entity.IndustryCategoryEntity;
import io.renren.modules.work.entity.WorkOrdersEntity;
import io.renren.modules.work.service.IndustryHandlerService;
import io.renren.modules.work.service.PollutionDetailTypeHandlerService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 总表处理污染类型细化
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Service
public class PollutionDetailTypeHandlerServiceImpl extends CrudServiceImpl<WorkOrdersDao, WorkOrdersEntity, WorkOrdersDTO> implements PollutionDetailTypeHandlerService {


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

    /** 固体废物类型规则（按优先级，互斥） */
    private static final LinkedHashMap<String, List<String>> TYPE_RULES = new LinkedHashMap<>();

    static {
        TYPE_RULES.put("危险废物", List.of(
                "危险废物","危废","HW","废机油","废油","废溶剂","废油漆",
                "含油抹布","含油废物","腐蚀性","毒性","易燃","易爆"
        ));
        TYPE_RULES.put("医疗废物", List.of(
                "医疗废物","医废","感染性废物","损伤性废物",
                "医院","诊所","医疗机构","医疗垃圾"
        ));
        TYPE_RULES.put("工业固体废物", List.of(
                "冶炼废渣","炉渣","尾矿","煤矸石","工业废渣",
                "工业固废","工业粉尘","钢渣","电厂灰渣","建材废料"
        ));
        TYPE_RULES.put("农业固体废物", List.of(
                "秸秆","畜禽粪便","粪污","养殖废弃物","农膜","农业废弃物"
        ));
        TYPE_RULES.put("生活垃圾", List.of(
                "生活垃圾","厨余","餐厨","居民垃圾","生活废物",
                "其他垃圾","可回收物"
        ));
    }

    @Override
    @Transactional
    public void analyzeAndUpdateSolidWasteType() {

        List<WorkOrdersEntity> list = workOrdersDao.selectList(
                new QueryWrapper<WorkOrdersEntity>()
                        .isNull("solid_waste_type")
        );

        for (WorkOrdersEntity wo : list) {

            // ---------- 第一关：是否固体废物 ----------
            if (!isSolidWasteCase(wo)) {
                continue;
            }

            // ---------- 第二关：细分类型 ----------
            String text = buildText(wo);
            String type = matchSolidWasteType(text);
            if (type == null) {
                continue;
            }

            WorkOrdersEntity upd = new WorkOrdersEntity();
            upd.setId(wo.getId());
            upd.setSolidWasteType(type);

            workOrdersDao.updateById(upd);
        }
    }

    /**
     * 是否固体废物案件（按 platform 区分）
     */
    private boolean isSolidWasteCase(WorkOrdersEntity wo) {

        // platform = 0（部平台）：只看文本
        if (wo.getPlatform() == 0) {
            String text = buildText(wo);
            return containsSolidWasteKeyword(text);
        }

        // platform = 1（12345）：必须先看行业
        if (wo.getPlatform() == 1) {
            String industry = wo.getIndustryType();
            if (StrUtil.isBlank(industry)) {
                return false;
            }
            return StrUtil.containsAny(industry,
                    "固体");
        }

        return false;
    }

    /**
     * 构造分析文本（办结优先）
     */
    private String buildText(WorkOrdersEntity wo) {
        return StrUtil.blankToDefault(wo.getHandleResult(), "")
                + " "
                + StrUtil.blankToDefault(wo.getReportContent(), "");
    }

    /**
     * 是否包含固体废物通用关键词
     */
    private boolean containsSolidWasteKeyword(String text) {
        return StrUtil.containsAny(text,
                "固废","固体废物","垃圾","废渣","废弃物","粪便","医废");
    }

    /**
     * 匹配具体固体废物类型
     */
    private String matchSolidWasteType(String text) {
        for (Map.Entry<String, List<String>> e : TYPE_RULES.entrySet()) {
            for (String kw : e.getValue()) {
                if (text.contains(kw)) {
                    return e.getKey();
                }
            }
        }
        return null;
    }
}



