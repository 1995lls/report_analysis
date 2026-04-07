package io.renren.modules.work.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;


/**
 * 12345 环保类工单明细
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Data
@Schema(name = "12345 环保类工单明细")
public class Work12345OrdersDTO implements Serializable {
    private static final long serialVersionUID = 1L;

	@SchemaProperty(name = "自增主键")
	private Long id;

	@SchemaProperty(name = "受理编号")
	private String acceptNo;

	@SchemaProperty(name = "平台")
	private String platform;

	@SchemaProperty(name = "案件类型")
	private String caseType;

	@SchemaProperty(name = "主体类型")
	private String subjectType;

	@SchemaProperty(name = "工单状态")
	private String orderStatus;

	@SchemaProperty(name = "姓名")
	private String name;

	@SchemaProperty(name = "来电号码")
	private String phone;

	@SchemaProperty(name = "联系方式")
	private String contact;

	@SchemaProperty(name = "类别")
	private String category;

	@SchemaProperty(name = "反映方式")
	private String reportMethod;

	@SchemaProperty(name = "登记归属")
	private String registerBelong;

	@SchemaProperty(name = "归口")
	private String affiliation;

	@SchemaProperty(name = "大类")
	private String majorCategory;

	@SchemaProperty(name = "行业")
	private String industry;

	@SchemaProperty(name = "话务员工号")
	private String operatorNo;

	@SchemaProperty(name = "话务员姓名")
	private String operatorName;

	@SchemaProperty(name = "前台审核工号")
	private String reviewerNo;

	@SchemaProperty(name = "前台审核姓名")
	private String reviewerName;

	@SchemaProperty(name = "办理方式")
	private String handleMode;

	@SchemaProperty(name = "事件所属州市")
	private String eventCity;

	@SchemaProperty(name = "事件所属区县")
	private String eventDistrict;

	@SchemaProperty(name = "事件所属乡镇")
	private String eventTown;

	@SchemaProperty(name = "承办单位所属州市")
	private String contractorCity;

	@SchemaProperty(name = "承办单位所属区县")
	private String contractorDistrict;

	@SchemaProperty(name = "承办单位")
	private String contractorUnit;

	@SchemaProperty(name = "反映内容")
	private String reportContent;

	@SchemaProperty(name = "办结时限")
	private String handleDeadline;

	@SchemaProperty(name = "办理天数")
	private Integer handleDays;

	@SchemaProperty(name = "办理结果")
	private String handleResult;

	@SchemaProperty(name = "答复情况")
	private String reply;

	@SchemaProperty(name = "归档单位")
	private String archiveUnit;

	@SchemaProperty(name = "转办标签")
	private String transferTag;

	@SchemaProperty(name = "记录创建时间")
	private Date createdAt;


}
