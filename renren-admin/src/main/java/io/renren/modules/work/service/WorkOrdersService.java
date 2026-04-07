package io.renren.modules.work.service;

import io.renren.common.page.PageData;
import io.renren.common.service.CrudService;
import io.renren.modules.sys.dto.SysDictDataDTO;
import io.renren.modules.work.dto.WorkOrdersDTO;
import io.renren.modules.work.entity.WorkOrdersEntity;

import java.util.Map;

/**
 * 总表汇总
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
public interface WorkOrdersService extends CrudService<WorkOrdersEntity, WorkOrdersDTO> {
    PageData<WorkOrdersDTO> page(Map<String, Object> params);
    public void fillReportTimeFromAcceptNo();
    public void normalizeRegionData();
    public void classifyProvincialUnitByContractorUnit();
}