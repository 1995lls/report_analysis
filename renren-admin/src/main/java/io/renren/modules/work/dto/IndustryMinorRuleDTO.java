package io.renren.modules.work.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;


/**
 * 行业小类识别规则
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2026-01-13
 */
@Data
@Schema(name = "行业小类识别规则")
public class IndustryMinorRuleDTO implements Serializable {
    private static final long serialVersionUID = 1L;

	@SchemaProperty(name = "主键")
	private Integer id;

	@SchemaProperty(name = "所属大类名称（冗余存储，便于关联和查询）")
	private String majorCategory;

	@SchemaProperty(name = "行业小类名称（如：农副食品加工业）")
	private String minorCategory;

	@SchemaProperty(name = "关键词（逗号分隔）")
	private String keywords;

	@SchemaProperty(name = "命中分值")
	private Integer score;

	@SchemaProperty(name = "是否启用")
	private Integer enabled;

	/** 优先级（越大越优先） */
	private Integer priority;


}
