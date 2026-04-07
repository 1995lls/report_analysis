package io.renren.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 12345 环保类工单明细
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Data
@TableName("work_12345_orders")
public class Work12345OrdersEntity {

    /**
     * 自增主键
     */
	private Long id;
    /**
     * 受理编号
     */
	private String acceptNo;
    /**
     * 平台
     */
	private String platform;
    /**
     * 案件类型
     */
	private String caseType;
    /**
     * 主体类型
     */
	private String subjectType;
    /**
     * 工单状态
     */
	private String orderStatus;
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
     * 类别
     */
	private String category;
    /**
     * 反映方式
     */
	private String reportMethod;
    /**
     * 登记归属
     */
	private String registerBelong;
    /**
     * 归口
     */
	private String affiliation;
    /**
     * 大类
     */
	private String majorCategory;
    /**
     * 行业
     */
	private String industry;
    /**
     * 话务员工号
     */
	private String operatorNo;
    /**
     * 话务员姓名
     */
	private String operatorName;
    /**
     * 前台审核工号
     */
	private String reviewerNo;
    /**
     * 前台审核姓名
     */
	private String reviewerName;
    /**
     * 办理方式
     */
	private String handleMode;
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
     * 反映内容
     */
	private String reportContent;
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
     * 答复情况
     */
	private String reply;
    /**
     * 归档单位
     */
	private String archiveUnit;
    /**
     * 转办标签
     */
	private String transferTag;
    /**
     * 记录创建时间
     */
	private Date createdAt;

    /**
     * 0是生态环境，1是其他部门
     */
    private Integer type;
}