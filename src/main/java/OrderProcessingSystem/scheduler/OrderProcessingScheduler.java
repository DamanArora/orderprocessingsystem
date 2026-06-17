package OrderProcessingSystem.scheduler;

import OrderProcessingSystem.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderProcessingScheduler {

	private final OrderService orderService;

	@Scheduled(fixedRateString = "${order.scheduler.pending-to-processing-interval-ms:300000}")
	public void promotePendingOrdersToProcessing() {
		int updatedCount = orderService.movePendingOrdersToProcessing();
		if (updatedCount > 0) {
			log.info("Background job moved {} PENDING order(s) to PROCESSING", updatedCount);
		}
	}
}
