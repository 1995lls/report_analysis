package io.renren.modules.work.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;


/**
 * 污染分类对照表
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-12-19
 */
@Data
@Schema(name = "污染分类对照表")
public class PollutionCategoryDTO implements Serializable {
    private static final long serialVersionUID = 1L;

	@SchemaProperty(name = "主键")
	private Integer id;

	@SchemaProperty(name = "污染大类")
	private String majorCategory;

	@SchemaProperty(name = "污染子类")
	private String minorCategory;


}
