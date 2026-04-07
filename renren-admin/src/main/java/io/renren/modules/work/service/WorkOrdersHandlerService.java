package io.renren.modules.work.service;

import io.renren.common.page.PageData;
import io.renren.common.service.CrudService;
import io.renren.modules.work.dto.WorkOrdersDTO;
import io.renren.modules.work.entity.WorkOrdersEntity;

import java.util.Map;

/**
 * 总表字段处理
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
public interface WorkOrdersHandlerService extends CrudService<WorkOrdersEntity, WorkOrdersDTO> {
    public void handleInvolveFlags();
    public int batchFillEventDistrict();

}