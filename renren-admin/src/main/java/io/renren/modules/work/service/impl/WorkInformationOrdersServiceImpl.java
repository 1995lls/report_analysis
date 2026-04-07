package io.renren.modules.work.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.renren.common.service.impl.CrudServiceImpl;
import io.renren.modules.work.dao.WorkInformationOrdersDao;
import io.renren.modules.work.dao.WorkOrdersDao;
import io.renren.modules.work.dto.WorkInformationOrdersDTO;
import io.renren.modules.work.entity.WorkInformationOrdersEntity;
import io.renren.modules.work.entity.WorkOrdersEntity;
import io.renren.modules.work.service.WorkInformationOrdersService;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 环境举报信息表
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-11-18
 */
@Service
public class WorkInformationOrdersServiceImpl extends CrudServiceImpl<WorkInformationOrdersDao, WorkInformationOrdersEntity, WorkInformationOrdersDTO> implements WorkInformationOrdersService {


    @Resource
    private WorkOrdersServiceImpl workOrdersService;
    @Resource
    private WorkOrdersDao workOrdersDao;

    @Override
    public QueryWrapper<WorkInformationOrdersEntity> getWrapper(Map<String, Object> params){
        String id = (String)params.get("id");

        QueryWrapper<WorkInformationOrdersEntity> wrapper = new QueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(id), "id", id);

        return wrapper;
    }
    /**
     * 将WorkInformationOrdersEntity数据迁移到WorkOrdersEntity
     */
    @Override
    @Transactional
    public void migrateDataToWorkOrders() {
        workOrdersDao.deleteByPlatform(0);
        int pageSize = 1000;
        long lastId = 0;   // 使用游标分页，比 offset 更稳定
        int processedCount = 0;

        while (true) {
            // 查询一批原始数据（游标分页）
            List<WorkInformationOrdersEntity> informationOrdersList =
                    baseDao.selectList(
                            new QueryWrapper<WorkInformationOrdersEntity>()
                                    .gt("id", lastId)
                                    .orderByAsc("id")
                                    .last("LIMIT " + pageSize)
                    );

            if (informationOrdersList.isEmpty()) {
                break;
            }

            // 批量转换
            for (WorkInformationOrdersEntity infoOrder : informationOrdersList) {
                WorkOrdersEntity workOrder = convertToWorkOrdersEntity(infoOrder);
                workOrdersService.insert(workOrder);
                lastId = infoOrder.getId();  // 更新游标
            }

            processedCount += informationOrdersList.size();
            System.out.println("已处理 " + processedCount + " 条记录");
        }

        System.out.println("数据迁移完成，共处理 " + processedCount + " 条记录");
    }


    /**
     * 转换 entity
     */
    private WorkOrdersEntity convertToWorkOrdersEntity(WorkInformationOrdersEntity infoOrder) {
        WorkOrdersEntity workOrder = new WorkOrdersEntity();

        workOrder.setWorkId(infoOrder.getId());
        workOrder.setAcceptNo(infoOrder.getReportNumber());
        workOrder.setDetailedAddress(infoOrder.getAdministrativeDivision());
        workOrder.setReportTime(infoOrder.getReportTime());
        workOrder.setReportMethod(infoOrder.getReportMethod());
        workOrder.setReportTarget(infoOrder.getReportTarget());
        workOrder.setOrderStatus(infoOrder.getHandlingStatus());
        workOrder.setReportContent(infoOrder.getPollutionDescription());
        workOrder.setAdditionalDescription(infoOrder.getAdditionalDescription());
        workOrder.setRejectionOpinion(infoOrder.getRejectionOpinion());
        workOrder.setIndustryType(infoOrder.getIndustryType());
        workOrder.setPollutionType(infoOrder.getPollutionType());
        workOrder.setCreateDate(infoOrder.getCreatedAt());

        // 默认值
        workOrder.setPlatform(0);
        workOrder.setHandleResult(infoOrder.getHandlingInformation());

        workOrder.setCreator(1L);
        workOrder.setCreateDate(new Date());
        workOrder.setUpdater(1L);
        workOrder.setUpdateDate(new Date());

        return workOrder;
    }
    @Override
    @Transactional
    public void migrateDataToNoExistsByWorkOrders() {

        int pageSize = 1000;
        long lastId = 0;

        int insertCount = 0;
        int skippedCount = 0;

        while (true) {

            List<WorkInformationOrdersEntity> informationOrdersList =
                    baseDao.selectList(
                            new QueryWrapper<WorkInformationOrdersEntity>()
                                    .gt("id", lastId)
                                    .orderByAsc("id")
                                    .last("LIMIT " + pageSize)
                    );

            if (informationOrdersList.isEmpty()) {
                break;
            }

            // 1️⃣ 提取本批次 acceptNo
            List<String> acceptNos = informationOrdersList.stream()
                    .map(WorkInformationOrdersEntity::getReportNumber)
                    .filter(StrUtil::isNotBlank)
                    .toList();

            // 2️⃣ 批量查询已存在的 acceptNo
            List<String> existingAcceptNos =
                    acceptNos.isEmpty()
                            ? List.of()
                            : workOrdersDao.selectExistingAcceptNos("0",acceptNos);

            // 3️⃣ 转 Set，加速判断
            var existingSet = new java.util.HashSet<>(existingAcceptNos);

            // 4️⃣ 本批次新增数据
            List<WorkOrdersEntity> batchInsertList = new ArrayList<>();

            for (WorkInformationOrdersEntity infoOrder : informationOrdersList) {

                lastId = infoOrder.getId();
                String acceptNo = infoOrder.getReportNumber();

                if (StrUtil.isBlank(acceptNo) || existingSet.contains(acceptNo)) {
                    skippedCount++;
                    continue;
                }

                batchInsertList.add(convertToWorkOrdersEntity(infoOrder));
            }

            // 5️⃣ 批量插入
            if (!batchInsertList.isEmpty()) {
                workOrdersService.insertBatch(batchInsertList, batchInsertList.size());
                insertCount += batchInsertList.size();
            }

            System.out.println(
                    "本批次新增：" + batchInsertList.size()
                            + "，累计新增：" + insertCount
                            + "，累计跳过：" + skippedCount
            );
        }

        System.out.println(
                "数据迁移完成：新增 " + insertCount + " 条，跳过 " + skippedCount + " 条"
        );
    }



}