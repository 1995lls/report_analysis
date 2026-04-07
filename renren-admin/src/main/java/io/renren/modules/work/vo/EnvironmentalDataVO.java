package io.renren.modules.work.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;


/**
 * 交叉分析表
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Data
@Schema(name = "交叉分析表")
public class EnvironmentalDataVO implements Serializable {

	@SchemaProperty(name = "行业类型")
	private String industryType;
	@SchemaProperty(name = "污染类型")
	private String pollutionType;
	@SchemaProperty(name = "州市")
	private String city;
	@SchemaProperty(name = "县市区")
	private String county;
	@SchemaProperty(name = "报告日期")
	private Date reportDate;

	// 以下是交叉分析结果字段
	@SchemaProperty(name = "类别（行业或污染类型）")
	private String category;

	@SchemaProperty(name = "区域列表（按数量降序）")
	private List<String> areas;
	// 用于交叉分析结果的构造函数
	public EnvironmentalDataVO(String category, List<String> areas) {
		this.category = category;
		this.areas = areas;
	}
}
