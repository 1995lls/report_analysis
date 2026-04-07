

package io.renren.modules.job.task;

import io.renren.modules.work.service.PollutionDetailTypeHandlerService;
import io.renren.modules.work.service.WorkOrdersService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("classifyProvincialUnitByContractorUnit")
public class classifyProvincialUnitByContractorUnit implements ITask{

	@Resource
	private WorkOrdersService workOrdersService;


	private Logger logger = LoggerFactory.getLogger(getClass());

	@Override
	public void run(String params){

		workOrdersService.classifyProvincialUnitByContractorUnit();
	}
}