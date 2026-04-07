package io.renren.modules.work.dao;

import io.renren.common.dao.BaseDao;
import io.renren.modules.work.entity.IndustryCategoryEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 行业分类对照表（大类-小类）
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-12-19
 */
@Mapper
public interface IndustryCategoryDao extends BaseDao<IndustryCategoryEntity> {
	
}