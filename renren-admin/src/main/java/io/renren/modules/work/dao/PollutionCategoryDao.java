package io.renren.modules.work.dao;

import io.renren.common.dao.BaseDao;
import io.renren.modules.work.entity.PollutionCategoryEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 污染分类对照表
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-12-19
 */
@Mapper
public interface PollutionCategoryDao extends BaseDao<PollutionCategoryEntity> {
	
}