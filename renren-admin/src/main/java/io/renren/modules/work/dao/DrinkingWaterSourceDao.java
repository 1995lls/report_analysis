package io.renren.modules.work.dao;

import io.renren.common.dao.BaseDao;
import io.renren.modules.work.entity.DrinkingWaterSourceEntity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 集中式生活饮用水水源地名单
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-12-19
 */
@Mapper
public interface DrinkingWaterSourceDao extends BaseDao<DrinkingWaterSourceEntity> {

    List<DrinkingWaterSourceEntity> selectAll();
}