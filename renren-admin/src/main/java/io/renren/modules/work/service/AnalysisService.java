package io.renren.modules.work.service;

import io.renren.modules.work.vo.EnvironmentalDataVO;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface AnalysisService {
    Map<String, List<EnvironmentalDataVO>> getCompleteCrossAnalysis(Map<String, Object> params);
    Map<String, List<Map<String, Object>>> getTop3Industries(Map<String, Object> params);
    Map<String, List<Map<String, Object>>> getTop10Industries(Map<String, Object> params);
    Map<String, List<Map<String, Object>>> getTop2PollutionTypes(Map<String, Object> params);
    Map<String, List<Map<String, Object>>> getTop10PollutionReport(Map<String, Object> params);
    Map<String, List<Map<String, Object>>> getTopPollutionMajorReport(Map<String, Object> params);


    Map<String, Object> getComplaintsByCountyReport(Map<String, Object> params);
    Map<String, Object> getProvinceComplaintsSummary(Map<String, Object> params);
    Map<String, Object> getYunnanHeatmapData(Map<String, Object> params);
    Map<String, Object> getComplaintsByCityReport(Map<String, Object> params);
    Map<String, Object> getMonthlyComplaint(Map<String, Object> params);
}
