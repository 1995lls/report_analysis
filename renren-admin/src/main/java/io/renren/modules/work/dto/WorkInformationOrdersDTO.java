package io.renren.modules.work.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;


/**
 * 环境举报信息表
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Data
@Schema(name = "环境举报信息表")
public class WorkInformationOrdersDTO implements Serializable {
    private static final long serialVersionUID = 1L;

	@SchemaProperty(name = "自增主键")
	private Long id;

	@SchemaProperty(name = "行政区划")
	private String administrativeDivision;

	@SchemaProperty(name = "举报编号")
	private String reportNumber;

	@SchemaProperty(name = "举报时间")
	private Date reportTime;

	@SchemaProperty(name = "举报方式")
	private String reportMethod;

	@SchemaProperty(name = "举报类型")
	private String reportType;

	@SchemaProperty(name = "举报对象")
	private String reportTarget;

	@SchemaProperty(name = "详细地址")
	private String detailedAddress;

	@SchemaProperty(name = "污染描述")
	private String pollutionDescription;

	@SchemaProperty(name = "追加描述")
	private String additionalDescription;

	@SchemaProperty(name = "办结信息")
	private String handlingInformation;

	@SchemaProperty(name = "不受理意见")
	private String rejectionOpinion;

	@SchemaProperty(name = "办理状态")
	private String handlingStatus;

	@SchemaProperty(name = "行业类型")
	private String industryType;

	@SchemaProperty(name = "污染类型")
	private String pollutionType;

	@SchemaProperty(name = "记录创建时间")
	private Date createdAt;


}
