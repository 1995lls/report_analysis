package io.renren.modules.work.service;

import io.renren.common.service.CrudService;
import io.renren.modules.work.dto.WorkInformationOrdersDTO;
import io.renren.modules.work.entity.WorkInformationOrdersEntity;

/**
 * 环境举报信息表
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
public interface WorkInformationOrdersService extends CrudService<WorkInformationOrdersEntity, WorkInformationOrdersDTO> {
    void migrateDataToWorkOrders();
    void migrateDataToNoExistsByWorkOrders();
}