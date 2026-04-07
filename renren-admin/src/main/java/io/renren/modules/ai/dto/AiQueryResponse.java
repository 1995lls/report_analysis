package io.renren.modules.ai.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * AI 问答响应
 */
@Data
public class AiQueryResponse {
    private String question;
    private String sql;
    private List<String> columns;
    private List<List<Object>> rows;
    private String summary;
    private List<Map<String, Object>> explain;
    private Boolean success;
    private String error;
    private Map<String, Object> chart;

    // 新增：聊天框摘要排名表
    private List<String> summaryColumns;
    private List<List<Object>> summaryRows;

    // 新增：下载信息
    private Map<String, Object> download;
}