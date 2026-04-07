package io.renren.modules.ai.entity;

import io.renren.modules.ai.enums.FieldSemanticType;

public enum AnalysisFieldMeta {

    POLLUTION_MAJOR_TYPE("pollution_major_type", "污染大类", FieldSemanticType.MULTI_VALUE),
    POLLUTION_TYPE("pollution_type", "污染小类", FieldSemanticType.MULTI_VALUE),

    INDUSTRY_MAJOR_TYPE("industry_major_type", "行业大类", FieldSemanticType.SINGLE_VALUE),
    INDUSTRY_TYPE("industry_type", "行业小类", FieldSemanticType.SINGLE_VALUE),

    EVENT_CITY("event_city", "州市", FieldSemanticType.SINGLE_VALUE),
    EVENT_DISTRICT("event_district", "区县", FieldSemanticType.SINGLE_VALUE),

    REPORT_CONTENT("report_content", "举报内容", FieldSemanticType.LONG_TEXT),
    HANDLE_RESULT("handle_result", "办理结果", FieldSemanticType.LONG_TEXT);

    private final String fieldName;
    private final String label;
    private final FieldSemanticType semanticType;

    AnalysisFieldMeta(String fieldName, String label, FieldSemanticType semanticType) {
        this.fieldName = fieldName;
        this.label = label;
        this.semanticType = semanticType;
    }

    public String getFieldName() {
        return fieldName;
    }

    public String getLabel() {
        return label;
    }

    public FieldSemanticType getSemanticType() {
        return semanticType;
    }

    public static AnalysisFieldMeta fromFieldName(String fieldName) {
        for (AnalysisFieldMeta item : values()) {
            if (item.fieldName.equals(fieldName)) {
                return item;
            }
        }
        return null;
    }
}