package OrderProcessingSystem.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import OrderProcessingSystem.dto.CreateOrderRequest;
import OrderProcessingSystem.dto.OrderItemRequest;
import OrderProcessingSystem.dto.OrderResponse;
import OrderProcessingSystem.exception.InvalidOrderOperationException;
import OrderProcessingSystem.exception.OrderNotFoundException;
import OrderProcessingSystem.model.OrderStatus;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class OrderServiceTest {

	@Autowired
	private OrderService orderService;

	private CreateOrderRequest sampleRequest;

	@BeforeEach
	void setUp() {
		sampleRequest = CreateOrderRequest.builder()
				.customerId("customer-123")
				.items(List.of(
						OrderItemRequest.builder()
								.productId("prod-1")
								.productName("Widget")
								.quantity(2)
								.unitPrice(new BigDecimal("19.99"))
								.build(),
						OrderItemRequest.builder()
								.productId("prod-2")
								.productName("Gadget")
								.quantity(1)
								.unitPrice(new BigDecimal("49.50"))
								.build()))
				.build();
	}

	@Test
	void createOrder_shouldPersistPendingOrderWithItems() {
		OrderResponse response = orderService.createOrder(sampleRequest);

		assertThat(response.getId()).isNotNull();
		assertThat(response.getCustomerId()).isEqualTo("customer-123");
		assertThat(response.getStatus()).isEqualTo(OrderStatus.PENDING);
		assertThat(response.getItems()).hasSize(2);
		assertThat(response.getTotalAmount()).isEqualByComparingTo(new BigDecimal("89.48"));
	}

	@Test
	void getOrderById_shouldReturnOrderDetails() {
		OrderResponse created = orderService.createOrder(sampleRequest);

		OrderResponse fetched = orderService.getOrderById(created.getId());

		assertThat(fetched.getId()).isEqualTo(created.getId());
		assertThat(fetched.getItems()).hasSize(2);
	}

	@Test
	void getOrderById_shouldThrowWhenOrderDoesNotExist() {
		assertThatThrownBy(() -> orderService.getOrderById(999L))
				.isInstanceOf(OrderNotFoundException.class);
	}

	@Test
	void listOrders_shouldReturnAllOrdersWhenNoFilterProvided() {
		orderService.createOrder(sampleRequest);
		orderService.createOrder(sampleRequest);

		List<OrderResponse> orders = orderService.listOrders(null);

		assertThat(orders).hasSizeGreaterThanOrEqualTo(2);
	}

	@Test
	void listOrders_shouldFilterByStatus() {
		OrderResponse created = orderService.createOrder(sampleRequest);
		orderService.updateOrderStatus(created.getId(), OrderStatus.PROCESSING);

		List<OrderResponse> pendingOrders = orderService.listOrders(OrderStatus.PENDING);
		List<OrderResponse> processingOrders = orderService.listOrders(OrderStatus.PROCESSING);

		assertThat(pendingOrders).noneMatch(order -> order.getId().equals(created.getId()));
		assertThat(processingOrders).anyMatch(order -> order.getId().equals(created.getId()));
	}

	@Test
	void updateOrderStatus_shouldAllowValidTransitions() {
		OrderResponse created = orderService.createOrder(sampleRequest);

		OrderResponse processing = orderService.updateOrderStatus(created.getId(), OrderStatus.PROCESSING);
		OrderResponse shipped = orderService.updateOrderStatus(created.getId(), OrderStatus.SHIPPED);
		OrderResponse delivered = orderService.updateOrderStatus(created.getId(), OrderStatus.DELIVERED);

		assertThat(processing.getStatus()).isEqualTo(OrderStatus.PROCESSING);
		assertThat(shipped.getStatus()).isEqualTo(OrderStatus.SHIPPED);
		assertThat(delivered.getStatus()).isEqualTo(OrderStatus.DELIVERED);
	}

	@Test
	void updateOrderStatus_shouldRejectInvalidTransition() {
		OrderResponse created = orderService.createOrder(sampleRequest);
		orderService.updateOrderStatus(created.getId(), OrderStatus.PROCESSING);

		assertThatThrownBy(() -> orderService.updateOrderStatus(created.getId(), OrderStatus.DELIVERED))
				.isInstanceOf(InvalidOrderOperationException.class);
	}

	@Test
	void cancelOrder_shouldCancelPendingOrder() {
		OrderResponse created = orderService.createOrder(sampleRequest);

		OrderResponse cancelled = orderService.cancelOrder(created.getId());

		assertThat(cancelled.getStatus()).isEqualTo(OrderStatus.CANCELLED);
	}

	@Test
	void cancelOrder_shouldRejectNonPendingOrder() {
		OrderResponse created = orderService.createOrder(sampleRequest);
		orderService.updateOrderStatus(created.getId(), OrderStatus.PROCESSING);

		assertThatThrownBy(() -> orderService.cancelOrder(created.getId()))
				.isInstanceOf(InvalidOrderOperationException.class);
	}

	@Test
	void movePendingOrdersToProcessing_shouldUpdateAllPendingOrders() {
		OrderResponse first = orderService.createOrder(sampleRequest);
		OrderResponse second = orderService.createOrder(sampleRequest);

		int updatedCount = orderService.movePendingOrdersToProcessing();

		assertThat(updatedCount).isGreaterThanOrEqualTo(2);
		assertThat(orderService.getOrderById(first.getId()).getStatus()).isEqualTo(OrderStatus.PROCESSING);
		assertThat(orderService.getOrderById(second.getId()).getStatus()).isEqualTo(OrderStatus.PROCESSING);
	}
}
