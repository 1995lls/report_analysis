package io.renren.modules.work.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import io.renren.modules.work.excel.converter.PlatformTypeDictConverter;
import io.renren.modules.work.excel.converter.DataStatusDictConverter;

import java.util.Date;

/**
 * 总表汇总
 */
@Data
public class WorkOrdersExcel {

    @ExcelProperty("编号")
    private String acceptNo;

    @ExcelProperty(value = "平台", converter = PlatformTypeDictConverter.class)
    private Integer platform;

    @ExcelProperty("详细地址")
    private String detailedAddress;

    @ExcelProperty("事件所属州市")
    private String eventCity;

    @ExcelProperty("事件所属区县")
    private String eventDistrict;

    @ExcelProperty("事件所属乡镇")
    private String eventTown;

    @ExcelProperty("案件类型")
    private String caseType;

    @ExcelProperty("举报时间")
    private Date reportTime;

    @ExcelProperty("姓名")
    private String name;

    @ExcelProperty("来电号码")
    private String phone;

    @ExcelProperty("联系方式")
    private String contact;

    @ExcelProperty("举报方式")
    private String reportMethod;

    @ExcelProperty("举报对象")
    private String reportTarget;

    @ExcelProperty("办理状态")
    private String orderStatus;

    @ExcelProperty("反映内容")
    private String reportContent;

    @ExcelProperty("追加描述")
    private String additionalDescription;

    @ExcelProperty("不受理意见")
    private String rejectionOpinion;

    @ExcelProperty("行业类型")
    private String industryType;

    @ExcelProperty("污染大类")
    private String pollutionMajorType;

    @ExcelProperty("污染小类")
    private String pollutionType;

    @ExcelProperty("办结时限")
    private String handleDeadline;

    @ExcelProperty("办理天数")
    private Integer handleDays;

    @ExcelProperty("办理结果")
    private String handleResult;

    @ExcelProperty("承办单位所属州市")
    private String contractorCity;

    @ExcelProperty("承办单位所属区县")
    private String contractorDistrict;

    @ExcelProperty("承办单位")
    private String contractorUnit;

    @ExcelProperty(value = "是否重复投诉", converter = DataStatusDictConverter.class)
    private Integer isRepeatComplaint;

    @ExcelProperty(value = "涉饮用水", converter = DataStatusDictConverter.class)
    private Integer involveDrinkingWater;

    @ExcelProperty(value = "涉高原湖泊", converter = DataStatusDictConverter.class)
    private Integer involvePlateauLake;

    @ExcelProperty(value = "涉磷石膏", converter = DataStatusDictConverter.class)
    private Integer involvePhosphogypsum;

    @ExcelProperty(value = "涉重金属", converter = DataStatusDictConverter.class)
    private Integer involveHeavyMetal;

    @ExcelProperty(value = "涉作风问题", converter = DataStatusDictConverter.class)
    private Integer involveWorkstyleIssue;
}
