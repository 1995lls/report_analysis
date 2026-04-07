package io.renren.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 是否环境污染案件过滤规则
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2026-01-08
 */
@Data
@TableName("pollution_case_filter_rule")
public class PollutionCaseFilterRuleEntity {

    /**
     * 
     */
	private Long id;
    /**
     * 
     */
	private String keyword;
    /**
     * 1=必须包含 2=排除
     */
	private Integer ruleType;
    /**
     * 优先级
     */
	private Integer priority;
    /**
     * 
     */
	private Integer enabled;
}