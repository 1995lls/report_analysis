package io.renren.modules.work.dao;

import io.renren.common.dao.BaseDao;
import io.renren.modules.work.entity.PollutionMinorRuleEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 污染小类识别规则
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2026-01-08
 */
@Mapper
public interface PollutionMinorRuleDao extends BaseDao<PollutionMinorRuleEntity> {
    @Select("select * from pollution_minor_rule where enabled=1")
    List<PollutionMinorRuleEntity> selectEnabled();
}