package io.renren.modules.work.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 分析数据模块
 *
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Mapper
public interface AnalysisDao {
    // 3.2 各州市污染类型 Top2（大类 + 小类）
    List<Map<String, Object>> getTop2PollutionTypesByCity(@Param("startTime") String startTime,
                                                          @Param("endTime") String endTime,
                                                          @Param("platform") String platform);

    // 3.3 各区县污染类型 Top2（大类 + 小类）
    List<Map<String, Object>> getTop2PollutionTypesByDistrict(@Param("startTime") String startTime,
                                                              @Param("endTime") String endTime,
                                                              @Param("platform") String platform);

        /**
         * 获取指定年份范围内前10污染类型的年度统计（动态年份列）
         */
        List<Map<String, Object>> getTop10PollutionTypesByYear(@Param("type") String type,
                                                               @Param("startTime") String startTime,
                                                               @Param("endTime") String endTime,
                                                               @Param("limit") Integer limit,
                                                               @Param("yearColumns") String yearColumns,
                                                               @Param("yearJoins") String yearJoins,
                                                               @Param("platform") String platform);

        /**
         * 获取指定年份范围内前10污染大类/小类的年度趋势
         */
        List<Map<String, Object>> getTop10PollutionTrendByYear(@Param("type") String type,
                                                               @Param("startTime") String startTime,
                                                               @Param("endTime") String endTime,
                                                               @Param("limit") Integer limit,
                                                               @Param("platform") String platform);


    //第2个模块
    // 按县市区统计投诉量（带排名）
    List<Map<String, Object>> getComplaintsByCounty(String startTime, String endTime,@Param("platform") String platform);

    List<Map<String, Object>> getComplaintsByYearAndPlatform(@Param("startTime") String startTime, @Param("endTime") String endTime,
                                                             @Param("platform") String platform);
    /**
     * 获取云南省州市投诉举报件数量统计
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 云南省州市统计数据
     */
    List<Map<String, Object>> getYunnanCityStats(@Param("startTime") String startTime, @Param("endTime") String endTime,
                                                 @Param("platform") String platform);
    /**
     * 按州市 + 年份 统计投诉举报数量
     * @param startTime 开始时间（格式：yyyy-MM-dd HH:mm:ss）
     * @param endTime 结束时间
     * @return List<{event_city, report_year, cnt}>
     */
    List<Map<String, Object>> getComplaintsByCityAndYear(@Param("startTime") String startTime,
                                                         @Param("endTime") String endTime,
                                                         @Param("platform") String platform);

    List<Map<String, Object>> getMonthlyComplaintsByCityComparison(
            @Param("currentMonth") String currentMonth,
            @Param("lastMonth") String lastMonth,
            @Param("sameMonthLastYear") String sameMonthLastYear,
            @Param("yearStart") String yearStart,
            @Param("currentMonthEnd") String currentMonthEnd,
            @Param("lastYearStart") String lastYearStart,
            @Param("lastYearEnd") String lastYearEnd,
            @Param("platform") String platform
    );
    List<Map<String, Object>> getComplaintsByCountyTrend(@Param("startTime") String startTime,
                                                         @Param("endTime") String endTime,
                                                         @Param("platform") String platform);
    List<Map<String, Object>> getMonthlyComplaintsByYear(@Param("year") int year, @Param("maxMonth") int maxMonth,@Param("platform") String platform);
}