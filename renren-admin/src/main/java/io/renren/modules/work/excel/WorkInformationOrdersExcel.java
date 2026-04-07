package io.renren.modules.work.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;

import java.util.Date;

/**
 * 环境举报信息表
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Data
public class WorkInformationOrdersExcel {
    @ExcelProperty(value = "自增主键")
    private Long id;
    @ExcelProperty(value = "行政区划")
    private String administrativeDivision;
    @ExcelProperty(value = "举报编号")
    private String reportNumber;
    @ExcelProperty(value = "举报时间")
    private Date reportTime;
    @ExcelProperty(value = "举报方式")
    private String reportMethod;
    @ExcelProperty(value = "举报类型")
    private String reportType;
    @ExcelProperty(value = "举报对象")
    private String reportTarget;
    @ExcelProperty(value = "详细地址")
    private String detailedAddress;
    @ExcelProperty(value = "污染描述")
    private String pollutionDescription;
    @ExcelProperty(value = "追加描述")
    private String additionalDescription;
    @ExcelProperty(value = "办结信息")
    private String handlingInformation;
    @ExcelProperty(value = "不受理意见")
    private String rejectionOpinion;
    @ExcelProperty(value = "办理状态")
    private String handlingStatus;
    @ExcelProperty(value = "行业类型")
    private String industryType;
    @ExcelProperty(value = "污染类型")
    private String pollutionType;
    @ExcelProperty(value = "记录创建时间")
    private Date createdAt;

}