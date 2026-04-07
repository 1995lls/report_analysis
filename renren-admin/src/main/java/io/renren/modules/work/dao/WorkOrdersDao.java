package io.renren.modules.work.dao;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.renren.common.dao.BaseDao;
import io.renren.modules.work.entity.WorkOrdersEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 总表汇总
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Mapper
public interface WorkOrdersDao extends BaseDao<WorkOrdersEntity> {

    List<WorkOrdersEntity> selectUnHandledOrders();

    void deleteByPlatform(@Param("platform") Integer platform);
    /**
     * 根据受理编号判断是否存在
     */
    default boolean existsByAcceptNo(String acceptNo) {
        return this.selectCount(
                new QueryWrapper<WorkOrdersEntity>()
                        .eq("accept_no", acceptNo)
        ) > 0;
    }

    /**
     * 批量查询已存在的受理编号
     */
    List<String> selectExistingAcceptNos(@Param("platform") String platform,@Param("acceptNos") List<String> acceptNos);

    void updateInvolveFlags(@Param("id") Long id,
                            @Param("water") Integer water,
                            @Param("lake") Integer lake,
                            @Param("phosphogypsum") Integer phosphogypsum,
                            @Param("heavyMetal") Integer heavyMetal,
                            @Param("workstyle") Integer workstyle);
    // 表6：全省前10行业统计（含数量、占比）
    List<Map<String, Object>> getTop10IndustryStats(@Param("startTime") String startTime,
                                                    @Param("endTime") String endTime,
                                                    @Param("platform") String platform);

    // 图5：前10行业年度趋势数据（按年聚合）
    List<Map<String, Object>> getTop10IndustryTrendByYear(@Param("startTime") String startTime,
                                                          @Param("endTime") String endTime,
                                                          @Param("platform") String platform);

    List<Map<String, Object>> getTop3IndustriesByAllCities(@Param("startTime") String startTime,
                                                           @Param("endTime") String endTime,
                                                           @Param("platform") String platform);
    List<Map<String, Object>> getTop3IndustriesByAllDistricts(@Param("startTime") String startTime,
                                                              @Param("endTime") String endTime,
                                                              @Param("platform") String platform);
    /**
     * 分类 × 区域 分布统计（通用）
     *
     * @param categoryColumn 分类字段（industry_type / pollution_type）
     * @param regionColumn   区域字段（event_city / event_district）
     * @param needSplit      是否需要拆分（污染类型）
     * @param startTime      开始时间
     * @param endTime        结束时间
     * @param platform       平台
     */
    List<Map<String, Object>> getCategoryRegionDistribution(
            @Param("categoryColumn") String categoryColumn,
            @Param("regionColumn") String regionColumn,
            @Param("needSplit") boolean needSplit,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime,
            @Param("platform") String platform
    );


    /**
     * 获取指定时间段内的前N个行业类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param limit 限制数量
     * @return 行业类型列表
     */
    List<String> getTopIndustriesByCount(@Param("startTime") String startTime,
                                         @Param("endTime") String endTime,
                                         @Param("limit") int limit,
                                         @Param("platform") String platform);

    /**
     * 获取指定时间段内的前N个污染类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param limit 限制数量
     * @return 污染类型列表
     */
    List<String> getTopPollutionTypesByCount(@Param("startTime") String startTime,
                                             @Param("endTime") String endTime,
                                             @Param("limit") int limit,
                                             @Param("platform") String platform);
    int normalizeDistrict();

    int normalizeCityByDistrict();
}