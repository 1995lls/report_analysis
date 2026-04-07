package io.renren.modules.work.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;


/**
 * 行业大类识别规则
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2026-01-13
 */
@Data
@Schema(name = "行业大类识别规则")
public class IndustryMajorRuleDTO implements Serializable {
    private static final long serialVersionUID = 1L;

	@SchemaProperty(name = "主键")
	private Integer id;

	@SchemaProperty(name = "行业大类名称（如：制造业）")
	private String majorCategory;

	@SchemaProperty(name = "命中关键词（逗号分隔）")
	private String includeWords;

	@SchemaProperty(name = "排除关键词（逗号分隔）")
	private String excludeWords;

	@SchemaProperty(name = "优先级（越小越优先）")
	private Integer priority;

	@SchemaProperty(name = "命中分值")
	private Integer score;

	@SchemaProperty(name = "是否启用")
	private Integer enabled;


}
