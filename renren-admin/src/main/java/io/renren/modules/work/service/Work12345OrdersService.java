package io.renren.modules.work.service;

import io.renren.common.service.CrudService;
import io.renren.modules.work.dto.Work12345OrdersDTO;
import io.renren.modules.work.entity.Work12345OrdersEntity;

/**
 * 12345 环保类工单明细
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
public interface Work12345OrdersService extends CrudService<Work12345OrdersEntity, Work12345OrdersDTO> {
    void migrateDataToWorkOrders();
    void migrateDataToNoExistsWorkOrders();
}