package io.renren.modules.ai.dto;

import lombok.Data;

import java.util.Map;

/**
 * AI 问答请求
 */
@Data
public class AiQueryRequest {
    private String question;
    private String chartType; // 可选：line/bar/pie

    // Java 本地识别后传给 Python 的增强信息
    private String recognizedField;
    private String recognizedFieldLabel;
    private String semanticType; // SINGLE_VALUE / MULTI_VALUE / LONG_TEXT
    private Map<String, Object> localHints;

    // 新增：识别到的具体污染类别值
    private String recognizedCategoryValue;

    // 新增：识别到的关键词
    private String recognizedKeyword;
}