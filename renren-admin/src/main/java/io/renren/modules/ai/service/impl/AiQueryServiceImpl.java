package io.renren.modules.ai.service.impl;

import io.renren.modules.ai.dto.AiQueryRequest;
import io.renren.modules.ai.dto.AiQueryResponse;
import io.renren.modules.ai.entity.AnalysisFieldMeta;
import io.renren.modules.ai.service.AiQueryService;
import io.renren.modules.ai.utils.AnalysisAliasMapping;
import io.renren.modules.ai.utils.FieldSemanticHelper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AiQueryServiceImpl implements AiQueryService {

    @Value("${ai.python-base-url}")
    private String pythonBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public AiQueryResponse query(AiQueryRequest request) {
        String question = request.getQuestion();

        String field = AnalysisAliasMapping.resolveField(question);
        String categoryValue = AnalysisAliasMapping.resolvePollutionCategoryValue(question);
        String pollutionKeyword = AnalysisAliasMapping.resolvePollutionKeyword(question);

        if (field != null) {
            request.setRecognizedField(field);

            AnalysisFieldMeta meta = AnalysisFieldMeta.fromFieldName(field);
            if (meta != null) {
                request.setRecognizedFieldLabel(meta.getLabel());
                request.setSemanticType(meta.getSemanticType().name());
            }
        }

        if (categoryValue != null) {
            request.setRecognizedCategoryValue(categoryValue);
        }

        if (pollutionKeyword != null) {
            request.setRecognizedKeyword(pollutionKeyword);
        }

        Map<String, Object> localHints = new LinkedHashMap<>();
        localHints.put("recognizedField", field);
        localHints.put("recognizedCategoryValue", categoryValue);
        localHints.put("recognizedKeyword", pollutionKeyword);

        if (field != null) {
            localHints.put("isMultiValueField", FieldSemanticHelper.isMultiValueField(field));
            localHints.put("isLongTextField", FieldSemanticHelper.isLongTextField(field));
            localHints.put("isSingleValueField", FieldSemanticHelper.isSingleValueField(field));

            if (FieldSemanticHelper.isMultiValueField(field)) {
                localHints.put("groupByStrategy", "explode_then_group");
                localHints.put("splitBy", ",");
                localHints.put("deduplicateWithinRow", true);
                localHints.put("trimToken", true);
                localHints.put("ignoreEmptyToken", true);
                localHints.put("sqlHint",
                        "对于多值字段不能直接group by原字段，必须先按英文逗号拆分，再按拆分值分组统计。");
            }
        }

        // 额外提示：如果问题里识别到了污染类别值，优先作为过滤条件
        if (categoryValue != null) {
            localHints.put("suggestedFilterField", "pollution_major_type");
            localHints.put("suggestedFilterValue", categoryValue);
        }

        // 额外提示：如果问题里识别到了具体污染关键词，优先在 pollution_type 里匹配
        if (pollutionKeyword != null) {
            localHints.put("suggestedDetailFilterField", "pollution_type");
            localHints.put("suggestedDetailKeyword", pollutionKeyword);
        }

        request.setLocalHints(localHints);

        return forwardToPython(request);
    }

    private AiQueryResponse forwardToPython(AiQueryRequest request) {
        long start = System.currentTimeMillis();
        System.out.println("开始调用Python: " + request.getQuestion());

        String url = pythonBaseUrl + "/chat/query";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<AiQueryRequest> entity = new HttpEntity<>(request, headers);

        ResponseEntity<AiQueryResponse> response = restTemplate.exchange(
                url, HttpMethod.POST, entity, AiQueryResponse.class);

        System.out.println("调用Python结束，耗时(ms): " + (System.currentTimeMillis() - start));
        return response.getBody();
    }
}