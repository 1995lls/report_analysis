package io.renren.modules.work.dao;

import io.renren.common.dao.BaseDao;

import io.renren.modules.work.entity.PollutionMajorRuleEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 污染大类识别规则（工业级）
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2026-01-08
 */
@Mapper
public interface PollutionMajorRuleDao extends BaseDao<PollutionMajorRuleEntity> {
    @Select("select * from pollution_major_rule where enabled=1 order by priority asc")
    List<PollutionMajorRuleEntity> selectEnabled();
}