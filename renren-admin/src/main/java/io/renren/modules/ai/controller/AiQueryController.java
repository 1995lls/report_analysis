package io.renren.modules.ai.controller;

import io.renren.common.utils.Result;
import io.renren.modules.ai.dto.AiQueryRequest;
import io.renren.modules.ai.dto.AiQueryResponse;
import io.renren.modules.ai.service.AiQueryService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
public class AiQueryController {

    private final AiQueryService aiQueryService;

    public AiQueryController(AiQueryService aiQueryService) {
        this.aiQueryService = aiQueryService;
    }

    @PostMapping("/query")
    @Operation(summary = "智能问数")
    public Result<AiQueryResponse> query(@RequestBody AiQueryRequest request) {
        AiQueryResponse response = aiQueryService.query(request);
        return new Result<AiQueryResponse>().ok(response);
    }
}