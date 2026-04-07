package io.renren.modules.work.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;


/**
 * 集中式生活饮用水水源地名单
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-12-19
 */
@Data
@Schema(name = "集中式生活饮用水水源地名单")
public class DrinkingWaterSourceDTO implements Serializable {
    private static final long serialVersionUID = 1L;

	@SchemaProperty(name = "主键")
	private Integer id;

	@SchemaProperty(name = "序号")
	private Integer seqNo;

	@SchemaProperty(name = "城市名称（地市或自治州）")
	private String cityName;

	@SchemaProperty(name = "区县名称（仅县级有值）")
	private String countyName;

	@SchemaProperty(name = "水源地名称")
	private String sourceName;

	@SchemaProperty(name = "备注（如“国家考核”、“地下水”、“新增”等）")
	private String remark;

	@SchemaProperty(name = "层级：1=地市级，2=县级")
	private Integer level;


}
