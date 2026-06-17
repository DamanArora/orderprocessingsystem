package OrderProcessingSystem.service;

import OrderProcessingSystem.dto.CreateOrderRequest;
import OrderProcessingSystem.dto.OrderItemRequest;
import OrderProcessingSystem.dto.OrderResponse;
import OrderProcessingSystem.exception.InvalidOrderOperationException;
import OrderProcessingSystem.exception.OrderNotFoundException;
import OrderProcessingSystem.mapper.OrderMapper;
import OrderProcessingSystem.model.Order;
import OrderProcessingSystem.model.OrderItem;
import OrderProcessingSystem.model.OrderStatus;
import OrderProcessingSystem.repository.OrderRepository;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

	private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(OrderStatus.class);

	static {
		ALLOWED_TRANSITIONS.put(OrderStatus.PENDING, Set.of(OrderStatus.PROCESSING, OrderStatus.CANCELLED));
		ALLOWED_TRANSITIONS.put(OrderStatus.PROCESSING, Set.of(OrderStatus.SHIPPED));
		ALLOWED_TRANSITIONS.put(OrderStatus.SHIPPED, Set.of(OrderStatus.DELIVERED));
		ALLOWED_TRANSITIONS.put(OrderStatus.DELIVERED, Set.of());
		ALLOWED_TRANSITIONS.put(OrderStatus.CANCELLED, Set.of());
	}

	private final OrderRepository orderRepository;
	private final OrderMapper orderMapper;

	@Transactional
	public OrderResponse createOrder(CreateOrderRequest request) {
		Order order = Order.builder()
				.customerId(request.getCustomerId())
				.status(OrderStatus.PENDING)
				.build();

		for (OrderItemRequest itemRequest : request.getItems()) {
			OrderItem item = OrderItem.builder()
					.productId(itemRequest.getProductId())
					.productName(itemRequest.getProductName())
					.quantity(itemRequest.getQuantity())
					.unitPrice(itemRequest.getUnitPrice())
					.build();
			order.addItem(item);
		}

		Order savedOrder = orderRepository.save(order);
		return orderMapper.toResponse(savedOrder);
	}

	@Transactional(readOnly = true)
	public OrderResponse getOrderById(Long orderId) {
		Order order = findOrderOrThrow(orderId);
		return orderMapper.toResponse(order);
	}

	@Transactional(readOnly = true)
	public List<OrderResponse> listOrders(OrderStatus status) {
		List<Order> orders = status == null
				? orderRepository.findAll()
				: orderRepository.findByStatus(status);

		return orders.stream()
				.map(orderMapper::toResponse)
				.toList();
	}

	@Transactional
	public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus) {
		Order order = findOrderOrThrow(orderId);
		validateStatusTransition(order.getStatus(), newStatus);
		order.setStatus(newStatus);
		Order updatedOrder = orderRepository.save(order);
		return orderMapper.toResponse(updatedOrder);
	}

	@Transactional
	public OrderResponse cancelOrder(Long orderId) {
		Order order = findOrderOrThrow(orderId);
		if (order.getStatus() != OrderStatus.PENDING) {
			throw new InvalidOrderOperationException(
					"Order can only be cancelled while in PENDING status. Current status: " + order.getStatus());
		}
		order.setStatus(OrderStatus.CANCELLED);
		Order cancelledOrder = orderRepository.save(order);
		return orderMapper.toResponse(cancelledOrder);
	}

	@Transactional
	public int movePendingOrdersToProcessing() {
		List<Order> pendingOrders = orderRepository.findByStatus(OrderStatus.PENDING);
		for (Order order : pendingOrders) {
			order.setStatus(OrderStatus.PROCESSING);
		}
		orderRepository.saveAll(pendingOrders);
		return pendingOrders.size();
	}

	private Order findOrderOrThrow(Long orderId) {
		return orderRepository.findById(orderId)
				.orElseThrow(() -> new OrderNotFoundException(orderId));
	}

	private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
		if (currentStatus == newStatus) {
			return;
		}

		Set<OrderStatus> allowedNextStatuses = ALLOWED_TRANSITIONS.get(currentStatus);
		if (allowedNextStatuses == null || !allowedNextStatuses.contains(newStatus)) {
			throw new InvalidOrderOperationException(
					"Invalid status transition from " + currentStatus + " to " + newStatus);
		}
	}
}
