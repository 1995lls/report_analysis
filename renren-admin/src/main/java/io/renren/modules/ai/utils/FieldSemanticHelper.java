package io.renren.modules.ai.utils;

import io.renren.modules.ai.entity.AnalysisFieldMeta;
import io.renren.modules.ai.enums.FieldSemanticType;

public class FieldSemanticHelper {

    public static boolean isMultiValueField(String fieldName) {
        AnalysisFieldMeta meta = AnalysisFieldMeta.fromFieldName(fieldName);
        return meta != null && meta.getSemanticType() == FieldSemanticType.MULTI_VALUE;
    }

    public static boolean isLongTextField(String fieldName) {
        AnalysisFieldMeta meta = AnalysisFieldMeta.fromFieldName(fieldName);
        return meta != null && meta.getSemanticType() == FieldSemanticType.LONG_TEXT;
    }

    public static boolean isSingleValueField(String fieldName) {
        AnalysisFieldMeta meta = AnalysisFieldMeta.fromFieldName(fieldName);
        return meta != null && meta.getSemanticType() == FieldSemanticType.SINGLE_VALUE;
    }
}