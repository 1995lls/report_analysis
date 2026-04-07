package io.renren.modules.work.controller;

import io.renren.common.annotation.LogOperation;
import io.renren.common.constant.Constant;
import io.renren.common.page.PageData;
import io.renren.common.utils.ExcelUtils;
import io.renren.common.utils.Result;
import io.renren.common.validator.AssertUtils;
import io.renren.common.validator.ValidatorUtils;
import io.renren.common.validator.group.AddGroup;
import io.renren.common.validator.group.DefaultGroup;
import io.renren.common.validator.group.UpdateGroup;
import io.renren.modules.work.dto.WorkOrdersDTO;
import io.renren.modules.work.excel.WorkOrdersExcel;
import io.renren.modules.work.service.AnalysisService;
import io.renren.modules.work.service.WorkOrdersService;
import io.renren.modules.work.vo.EnvironmentalDataVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;


/**
 * 总表汇总
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@RestController
@RequestMapping("work/workorders")
@Tag(name="总表汇总")
public class WorkOrdersController {
    @Resource
    private WorkOrdersService workOrdersService;

    @Resource
    private AnalysisService environmentalCrossAnalysisService;

    @GetMapping("page")
    @Operation(summary = "分页")
    @Parameters({
        @Parameter(name = Constant.PAGE, description = "当前页码，从1开始", in = ParameterIn.QUERY, required = true, ref="int") ,
        @Parameter(name = Constant.LIMIT, description = "每页显示记录数", in = ParameterIn.QUERY,required = true, ref="int") ,
        @Parameter(name = Constant.ORDER_FIELD, description = "排序字段", in = ParameterIn.QUERY, ref="String") ,
        @Parameter(name = Constant.ORDER, description = "排序方式，可选值(asc、desc)", in = ParameterIn.QUERY, ref="String")
    })
    public Result<PageData<WorkOrdersDTO>> page(@Parameter(hidden = true) @RequestParam Map<String, Object> params){
        PageData<WorkOrdersDTO> page = workOrdersService.page(params);

        return new Result<PageData<WorkOrdersDTO>>().ok(page);
    }

    @GetMapping("getCompleteCrossAnalysis")
    @Operation(summary = "获取交叉分析数据")
    public Result<Map<String, List<EnvironmentalDataVO>>> getCompleteCrossAnalysis(@Parameter(hidden = true) @RequestParam Map<String, Object> params){
        Map<String, List<EnvironmentalDataVO>> list = environmentalCrossAnalysisService.getCompleteCrossAnalysis(params);

        return new Result<Map<String, List<EnvironmentalDataVO>>>().ok(list);
    }
    @GetMapping("getTop10Industries")
    @Operation(summary = "获取行业统计分析（县区）")
    public Result<Map<String, List<Map<String, Object>>>> getTop10Industries(@Parameter(hidden = true) @RequestParam Map<String, Object> params){
        Map<String, List<Map<String, Object>>> list = environmentalCrossAnalysisService.getTop10Industries(params);

        return new Result<Map<String, List<Map<String, Object>>>>().ok(list);
    }

    @GetMapping("getTop10PollutionReport")
    @Operation(summary = "获取污染统计分析（按小类）")
    public Result<Map<String, List<Map<String, Object>>>> getTop10PollutionReport(@Parameter(hidden = true) @RequestParam Map<String, Object> params){
        Map<String, List<Map<String, Object>>> list = environmentalCrossAnalysisService.getTop10PollutionReport(params);

        return new Result<Map<String, List<Map<String, Object>>>>().ok(list);
    }
    @GetMapping("getTopPollutionMajorReport")
    @Operation(summary = "获取污染统计分析（按大类）")
    public Result<Map<String, List<Map<String, Object>>>> getTopPollutionMajorReport(@Parameter(hidden = true) @RequestParam Map<String, Object> params){
        Map<String, List<Map<String, Object>>> list = environmentalCrossAnalysisService.getTopPollutionMajorReport(params);

        return new Result<Map<String, List<Map<String, Object>>>>().ok(list);
    }

    @GetMapping("getTop3Industries")
    @Operation(summary = "获取行业统计分析")
    public Result<Map<String, List<Map<String, Object>>>> getTop3Industries(@Parameter(hidden = true) @RequestParam Map<String, Object> params){
        Map<String, List<Map<String, Object>>> list = environmentalCrossAnalysisService.getTop3Industries(params);

        return new Result<Map<String, List<Map<String, Object>>>>().ok(list);
    }
    @GetMapping("getTop2PollutionTypes")
    @Operation(summary = "获取污染类型统计分析")
    public Result<Map<String, List<Map<String, Object>>>> getTop2PollutionTypes(@Parameter(hidden = true) @RequestParam Map<String, Object> params){
        Map<String, List<Map<String, Object>>> list = environmentalCrossAnalysisService.getTop2PollutionTypes(params);

        return new Result<Map<String, List<Map<String, Object>>>>().ok(list);
    }

    /**
     * 获取云南省州市投诉举报件热力图数据
     */
    @GetMapping("getYunnanHeatmapData")
    @Operation(summary = "获取地图数据")
    public Result<Map<String, Object>> getYunnanHeatmapData(@Parameter(hidden = true) @RequestParam Map<String, Object> params){
        Map<String, Object> list = environmentalCrossAnalysisService.getYunnanHeatmapData(params);

        return new Result<Map<String, Object>>().ok(list);
    }
    /**
     * 获取云南省州市 + 年份 统计投诉举报数量
     */
    @GetMapping("getComplaintsByCityReport")
    @Operation(summary = "按州市 + 年份 统计投诉举报数量")
    public Result<Map<String, Object>> getComplaintsByCityReport(@Parameter(hidden = true) @RequestParam Map<String, Object> params){
        Map<String, Object> list = environmentalCrossAnalysisService.getComplaintsByCityReport(params);

        return new Result<Map<String, Object>>().ok(list);
    }

    /**
     * 月报
     */
    @GetMapping("getMonthlyComplaint")
    @Operation(summary = "月报")
    public Result<Map<String, Object>> getMonthlyComplaint(@Parameter(hidden = true) @RequestParam Map<String, Object> params){
        Map<String, Object> list = environmentalCrossAnalysisService.getMonthlyComplaint(params);

        return new Result<Map<String, Object>>().ok(list);
    }


    @GetMapping("/{id}")
    @Operation(summary = "信息")
    public Result<WorkOrdersDTO> get(@PathVariable("id") Long id){
        WorkOrdersDTO data = workOrdersService.get(id);

        return new Result<WorkOrdersDTO>().ok(data);
    }

    @PostMapping
    @Operation(summary = "保存")
    @LogOperation("保存")
    public Result save(@RequestBody WorkOrdersDTO dto){
        //效验数据
        ValidatorUtils.validateEntity(dto, AddGroup.class, DefaultGroup.class);

        workOrdersService.save(dto);

        return new Result();
    }

    @PutMapping
    @Operation(summary = "修改")
    @LogOperation("修改")
    public Result update(@RequestBody WorkOrdersDTO dto){
        //效验数据
        ValidatorUtils.validateEntity(dto, UpdateGroup.class, DefaultGroup.class);

        workOrdersService.update(dto);

        return new Result();
    }

    @DeleteMapping
    @Operation(summary = "删除")
    @LogOperation("删除")
    public Result delete(@RequestBody Long[] ids){
        //效验数据
        AssertUtils.isArrayEmpty(ids, "id");

        workOrdersService.delete(ids);

        return new Result();
    }

    @GetMapping("export")
    @Operation(summary = "导出")
    @LogOperation("导出")
    public void export(@Parameter(hidden = true) @RequestParam Map<String, Object> params, HttpServletResponse response) throws Exception {
        List<WorkOrdersDTO> list = workOrdersService.list(params);

        ExcelUtils.exportExcelToTarget(response, null, "总表汇总", list, WorkOrdersExcel.class);
    }

    /**********************************************第2部分****************************************************/
    @GetMapping("getComplaintsByCountyReport")
    @Operation(summary = "获取污染统计分析（按小类）")
    public Result<Map<String, Object>> getComplaintsByCountyReport(@Parameter(hidden = true) @RequestParam Map<String, Object> params){
        Map<String, Object> list = environmentalCrossAnalysisService.getComplaintsByCountyReport(params);

        return new Result<Map<String, Object>>().ok(list);
    }

    @GetMapping("/provinceSummary")
    public Result<Map<String, Object>> provinceSummary(@Parameter(hidden = true) @RequestParam Map<String, Object> params) {
        Map<String, Object> result = environmentalCrossAnalysisService.getProvinceComplaintsSummary(params);
        return new Result<Map<String, Object>>().ok(result);
    }
}
