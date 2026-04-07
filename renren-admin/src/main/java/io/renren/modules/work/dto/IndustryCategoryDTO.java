package io.renren.modules.work.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;


/**
 * 行业分类对照表（大类-小类）
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-12-19
 */
@Data
@Schema(name = "行业分类对照表（大类-小类）")
public class IndustryCategoryDTO implements Serializable {
    private static final long serialVersionUID = 1L;

	@SchemaProperty(name = "主键")
	private Integer id;

	@SchemaProperty(name = "大类（如：制造业）")
	private String majorCategory;

	@SchemaProperty(name = "小类（如：农副食品加工业）")
	private String minorCategory;


}
