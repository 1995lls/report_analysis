package io.renren.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 环境举报信息表
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Data
@TableName("work_information_orders")
public class WorkInformationOrdersEntity {

    /**
     * 自增主键
     */
	private Long id;
    /**
     * 行政区划
     */
	private String administrativeDivision;
    /**
     * 举报编号
     */
	private String reportNumber;
    /**
     * 举报时间
     */
	private Date reportTime;
    /**
     * 举报方式
     */
	private String reportMethod;
    /**
     * 举报类型
     */
	private String reportType;
    /**
     * 举报对象
     */
	private String reportTarget;
    /**
     * 详细地址
     */
	private String detailedAddress;
    /**
     * 污染描述
     */
	private String pollutionDescription;
    /**
     * 追加描述
     */
	private String additionalDescription;
    /**
     * 办结信息
     */
	private String handlingInformation;
    /**
     * 不受理意见
     */
	private String rejectionOpinion;
    /**
     * 办理状态
     */
	private String handlingStatus;
    /**
     * 行业类型
     */
	private String industryType;
    /**
     * 污染类型
     */
	private String pollutionType;
    /**
     * 记录创建时间
     */
	private Date createdAt;
}