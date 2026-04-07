

package io.renren.modules.job.task;

import io.renren.modules.work.service.*;
import io.renren.modules.work.service.impl.WorkOrdersServiceImpl;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("migrate12345DataToWorkOrders")
public class Migrate12345DataToWorkOrders implements ITask{

	@Resource
	private Work12345OrdersService work12345OrdersService;


	private Logger logger = LoggerFactory.getLogger(getClass());

	@Override
	public void run(String params){

		work12345OrdersService.migrateDataToWorkOrders();
	}
}