package io.renren.modules.work.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;

import java.util.Date;

/**
 * 12345 环保类工单明细
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Data
public class Work12345OrdersExcel {
    @ExcelProperty(value = "自增主键")
    private Long id;
    @ExcelProperty(value = "受理编号")
    private String acceptNo;
    @ExcelProperty(value = "平台")
    private String platform;
    @ExcelProperty(value = "案件类型")
    private String caseType;
    @ExcelProperty(value = "主体类型")
    private String subjectType;
    @ExcelProperty(value = "工单状态")
    private String orderStatus;
    @ExcelProperty(value = "姓名")
    private String name;
    @ExcelProperty(value = "来电号码")
    private String phone;
    @ExcelProperty(value = "联系方式")
    private String contact;
    @ExcelProperty(value = "类别")
    private String category;
    @ExcelProperty(value = "反映方式")
    private String reportMethod;
    @ExcelProperty(value = "登记归属")
    private String registerBelong;
    @ExcelProperty(value = "归口")
    private String affiliation;
    @ExcelProperty(value = "大类")
    private String majorCategory;
    @ExcelProperty(value = "行业")
    private String industry;
    @ExcelProperty(value = "话务员工号")
    private String operatorNo;
    @ExcelProperty(value = "话务员姓名")
    private String operatorName;
    @ExcelProperty(value = "前台审核工号")
    private String reviewerNo;
    @ExcelProperty(value = "前台审核姓名")
    private String reviewerName;
    @ExcelProperty(value = "办理方式")
    private String handleMode;
    @ExcelProperty(value = "事件所属州市")
    private String eventCity;
    @ExcelProperty(value = "事件所属区县")
    private String eventDistrict;
    @ExcelProperty(value = "事件所属乡镇")
    private String eventTown;
    @ExcelProperty(value = "承办单位所属州市")
    private String contractorCity;
    @ExcelProperty(value = "承办单位所属区县")
    private String contractorDistrict;
    @ExcelProperty(value = "承办单位")
    private String contractorUnit;
    @ExcelProperty(value = "反映内容")
    private String reportContent;
    @ExcelProperty(value = "办结时限")
    private String handleDeadline;
    @ExcelProperty(value = "办理天数")
    private Integer handleDays;
    @ExcelProperty(value = "办理结果")
    private String handleResult;
    @ExcelProperty(value = "答复情况")
    private String reply;
    @ExcelProperty(value = "归档单位")
    private String archiveUnit;
    @ExcelProperty(value = "转办标签")
    private String transferTag;
    @ExcelProperty(value = "记录创建时间")
    private Date createdAt;

}