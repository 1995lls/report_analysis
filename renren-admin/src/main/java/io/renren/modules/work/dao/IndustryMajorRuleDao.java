package io.renren.modules.work.dao;

import io.renren.common.dao.BaseDao;
import io.renren.modules.work.entity.IndustryMajorRuleEntity;
import io.renren.modules.work.entity.PollutionMajorRuleEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 行业大类识别规则
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2026-01-13
 */
@Mapper
public interface IndustryMajorRuleDao extends BaseDao<IndustryMajorRuleEntity> {
    @Select("select * from industry_major_rule where enabled=1 order by priority asc")
    List<IndustryMajorRuleEntity> selectEnabled();
}