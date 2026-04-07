

package io.renren.modules.job.task;

import io.renren.modules.work.service.Work12345OrdersService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("migrate12345DataToNoExistsWorkOrders")
public class Migrate12345DataToNoExistsWorkOrders implements ITask{

	@Resource
	private Work12345OrdersService work12345OrdersService;


	private Logger logger = LoggerFactory.getLogger(getClass());

	@Override
	public void run(String params){

		work12345OrdersService.migrateDataToNoExistsWorkOrders();
	}
}