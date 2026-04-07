package io.renren.modules.work.service.impl;

import io.renren.modules.work.dao.AnalysisDao;
import io.renren.modules.work.dao.WorkOrdersDao;
import io.renren.modules.work.enums.AnalysisCategoryEnum;
import io.renren.modules.work.enums.RegionLevelEnum;
import io.renren.modules.work.service.AnalysisService;
import io.renren.modules.work.vo.EnvironmentalDataVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalysisServiceImpl implements AnalysisService {

    @Resource
    private WorkOrdersDao workOrdersDao;

    @Resource
    private AnalysisDao analysisDao;

    /**
     * 第三部分
     */

    public List<Map<String, Object>> getTop10IndustryStats(String startTime, String endTime, String platform) {
        return workOrdersDao.getTop10IndustryStats(startTime, endTime, platform);
    }

    public List<Map<String, Object>> getTop10IndustryTrendByYear(String startTime, String endTime, String platform) {
        return workOrdersDao.getTop10IndustryTrendByYear(startTime, endTime, platform);
    }

    public List<Map<String, Object>> getTop3IndustriesByAllCities(String startTime, String endTime, String platform) {
        return workOrdersDao.getTop3IndustriesByAllCities(startTime, endTime, platform);
    }

    public List<Map<String, Object>> getTop3IndustriesByAllDistricts(String startTime, String endTime, String platform) {
        return workOrdersDao.getTop3IndustriesByAllDistricts(startTime, endTime, platform);
    }

    /**
     * 获取完整的行业趋势统计信息
     * @param params 参数
     * @return 完整报告
     */
    @Override
    public Map<String, List<Map<String, Object>>> getTop10Industries(Map<String, Object> params) {
        Map<String, List<Map<String, Object>>> report = new HashMap<>();
        String startTime = (String) params.get("startTime");
        String endTime = (String) params.get("endTime");
        String platform = (String) params.get("platform");

        report.put("top10IndustryStats", getTop10IndustryStats(startTime, endTime, platform));
        report.put("top10IndustryTrendByYear", getTop10IndustryTrendByYear(startTime, endTime, platform));

        return report;
    }

    /**
     * 获取完整的行业统计表
     * @param params 参数
     * @return 完整报告
     */
    @Override
    public Map<String, List<Map<String, Object>>> getTop3Industries(Map<String, Object> params) {
        Map<String, List<Map<String, Object>>> report = new HashMap<>();
        String startTime = (String) params.get("startTime");
        String endTime = (String) params.get("endTime");
        String platform = (String) params.get("platform");

        report.put("top3IndustriesByAllCities", getTop3IndustriesByAllCities(startTime, endTime, platform));
        report.put("top3IndustriesByAllDistricts", getTop3IndustriesByAllDistricts(startTime, endTime, platform));

        return report;
    }

    /************************************************* 第四部分***********************************************************/

    public List<Map<String, Object>> getTop2PollutionTypesByCity(String startTime, String endTime, String platform) {
        return analysisDao.getTop2PollutionTypesByCity(startTime, endTime, platform);
    }

    public List<Map<String, Object>> getTop2PollutionTypesByDistrict(String startTime, String endTime, String platform) {
        return analysisDao.getTop2PollutionTypesByDistrict(startTime, endTime, platform);
    }

    /**
     * 获取完整的污染统计表
     * @param params 参数
     * @return 完整报告
     */
    @Override
    public Map<String, List<Map<String, Object>>> getTop2PollutionTypes(Map<String, Object> params) {
        Map<String, List<Map<String, Object>>> report = new HashMap<>();
        String startTime = (String) params.get("startTime");
        String endTime = (String) params.get("endTime");
        String platform = (String) params.get("platform");

        report.put("top2PollutionTypesByCity", getTop2PollutionTypesByCity(startTime, endTime, platform));
        report.put("top2PollutionTypesByDistrict", getTop2PollutionTypesByDistrict(startTime, endTime, platform));

        return report;
    }

    // ===== 新增工具方法：生成动态 SQL 片段 =====
    private Map<String, String> buildYearColumnsAndJoins(String startTime, String endTime) {
        int startYear = Integer.parseInt(startTime.substring(0, 4));
        int endYear = Integer.parseInt(endTime.substring(0, 4));

        StringBuilder yearColumns = new StringBuilder();
        StringBuilder yearJoins = new StringBuilder();

        for (int year = startYear; year <= endYear; year++) {
            if (yearColumns.length() > 0) {
                yearColumns.append(", ");
            }
            // 列名：COALESCE(y2020.cnt, 0) AS `2020`
            yearColumns.append("COALESCE(y").append(year).append(".cnt, 0) AS `").append(year).append("`");

            // 每个 LEFT JOIN
            yearJoins.append(" LEFT JOIN (SELECT pollution_type, cnt FROM yearly_stats WHERE yr = ")
                    .append(year)
                    .append(") y")
                    .append(year)
                    .append(" ON t.pollution_type = y")
                    .append(year)
                    .append(".pollution_type");
        }

        Map<String, String> result = new HashMap<>();
        result.put("yearColumns", yearColumns.toString());
        result.put("yearJoins", yearJoins.toString());
        return result;
    }

    // ===== 表10：主查询方法 =====
    public List<Map<String, Object>> getTop10PollutionTypesByYear(String startTime, String endTime, String platform) {
        // 2. 动态生成 SQL 片段（仅限数字年份，安全）
        Map<String, String> dynamicParts = buildYearColumnsAndJoins(startTime, endTime);

        // 3. 调用 DAO（传整个 Map）
        return analysisDao.getTop10PollutionTypesByYear("pollution_type", startTime, endTime, 10, dynamicParts.get("yearColumns"), dynamicParts.get("yearJoins"),platform);
    }

    public List<Map<String, Object>> getTop10PollutionTrendByYear(String startTime, String endTime, String platform) {
        return analysisDao.getTop10PollutionTrendByYear("pollution_type", startTime, endTime, 10, platform);
    }

    // ===== 表10：主查询方法 =====
    public List<Map<String, Object>> getTopPollutionMajorTypesByYear(String startTime, String endTime, String platform) {
        // 2. 动态生成 SQL 片段（仅限数字年份，安全）
        Map<String, String> dynamicParts = buildYearColumnsAndJoins(startTime, endTime);

        // 3. 调用 DAO（传整个 Map）
        return analysisDao.getTop10PollutionTypesByYear("pollution_major_type", startTime, endTime, 10, dynamicParts.get("yearColumns"), dynamicParts.get("yearJoins"),platform);
    }

    public List<Map<String, Object>> getTopPollutionMajorTrendByYear(String startTime, String endTime, String platform) {
        return analysisDao.getTop10PollutionTrendByYear("pollution_major_type", startTime, endTime, 10, platform);
    }

    @Override
    public Map<String, List<Map<String, Object>>> getTopPollutionMajorReport(Map<String, Object> params) {
        Map<String, List<Map<String, Object>>> report = new HashMap<>();
        String startTime = (String) params.get("startTime");
        String endTime = (String) params.get("endTime");
        String platform = (String) params.get("platform");

        report.put("topPollutionMajorTypesByYear", getTopPollutionMajorTypesByYear(startTime, endTime, platform));
        report.put("topPollutionMajorTrendByYear", getTopPollutionMajorTrendByYear(startTime, endTime, platform));

        return report;
    }

    @Override
    public Map<String, List<Map<String, Object>>> getTop10PollutionReport(Map<String, Object> params) {
        Map<String, List<Map<String, Object>>> report = new HashMap<>();
        String startTime = (String) params.get("startTime");
        String endTime = (String) params.get("endTime");
        String platform = (String) params.get("platform");

        report.put("top10PollutionTypesByYear", getTop10PollutionTypesByYear(startTime, endTime, platform));
        report.put("top10PollutionTrendByYear", getTop10PollutionTrendByYear(startTime, endTime, platform));

        return report;
    }

    /************************************************************* 第五部分******************************************************/

    /**
     * 生成行业类别与区域分布统计表（州市级别）
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param platform 平台
     * @return 统计结果
     */
    public List<EnvironmentalDataVO> getCategoryRegionDistribution(
            AnalysisCategoryEnum category,
            RegionLevelEnum regionLevel,
            String startTime,
            String endTime,
            String platform,
            int topCategory,
            int topRegion
    ) {

        List<Map<String, Object>> raw =
                workOrdersDao.getCategoryRegionDistribution(
                        category.getColumn(),
                        regionLevel.getColumn(),
                        category.isNeedSplit(),
                        startTime,
                        endTime,
                        platform
                );

        // category -> region -> count
        Map<String, Map<String, Integer>> grouped =
                raw.stream().collect(Collectors.groupingBy(
                        r -> (String) r.get("category"),
                        Collectors.toMap(
                                r -> (String) r.get("region"),
                                r -> ((Number) r.get("cnt")).intValue(),
                                Integer::sum
                        )
                ));

        return grouped.entrySet().stream()
                // Top N 分类
                .sorted((a, b) ->
                        b.getValue().values().stream().mapToInt(i -> i).sum()
                                - a.getValue().values().stream().mapToInt(i -> i).sum())
                .limit(topCategory)
                .map(e -> {
                    List<String> regions = e.getValue().entrySet().stream()
                            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                            // 不再 limit
                            .map(Map.Entry::getKey)
                            .collect(Collectors.toList());

                    return new EnvironmentalDataVO(e.getKey(), regions);
                })
                .collect(Collectors.toList());
    }
    @Override
    public Map<String, List<EnvironmentalDataVO>> getCompleteCrossAnalysis(
            Map<String, Object> params) {

        String startTime = (String) params.get("startTime");
        String endTime = (String) params.get("endTime");
        String platform = (String) params.get("platform");

        Map<String, List<EnvironmentalDataVO>> report = new HashMap<>();

        report.put("industryCityDistribution",
                getCategoryRegionDistribution(
                        AnalysisCategoryEnum.INDUSTRY,
                        RegionLevelEnum.CITY,
                        startTime, endTime, platform,
                        5, 5));

        report.put("industryCountyDistribution",
                getCategoryRegionDistribution(
                        AnalysisCategoryEnum.INDUSTRY,
                        RegionLevelEnum.COUNTY,
                        startTime, endTime, platform,
                        5, 5));

        report.put("pollutionCityDistribution",
                getCategoryRegionDistribution(
                        AnalysisCategoryEnum.POLLUTION,
                        RegionLevelEnum.CITY,
                        startTime, endTime, platform,
                        5, 5));

        report.put("pollutionCountyDistribution",
                getCategoryRegionDistribution(
                        AnalysisCategoryEnum.POLLUTION,
                        RegionLevelEnum.COUNTY,
                        startTime, endTime, platform,
                        5, 5));

        return report;
    }


    /**********************************************第2部分****************************************************/
    @Override
    public Map<String, Object> getComplaintsByCountyReport(Map<String, Object> params) {
        String startTime = (String) params.get("startTime");
        String endTime = (String) params.get("endTime");
        String platform = (String) params.get("platform");

        // table：全部区县排行
        List<Map<String, Object>> tableData = analysisDao.getComplaintsByCounty(startTime, endTime, platform);

        // trend：前十区县趋势原始数据
        List<Map<String, Object>> trendRaw = analysisDao.getComplaintsByCountyTrend(startTime, endTime, platform);

        // 1. 从 trendRaw 中提取 years，自动去重并排序
        Set<Integer> yearSet = new TreeSet<>();
        for (Map<String, Object> row : trendRaw) {
            if (row.get("year") != null) {
                yearSet.add(((Number) row.get("year")).intValue());
            }
        }
        List<Integer> years = new ArrayList<>(yearSet);

        // 2. 组装 trend
        Map<String, Map<Integer, Integer>> tempMap = new LinkedHashMap<>();

        for (Map<String, Object> row : trendRaw) {
            String city = row.get("city") == null ? "" : row.get("city").toString();
            String district = row.get("district") == null ? "" : row.get("district").toString();
            Integer year = row.get("year") == null ? 0 : ((Number) row.get("year")).intValue();
            Integer quantity = row.get("quantity") == null ? 0 : ((Number) row.get("quantity")).intValue();

            String name = city + "-" + district;
            tempMap.putIfAbsent(name, new LinkedHashMap<>());
            tempMap.get(name).put(year, quantity);
        }

        List<Map<String, Object>> trendSeries = new ArrayList<>();
        for (Map.Entry<String, Map<Integer, Integer>> entry : tempMap.entrySet()) {
            Map<String, Object> seriesItem = new HashMap<>();
            seriesItem.put("name", entry.getKey());

            List<Integer> data = new ArrayList<>();
            for (Integer year : years) {
                data.add(entry.getValue().getOrDefault(year, 0));
            }

            seriesItem.put("data", data);
            trendSeries.add(seriesItem);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("table", tableData);
        result.put("trend", trendSeries);
        result.put("years", years);
        return result;
    }

    /**
     * 2.1 全省累计投诉举报统计（按年、分渠道）
     */
    @Override
    public Map<String, Object> getProvinceComplaintsSummary(Map<String, Object> params) {
        String startTime = (String) params.get("startTime");
        String endTime = (String) params.get("endTime");
        String platform = (String) params.get("platform");
        // 解析起止年份
        int startYear = Integer.parseInt(startTime.substring(0, 4));
        int endYear = Integer.parseInt(endTime.substring(0, 4));

        // 调用 DAO 获取原始数据：List<Map<year, {12345: x, bu: y}>>
        List<Map<String, Object>> rawData = analysisDao.getComplaintsByYearAndPlatform(startTime, endTime, platform);

        // 构建年份 -> 数据的映射
        Map<Integer, Map<String, Integer>> yearDataMap = new HashMap<>();
        for (int y = startYear; y <= endYear; y++) {
            yearDataMap.put(y, new HashMap<>(Map.of("12345", 0, "bu", 0)));
        }

        for (Map<String, Object> row : rawData) {
            int year = ((Number) row.get("year")).intValue();
            String channel = (String) row.get("channel");
            int count = ((Number) row.get("cnt")).intValue();

            if (!yearDataMap.containsKey(year)) {
                continue;
            }

            if ("12345".equals(channel)) {
                yearDataMap.get(year).put("12345", count);
            } else if ("部平台".equals(channel)) {
                yearDataMap.get(year).put("bu", count);
            }
        }

        // 准备结果表结构
        List<Map<String, Object>> tableData = new ArrayList<>();
        List<Integer> years = new ArrayList<>();
        for (int y = startYear; y <= endYear; y++) {
            years.add(y);
        }

        // 行1: 12345
        Map<String, Object> row12345 = new LinkedHashMap<>();
        row12345.put("channel", "12345");
        int total12345 = 0;
        for (Integer y : years) {
            int val = yearDataMap.get(y).get("12345");
            row12345.put(y.toString(), val);
            total12345 += val;
        }
        row12345.put("total", total12345);
        tableData.add(row12345);

        // 行2: 部平台
        Map<String, Object> rowBu = new LinkedHashMap<>();
        rowBu.put("channel", "部平台");
        int totalBu = 0;
        for (Integer y : years) {
            int val = yearDataMap.get(y).get("bu");
            rowBu.put(y.toString(), val);
            totalBu += val;
        }
        rowBu.put("total", totalBu);
        tableData.add(rowBu);

        // 行3: 合计
        Map<String, Object> rowTotal = new LinkedHashMap<>();
        rowTotal.put("channel", "合计");
        int grandTotal = 0;
        for (Integer y : years) {
            int sum = yearDataMap.get(y).get("12345") + yearDataMap.get(y).get("bu");
            rowTotal.put(y.toString(), sum);
            grandTotal += sum;
        }
        rowTotal.put("total", grandTotal);
        tableData.add(rowTotal);

        // 行4: 环比（%）
        Map<String, Object> rowChain = new LinkedHashMap<>();
        rowChain.put("channel", "环比（%）");
        for (int i = 0; i < years.size(); i++) {
            Integer y = years.get(i);
            if (i == 0) {
                rowChain.put(y.toString(), "-");
            } else {
                Integer prevY = years.get(i - 1);
                int curr = (int) rowTotal.get(y.toString());
                int prev = (int) rowTotal.get(prevY.toString());
                if (prev == 0) {
                    rowChain.put(y.toString(), prev == 0 && curr == 0 ? "0" : "∞");
                } else {
                    double rate = ((double) (curr - prev) / prev) * 100;
                    rowChain.put(y.toString(), String.format("%.2f", rate));
                }
            }
        }
        rowChain.put("total", "-");
        tableData.add(rowChain);

        // 行5: 同比（%）——假设同比是与上一年比（同环比逻辑），或可定义为 vs 某基准年（此处按常规理解：vs 上年）
        // 若需 vs 固定年（如2021），需调整。这里仍按相邻年计算（实际同比通常也是 vs 上年同期）
        // 所以同比在此场景下与环比一致？但需求可能指"与上年同期比"，而我们只有年总量，故同比=环比
        // 若业务有不同定义，请调整
        Map<String, Object> rowYearOnYear = new LinkedHashMap<>();
        rowYearOnYear.put("channel", "同比（%）");
        for (int i = 0; i < years.size(); i++) {
            Integer y = years.get(i);
            if (i == 0) {
                rowYearOnYear.put(y.toString(), "-");
            } else {
                Integer prevY = years.get(i - 1);
                int curr = (int) rowTotal.get(y.toString());
                int prev = (int) rowTotal.get(prevY.toString());
                if (prev == 0) {
                    rowYearOnYear.put(y.toString(), prev == 0 && curr == 0 ? "0" : "∞");
                } else {
                    double rate = ((double) (curr - prev) / prev) * 100;
                    rowYearOnYear.put(y.toString(), String.format("%.2f", rate));
                }
            }
        }
        rowYearOnYear.put("total", "-");
        tableData.add(rowYearOnYear);

        // 趋势图数据：两个系列
        List<Map<String, Object>> trendSeries = new ArrayList<>();
        Map<String, Object> series12345 = new HashMap<>();
        series12345.put("name", "12345");
        series12345.put("data", years.stream().map(y -> yearDataMap.get(y).get("12345")).collect(Collectors.toList()));
        trendSeries.add(series12345);

        Map<String, Object> seriesBu = new HashMap<>();
        seriesBu.put("name", "部平台");
        seriesBu.put("data", years.stream().map(y -> yearDataMap.get(y).get("bu")).collect(Collectors.toList()));
        trendSeries.add(seriesBu);

        Map<String, Object> result = new HashMap<>();
        result.put("table", tableData);
        result.put("trend", trendSeries);
        result.put("years", years);

        return result;
    }

    /**
     * 获取云南省州市热力图数据
     * @param params 参数
     * @return 热力图数据
     */
    @Override
    public Map<String, Object> getYunnanHeatmapData(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        String startTime = (String) params.get("startTime");
        String endTime = (String) params.get("endTime");
        String platform = (String) params.get("platform");

        // 获取州市统计数据
        List<Map<String, Object>> cityStats = analysisDao.getYunnanCityStats(startTime, endTime, platform);

        result.put("cityStats", cityStats);
        return result;
    }

    /**
     * 2.2 按州市统计：各州市分年度投诉量、总计、占比、排名
     */
    @Override
    public Map<String, Object> getComplaintsByCityReport(Map<String, Object> params) {
        String startTime = (String) params.get("startTime");
        String endTime = (String) params.get("endTime");
        String platform = (String) params.get("platform");

        // 1. 获取原始数据：按 city + year 聚合
        List<Map<String, Object>> rawData = analysisDao.getComplaintsByCityAndYear(startTime, endTime, platform);

        // 2. 提取年份列表
        int startYear = Integer.parseInt(startTime.substring(0, 4));
        int endYear = Integer.parseInt(endTime.substring(0, 4));
        List<Integer> years = new ArrayList<>();
        for (int y = startYear; y <= endYear; y++) {
            years.add(y);
        }

        // 3. 构建 city -> {year: count} 的映射
        Map<String, Map<Integer, Integer>> cityYearMap = new HashMap<>();
        int grandTotal = 0;

        for (Map<String, Object> row : rawData) {
            String city = (String) row.get("event_city");
            Integer year = ((Number) row.get("report_year")).intValue();
            Integer count = ((Number) row.get("cnt")).intValue();

            cityYearMap.computeIfAbsent(city, k -> new HashMap<>());
            cityYearMap.get(city).put(year, count);
            grandTotal += count;
        }

        // 4. 补全缺失年份为 0，并计算总计
        List<Map<String, Object>> tableRows = new ArrayList<>();
        for (Map.Entry<String, Map<Integer, Integer>> entry : cityYearMap.entrySet()) {
            String city = entry.getKey();
            Map<Integer, Integer> yearCounts = entry.getValue();

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("区域", city);

            int total = 0;
            for (Integer year : years) {
                int count = yearCounts.getOrDefault(year, 0);
                row.put(year.toString(), count);
                total += count;
            }
            row.put("总计", total);
            tableRows.add(row);
        }

        // 5. 按总计降序排序并添加排名
        tableRows.sort((a, b) -> {
            Integer totalA = (Integer) a.get("总计");
            Integer totalB = (Integer) b.get("总计");
            return totalB.compareTo(totalA); // 降序
        });

        for (int i = 0; i < tableRows.size(); i++) {
            tableRows.get(i).put("排名", i + 1);
        }

        // 6. 计算占比（保留两位小数）
        for (Map<String, Object> row : tableRows) {
            Integer total = (Integer) row.get("总计");
            double ratio = grandTotal > 0 ? (total * 100.0 / grandTotal) : 0.0;
            row.put("占比", String.format("%.2f%%", ratio));
        }

        // 7. 准备热力图/柱状图数据（图3）
        List<Map<String, Object>> heatmapData = tableRows.stream()
                .map(row -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("name", row.get("区域"));
                    item.put("value", row.get("总计"));
                    return item;
                })
                .collect(Collectors.toList());

        // 8. 准备趋势图数据（图4）：每个城市一条线
        List<Map<String, Object>> trendSeries = new ArrayList<>();
        for (Map<String, Object> row : tableRows) {
            Map<String, Object> series = new HashMap<>();
            series.put("name", row.get("区域"));
            List<Integer> data = new ArrayList<>();
            for (Integer year : years) {
                data.add((Integer) row.get(year.toString()));
            }
            series.put("data", data);
            trendSeries.add(series);
        }

        // 9. 返回完整结果
        Map<String, Object> result = new HashMap<>();
        result.put("table", tableRows);
        result.put("heatmap", heatmapData);      // 图3：柱状图/热力图
        result.put("trend", trendSeries);       // 图4：多曲线趋势图
        result.put("years", years);
        result.put("grandTotal", grandTotal);

        return result;
    }

    public List<Map<String, Object>> getMonthlyComplaintsByCityComparison(String reportMonth, String platform) {
        if (reportMonth == null || !reportMonth.matches("\\d{4}-\\d{2}")) {
            throw new IllegalArgumentException("reportMonth must be in format 'YYYY-MM'");
        }

        String[] parts = reportMonth.split("-");
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);

        // === 动态列名生成 ===
        String currentLabel = year + "年 " + month + "月";
        String lastMonthLabel;
        if (month == 1) {
            lastMonthLabel = (year - 1) + "年 12月";
        } else {
            lastMonthLabel = year + "年 " + (month - 1) + "月";
        }
        String sameYearLastMonthLabel = (year - 1) + "年 " + month + "月";
        String ytdCurrentLabel = year + "年累计（件）";
        String ytdYoyLabel = year + "年累计 同比（%）";

        // === 时间参数计算 ===
        String currentMonth = reportMonth; // e.g., "2025-09"

        String lastMonth;
        if (month == 1) {
            lastMonth = (year - 1) + "-12";
        } else {
            lastMonth = year + "-" + String.format("%02d", month - 1);
        }

        String sameMonthLastYear = (year - 1) + "-" + String.format("%02d", month);

        String yearStart = year + "-01";
        String lastYearStart = (year - 1) + "-01";
        String lastYearEnd = (year - 1) + "-" + String.format("%02d", month);

        // === 调用 DAO 获取原始数据 ===
        List<Map<String, Object>> rawData = analysisDao.getMonthlyComplaintsByCityComparison(
                currentMonth,
                lastMonth,
                sameMonthLastYear,
                yearStart,
                currentMonth,
                lastYearStart,
                lastYearEnd,
                platform
        );

        // === 初始化合计累加器 ===
        int totalCurrent = 0;
        int totalLastMonth = 0;
        int totalSameLastYear = 0;
        int totalYtdCurrent = 0;
        int totalYtdLastYear = 0;

        // === 处理每行州市数据 ===
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rawData) {
            String city = (String) row.get("州（市）");
            int current = safeGetInt(row, "current_month");
            int lastMonthVal = safeGetInt(row, "last_month");
            int sameLastYear = safeGetInt(row, "same_month_last_year");
            int ytdCurrent = safeGetInt(row, "ytd_current");
            int ytdLastYear = safeGetInt(row, "ytd_last_year");

            totalCurrent += current;
            totalLastMonth += lastMonthVal;
            totalSameLastYear += sameLastYear;
            totalYtdCurrent += ytdCurrent;
            totalYtdLastYear += ytdLastYear;

            // 同比（vs 去年同月）
            double yoy = calculatePercentage(current, sameLastYear);
            // 环比（vs 上月）
            double mom = calculatePercentage(current, lastMonthVal);
            // 年度累计同比
            double ytdYoy = calculatePercentage(ytdCurrent, ytdLastYear);

            Map<String, Object> newRow = new LinkedHashMap<>();
            newRow.put("州（市）", city);
            newRow.put(currentLabel, current);
            newRow.put(lastMonthLabel, lastMonthVal);
            newRow.put(sameYearLastMonthLabel, sameLastYear);
            newRow.put("同比（%）", yoy);
            newRow.put("环比（%）", mom);
            newRow.put(ytdCurrentLabel, ytdCurrent);
            newRow.put(ytdYoyLabel, ytdYoy);

            result.add(newRow);
        }

        // === 构建"合计"行 ===
        double totalYoy = calculatePercentage(totalCurrent, totalSameLastYear);
        double totalMom = calculatePercentage(totalCurrent, totalLastMonth);
        double totalYtdYoy = calculatePercentage(totalYtdCurrent, totalYtdLastYear);

        Map<String, Object> totalRow = new LinkedHashMap<>();
        totalRow.put("州（市）", "合计");
        totalRow.put(currentLabel, totalCurrent);
        totalRow.put(lastMonthLabel, totalLastMonth);
        totalRow.put(sameYearLastMonthLabel, totalSameLastYear);
        totalRow.put("同比（%）", totalYoy);
        totalRow.put("环比（%）", totalMom);
        totalRow.put(ytdCurrentLabel, totalYtdCurrent);
        totalRow.put(ytdYoyLabel, totalYtdYoy);

        result.add(totalRow);

        return result;
    }

    // --- 辅助方法 ---

    private int safeGetInt(Map<String, Object> map, String key) {
        Object val = map.get(key);
        if (val == null) return 0;
        if (val instanceof Number) return ((Number) val).intValue();
        return 0;
    }

    /**
     * 计算增长率百分比：(current - base) / base * 100
     * 特殊处理：base=0 时，若 current=0 则返回 0.0；否则返回 Double.POSITIVE_INFINITY（前端可显示为 "↑∞" 或 "--"）
     */
    private double calculatePercentage(int current, int base) {
        if (base == 0) {
            return (current == 0) ? 0.0 : Double.POSITIVE_INFINITY;
        }
        return ((double) (current - base) / base) * 100;
    }

    /**
     * 获取图2所需数据：当前年与去年同期月度投诉量对比（1月 ~ reportMonth）
     * @param reportMonth 格式：YYYY-MM
     * @param platform 平台
     * @return 包含 months, currentYearData, lastYearData 的 Map
     */

    public Map<String, Object> getMonthlyComplaintTrendForChart2(String reportMonth, String platform) {
        if (reportMonth == null || !reportMonth.matches("\\d{4}-\\d{2}")) {
            throw new IllegalArgumentException("reportMonth must be in format 'YYYY-MM'");
        }

        String[] parts = reportMonth.split("-");
        int currentYear = Integer.parseInt(parts[0]);
        int monthCount = Integer.parseInt(parts[1]); // 1 ~ 12

        // 获取月份标签（1月, 2月, ..., N月）
        List<String> months = new ArrayList<>();
        for (int i = 1; i <= monthCount; i++) {
            months.add(i + "月");
        }

        // 调用 DAO 查询两年的月度数据（1 ~ monthCount）
        List<Map<String, Object>> currentYearList = analysisDao.getMonthlyComplaintsByYear(currentYear, monthCount, platform);
        List<Map<String, Object>> lastYearList = analysisDao.getMonthlyComplaintsByYear(currentYear - 1, monthCount, platform);

        // 构建默认为0的映射
        Map<Integer, Integer> currentMap = new HashMap<>();
        Map<Integer, Integer> lastMap = new HashMap<>();
        for (int i = 1; i <= monthCount; i++) {
            currentMap.put(i, 0);
            lastMap.put(i, 0);
        }

        for (Map<String, Object> row : currentYearList) {
            int month = ((Number) row.get("month")).intValue();
            int count = ((Number) row.get("count")).intValue();
            if (month >= 1 && month <= monthCount) {
                currentMap.put(month, count);
            }
        }

        for (Map<String, Object> row : lastYearList) {
            int month = ((Number) row.get("month")).intValue();
            int count = ((Number) row.get("count")).intValue();
            if (month >= 1 && month <= monthCount) {
                lastMap.put(month, count);
            }
        }

        // 按月顺序提取
        List<Integer> currentData = new ArrayList<>();
        List<Integer> lastData = new ArrayList<>();
        for (int i = 1; i <= monthCount; i++) {
            currentData.add(currentMap.get(i));
            lastData.add(lastMap.get(i));
        }

        Map<String, Object> result = new HashMap<>();
        result.put("months", months);
        result.put("currentYearData", currentData);
        result.put("lastYearData", lastData);

        return result;
    }

    @Override
    public Map<String, Object> getMonthlyComplaint(Map<String, Object> params) {
        Map<String, Object> report = new HashMap<>();
        String reportMonth = (String) params.get("reportMonth");
        String platform = (String) params.get("platform");

        report.put("monthlyComplaint", getMonthlyComplaintsByCityComparison(reportMonth, platform));
        report.put("monthlyComplaintTrendForChart2", getMonthlyComplaintTrendForChart2(reportMonth, platform));

        return report;
    }
}
