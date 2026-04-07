package io.renren.modules.work.dao;

import io.renren.common.dao.BaseDao;

import io.renren.modules.work.entity.PollutionCaseFilterRuleEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 是否环境污染案件过滤规则
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2026-01-08
 */
@Mapper
public interface PollutionCaseFilterRuleDao extends BaseDao<PollutionCaseFilterRuleEntity> {
    @Select("select * from pollution_case_filter_rule where enabled=1 order by priority asc")
    List<PollutionCaseFilterRuleEntity> selectEnabled();
}