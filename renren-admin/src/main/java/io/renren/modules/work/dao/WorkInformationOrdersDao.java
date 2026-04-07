package io.renren.modules.work.dao;

import io.renren.common.dao.BaseDao;
import io.renren.modules.work.entity.WorkInformationOrdersEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 环境举报信息表
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Mapper
public interface WorkInformationOrdersDao extends BaseDao<WorkInformationOrdersEntity> {
	
}