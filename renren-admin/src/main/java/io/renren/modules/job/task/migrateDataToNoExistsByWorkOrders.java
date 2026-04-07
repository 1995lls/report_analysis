/**
 * Copyright (c) 2018 人人开源 All rights reserved.
 *
 * https://www.renren.io
 *
 * 版权所有，侵权必究！
 */

package io.renren.modules.job.task;

import io.renren.modules.work.service.WorkInformationOrdersService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 测试定时任务(演示Demo，可删除)
 *
 * testTask为spring bean的名称
 *
 * @author Mark sunlightcs@gmail.com
 */
@Component("migrateDataToNoExistsByWorkOrders")
public class migrateDataToNoExistsByWorkOrders implements ITask{

	@Resource
	private WorkInformationOrdersService workInformationOrdersService;


	private Logger logger = LoggerFactory.getLogger(getClass());

	@Override
	public void run(String params){

		workInformationOrdersService.migrateDataToNoExistsByWorkOrders();
	}
}