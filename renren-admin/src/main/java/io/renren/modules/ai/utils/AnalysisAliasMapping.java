package io.renren.modules.ai.utils;

import java.util.LinkedHashMap;
import java.util.Map;

public class AnalysisAliasMapping {

    public static final Map<String, String> FIELD_ALIAS_MAP = new LinkedHashMap<>();

    static {
        // 污染大类
        FIELD_ALIAS_MAP.put("污染大类", "pollution_major_type");
        FIELD_ALIAS_MAP.put("污染类型大类", "pollution_major_type");
        FIELD_ALIAS_MAP.put("污染类别大类", "pollution_major_type");
        FIELD_ALIAS_MAP.put("污染类别", "pollution_major_type");
        FIELD_ALIAS_MAP.put("环境问题类型", "pollution_major_type");
        FIELD_ALIAS_MAP.put("主要污染问题", "pollution_major_type");
        FIELD_ALIAS_MAP.put("污染问题", "pollution_major_type");

        // 污染小类
        FIELD_ALIAS_MAP.put("污染小类", "pollution_type");
        FIELD_ALIAS_MAP.put("具体污染类型", "pollution_type");
        FIELD_ALIAS_MAP.put("具体污染问题", "pollution_type");
        FIELD_ALIAS_MAP.put("污染明细", "pollution_type");

        // 行业
        FIELD_ALIAS_MAP.put("行业大类", "industry_major_type");
        FIELD_ALIAS_MAP.put("行业小类", "industry_type");
        FIELD_ALIAS_MAP.put("行业类型", "industry_type");
        FIELD_ALIAS_MAP.put("行业", "industry_type");

        // 区域
        FIELD_ALIAS_MAP.put("州市", "event_city");
        FIELD_ALIAS_MAP.put("城市", "event_city");
        FIELD_ALIAS_MAP.put("地区", "event_city");
        FIELD_ALIAS_MAP.put("区县", "event_district");
        FIELD_ALIAS_MAP.put("县区", "event_district");

        // 文本
        FIELD_ALIAS_MAP.put("处理结果", "handle_result");
        FIELD_ALIAS_MAP.put("办理结果", "handle_result");
        FIELD_ALIAS_MAP.put("举报内容", "report_content");
        FIELD_ALIAS_MAP.put("投诉内容", "report_content");
    }

    public static String resolveField(String question) {
        if (question == null || question.trim().isEmpty()) {
            return null;
        }

        String q = normalize(question);

        // 明确的小类污染关键词优先识别为 pollution_type
        if (containsAny(q, "废水", "污水", "工业废水",
                "废气", "工业废气", "扬尘", "粉尘", "油烟", "黑烟", "恶臭", "异味",
                "噪音", "噪声", "工业噪声", "固废", "垃圾", "危险废物")) {
            return "pollution_type";
        }

        // 大类污染关键词
        if (containsAny(q, "水污染", "大气污染", "噪声污染", "固废污染")) {
            return "pollution_major_type";
        }

        // 通用污染问题
        if (q.contains("污染")) {
            if (q.contains("小类") || q.contains("明细") || q.contains("具体")) {
                return "pollution_type";
            }
            if (q.contains("类型") || q.contains("类别") || q.contains("问题")) {
                return "pollution_major_type";
            }
        }

        for (Map.Entry<String, String> entry : FIELD_ALIAS_MAP.entrySet()) {
            if (q.contains(normalize(entry.getKey()))) {
                return entry.getValue();
            }
        }
        return null;
    }

    public static String resolvePollutionCategoryValue(String question) {
        if (question == null || question.trim().isEmpty()) {
            return null;
        }

        String q = normalize(question);

        // 大类映射
        if (containsAny(q, "水污染", "废水", "污水")) {
            return "水污染";
        }
        if (containsAny(q, "大气污染", "废气", "扬尘", "粉尘", "油烟", "黑烟", "恶臭", "异味")) {
            return "大气污染";
        }
        if (containsAny(q, "噪声污染", "噪音", "噪声")) {
            return "噪声污染";
        }
        if (containsAny(q, "固废污染", "固废", "垃圾", "危险废物")) {
            return "固废污染";
        }

        return null;
    }

    public static String resolvePollutionKeyword(String question) {
        if (question == null || question.trim().isEmpty()) {
            return null;
        }

        String q = normalize(question);

        String[] keywords = {
                "工业废水", "废水", "污水",
                "工业废气", "废气", "扬尘", "粉尘", "油烟", "黑烟", "恶臭", "异味",
                "工业噪声", "噪音", "噪声",
                "固废", "垃圾", "危险废物"
        };

        for (String keyword : keywords) {
            if (q.contains(normalize(keyword))) {
                return keyword;
            }
        }
        return null;
    }

    private static boolean containsAny(String text, String... arr) {
        for (String item : arr) {
            if (text.contains(normalize(item))) {
                return true;
            }
        }
        return false;
    }

    private static String normalize(String text) {
        return text == null ? "" : text.replace(" ", "").trim();
    }
}