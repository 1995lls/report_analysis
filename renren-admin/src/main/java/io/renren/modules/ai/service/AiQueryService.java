package io.renren.modules.ai.service;

import io.renren.common.page.PageData;
import io.renren.common.service.CrudService;
import io.renren.modules.ai.dto.AiQueryRequest;
import io.renren.modules.ai.dto.AiQueryResponse;
import io.renren.modules.sys.dto.SysDictDataDTO;
import io.renren.modules.work.dto.WorkOrdersDTO;
import io.renren.modules.work.entity.WorkOrdersEntity;

import java.util.Map;

/**
 * AI
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
public interface AiQueryService {
    public AiQueryResponse query(AiQueryRequest request);
}