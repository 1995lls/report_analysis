package io.renren.modules.work.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 总表汇总
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Data
@TableName("work_orders")
public class WorkOrdersEntity {

    /**
     * 自增主键
     */
	private Long id;
    /**
     * 另外两张表的主键
     */
	private Long workId;

    /**
     * 编号
     */
	private String acceptNo;
    /**
     * 详细地址
     */
    private String detailedAddress;
    /**
     * 平台
     */
	private Integer platform;
    /**
     * 事件所属州市
     */
	private String eventCity;
    /**
     * 事件所属区县
     */
	private String eventDistrict;
    /**
     * 事件所属乡镇
     */
	private String eventTown;
    /**
     * 案件类型
     */
	private String caseType;
    /**
     * 举报时间
     */
	private Date reportTime;
    /**
     * 姓名
     */
	private String name;
    /**
     * 来电号码
     */
	private String phone;
    /**
     * 联系方式
     */
	private String contact;
    /**
     * 举报方式
     */
	private String reportMethod;
    /**
     * 举报对象
     */
	private String reportTarget;
    /**
     * 办理状态
     */
	private String orderStatus;
    /**
     * 反映内容
     */
	private String reportContent;
    /**
     * 追加描述
     */
	private String additionalDescription;
    /**
     * 不受理意见
     */
	private String rejectionOpinion;
    /**
     * 行业大类型
     */
    private String industryMajorType;
    /**
     * 行业类型
     */
	private String industryType;
    /**
     * 污染大类
     */
	private String pollutionMajorType;
    /**
     * 污染小类
     */
	private String pollutionType;
    /**
     * 办结时限
     */
	private String handleDeadline;
    /**
     * 办理天数
     */
	private Integer handleDays;
    /**
     * 办理结果
     */
	private String handleResult;
    /**
     * 承办单位所属州市
     */
	private String contractorCity;
    /**
     * 承办单位所属区县
     */
	private String contractorDistrict;
    /**
     * 承办单位
     */
	private String contractorUnit;
    /**
     * 是否重复投诉（0 否，1 是）
     */
	private Integer isRepeatComplaint;
    /**
     * 涉饮用水（0 否，1 是）
     */
	private Integer involveDrinkingWater;
    /**
     * 涉高原湖泊（0 否，1 是）
     */
	private Integer involvePlateauLake;
    /**
     * 涉磷石膏（0 否，1 是）
     */
	private Integer involvePhosphogypsum;
    /**
     * 涉重金属（0 否，1 是）
     */
	private Integer involveHeavyMetal;
    /**
     * 涉作风问题（0 否，1 是）
     */
	private Integer involveWorkstyleIssue;
    /**
     * 创建者
     */
	private Long creator;
    /**
     * 创建时间
     */
	private Date createDate;
    /**
     * 更新者
     */
	private Long updater;
    /**
     * 更新时间
     */
	private Date updateDate;

    /**
     * 固体废物类型
     */
    private String solidWasteType;

    /**
     * 0是生态环境，1是其他部门
     */
    private Integer type;

}