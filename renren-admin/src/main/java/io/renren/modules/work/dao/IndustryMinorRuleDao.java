package io.renren.modules.work.dao;

import io.renren.common.dao.BaseDao;
import io.renren.modules.work.entity.IndustryMajorRuleEntity;
import io.renren.modules.work.entity.IndustryMinorRuleEntity;
import io.renren.modules.work.entity.PollutionMajorRuleEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 行业小类识别规则
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2026-01-13
 */
@Mapper
public interface IndustryMinorRuleDao extends BaseDao<IndustryMinorRuleEntity> {
    @Select("SELECT *\n" +
            "FROM industry_minor_rule\n" +
            "WHERE enabled = 1\n" +
            "ORDER BY priority DESC, score DESC")
    List<IndustryMinorRuleEntity> selectEnabled();
}