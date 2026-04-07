package io.renren.modules.work.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;


/**
 * 总表汇总
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Data
@Schema(name = "总表汇总")
public class WorkOrdersDTO implements Serializable {
    private static final long serialVersionUID = 1L;

	@SchemaProperty(name = "自增主键")
	private Long id;
	@SchemaProperty(name = "另外两张表的主键")
	private Long workId;
	@SchemaProperty(name = "编号")
	private String acceptNo;

	@SchemaProperty(name = "平台")
	private Integer platform;

	@SchemaProperty(name = "事件所属州市")
	private String eventCity;

	@SchemaProperty(name = "事件所属区县")
	private String eventDistrict;

	@SchemaProperty(name = "事件所属乡镇")
	private String eventTown;

	@SchemaProperty(name = "案件类型")
	private String caseType;

	@SchemaProperty(name = "举报时间")
	private Date reportTime;

	@SchemaProperty(name = "姓名")
	private String name;

	@SchemaProperty(name = "来电号码")
	private String phone;

	@SchemaProperty(name = "联系方式")
	private String contact;

	@SchemaProperty(name = "举报方式")
	private String reportMethod;

	@SchemaProperty(name = "举报对象")
	private String reportTarget;

	@SchemaProperty(name = "办理状态")
	private String orderStatus;

	@SchemaProperty(name = "反映内容")
	private String reportContent;

	@SchemaProperty(name = "追加描述")
	private String additionalDescription;

	@SchemaProperty(name = "不受理意见")
	private String rejectionOpinion;

	@SchemaProperty(name = "行业大类型")
	private String industryMajorType;
	@SchemaProperty(name = "行业类型")
	private String industryType;

	@SchemaProperty(name = "污染大类")
	private String pollutionMajorType;

	@SchemaProperty(name = "污染小类")
	private String pollutionType;

	@SchemaProperty(name = "办结时限")
	private String handleDeadline;

	@SchemaProperty(name = "办理天数")
	private Integer handleDays;

	@SchemaProperty(name = "办理结果")
	private String handleResult;

	@SchemaProperty(name = "承办单位所属州市")
	private String contractorCity;

	@SchemaProperty(name = "承办单位所属区县")
	private String contractorDistrict;

	@SchemaProperty(name = "承办单位")
	private String contractorUnit;

	@SchemaProperty(name = "是否重复投诉（0 否，1 是）")
	private Integer isRepeatComplaint;

	@SchemaProperty(name = "涉饮用水（0 否，1 是）")
	private Integer involveDrinkingWater;

	@SchemaProperty(name = "涉高原湖泊（0 否，1 是）")
	private Integer involvePlateauLake;

	@SchemaProperty(name = "涉磷石膏（0 否，1 是）")
	private Integer involvePhosphogypsum;

	@SchemaProperty(name = "涉重金属（0 否，1 是）")
	private Integer involveHeavyMetal;

	@SchemaProperty(name = "涉作风问题（0 否，1 是）")
	private Integer involveWorkstyleIssue;

	@SchemaProperty(name = "创建者")
	private Long creator;

	@SchemaProperty(name = "创建时间")
	private Date createDate;

	@SchemaProperty(name = "更新者")
	private Long updater;

	@SchemaProperty(name = "更新时间")
	private Date updateDate;


}
