package io.renren.modules.work.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.renren.common.service.impl.CrudServiceImpl;
import io.renren.modules.work.dao.Work12345OrdersDao;
import io.renren.modules.work.dao.WorkOrdersDao;
import io.renren.modules.work.dto.Work12345OrdersDTO;
import io.renren.modules.work.entity.Work12345OrdersEntity;
import io.renren.modules.work.entity.WorkOrdersEntity;
import io.renren.modules.work.service.Work12345OrdersService;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 12345 环保类工单明细
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Service
public class Work12345OrdersServiceImpl extends CrudServiceImpl<Work12345OrdersDao, Work12345OrdersEntity, Work12345OrdersDTO> implements Work12345OrdersService {

    @Resource
    private WorkOrdersServiceImpl workOrdersService;

    @Resource
    private WorkOrdersDao workOrdersDao;
    @Override
    public QueryWrapper<Work12345OrdersEntity> getWrapper(Map<String, Object> params){
        String id = (String)params.get("id");

        QueryWrapper<Work12345OrdersEntity> wrapper = new QueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(id), "id", id);

        return wrapper;
    }

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * 将Work12345Orders数据迁移到WorkOrders表（支持百万级数据）
     */
    @Override
    @Transactional
    public void migrateDataToWorkOrders() {
        workOrdersDao.deleteByPlatform(1);
        int pageSize = 2000;   // 建议 1000-5000 之间
        long lastId = 0;
        int processedCount = 0;

        while (true) {

            // 1）批量查询
            List<Work12345OrdersEntity> ordersList =
                    baseDao.selectList(
                            new QueryWrapper<Work12345OrdersEntity>()
                                    .gt("id", lastId)
                                    .orderByAsc("id")
                                    .last("LIMIT " + pageSize)
                    );

            if (ordersList.isEmpty()) {
                break;
            }

            // 2）批量转换
            List<WorkOrdersEntity> batchList = ordersList.stream()
                    .map(this::convertToWorkOrdersEntity)
                    .toList();

            // 3）批量插入，提高 10~30 倍性能
            workOrdersService.insertBatch(batchList, batchList.size());

            // 4）更新游标（取当前批次最大 id 更安全）
            lastId = ordersList.get(ordersList.size() - 1).getId();

            processedCount += ordersList.size();
            System.out.println("已处理 " + processedCount + " 条记录");
        }

        System.out.println("迁移完成，总计处理 " + processedCount + " 条记录");
    }

    /**
     * 转换 entity
     */
    private WorkOrdersEntity convertToWorkOrdersEntity(Work12345OrdersEntity order12345) {
        WorkOrdersEntity workOrder = new WorkOrdersEntity();

        workOrder.setWorkId(order12345.getId());
        workOrder.setAcceptNo(order12345.getAcceptNo());
        workOrder.setPlatform(1);
        workOrder.setCaseType(order12345.getCaseType());
        workOrder.setEventCity(order12345.getEventCity());
        workOrder.setEventDistrict(order12345.getEventDistrict());
        workOrder.setEventTown(order12345.getEventTown());
        workOrder.setName(order12345.getName());
        workOrder.setPhone(order12345.getPhone());
        workOrder.setContact(order12345.getContact());
        workOrder.setReportMethod(order12345.getReportMethod());
        workOrder.setOrderStatus(order12345.getOrderStatus());
        workOrder.setReportContent(order12345.getReportContent());
        workOrder.setHandleDeadline(order12345.getHandleDeadline());
        workOrder.setHandleDays(order12345.getHandleDays());
        workOrder.setHandleResult(order12345.getHandleResult());
        workOrder.setContractorCity(order12345.getContractorCity());
        workOrder.setContractorDistrict(order12345.getContractorDistrict());
        workOrder.setContractorUnit(order12345.getContractorUnit());
        workOrder.setReportTime(order12345.getCreatedAt());
        workOrder.setType(order12345.getType());

        workOrder.setIndustryType(order12345.getIndustry());

        // 默认值
        workOrder.setCreator(1L);
        workOrder.setCreateDate(new Date());
        workOrder.setUpdater(1L);
        workOrder.setUpdateDate(new Date());

        return workOrder;
    }



    @Override
    @Transactional
    public void migrateDataToNoExistsWorkOrders() {

        int pageSize = 2000;
        long lastId = 0;

        int insertCount = 0;
        int skipCount = 0;

        while (true) {

            // 1）游标分页查询
            List<Work12345OrdersEntity> ordersList =
                    baseDao.selectList(
                            new QueryWrapper<Work12345OrdersEntity>()
                                    .gt("id", lastId)
                                    .orderByAsc("id")
                                    .last("LIMIT " + pageSize)
                    );

            if (ordersList.isEmpty()) {
                break;
            }

            // 2）提取本批次 acceptNo
            List<String> acceptNos = ordersList.stream()
                    .map(Work12345OrdersEntity::getAcceptNo)
                    .filter(StrUtil::isNotBlank)
                    .toList();

            // 3）查询数据库中已存在的 acceptNo
            List<String> existingAcceptNos =
                    acceptNos.isEmpty()
                            ? List.of()
                            : workOrdersDao.selectExistingAcceptNos("1",acceptNos);

            // 转成 Set，加速判断
            var existingSet = new java.util.HashSet<>(existingAcceptNos);

            // 4）过滤 + 转换
            List<WorkOrdersEntity> batchList = new ArrayList<>();

            for (Work12345OrdersEntity order12345 : ordersList) {

                lastId = order12345.getId();

                String acceptNo = order12345.getAcceptNo();
                if (StrUtil.isBlank(acceptNo) || existingSet.contains(acceptNo)) {
                    skipCount++;
                    continue;
                }

                batchList.add(convertToWorkOrdersEntity(order12345));
            }

            // 5）批量插入
            if (!batchList.isEmpty()) {
                workOrdersService.insertBatch(batchList, batchList.size());
                insertCount += batchList.size();
            }

            System.out.println(
                    "本批次新增：" + batchList.size()
                            + "，累计新增：" + insertCount
                            + "，累计跳过：" + skipCount
            );
        }

        System.out.println(
                "迁移完成：新增 " + insertCount + " 条，跳过 " + skipCount + " 条"
        );
    }

}