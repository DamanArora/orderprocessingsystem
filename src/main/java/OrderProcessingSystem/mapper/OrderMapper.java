package OrderProcessingSystem.mapper;

import OrderProcessingSystem.dto.OrderItemResponse;
import OrderProcessingSystem.dto.OrderResponse;
import OrderProcessingSystem.model.Order;
import OrderProcessingSystem.model.OrderItem;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

	public OrderResponse toResponse(Order order) {
		List<OrderItemResponse> items = order.getItems().stream()
				.map(this::toItemResponse)
				.toList();

		return OrderResponse.builder()
				.id(order.getId())
				.customerId(order.getCustomerId())
				.status(order.getStatus())
				.items(items)
				.totalAmount(order.getTotalAmount())
				.createdAt(order.getCreatedAt())
				.updatedAt(order.getUpdatedAt())
				.build();
	}

	private OrderItemResponse toItemResponse(OrderItem item) {
		BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
		return OrderItemResponse.builder()
				.productId(item.getProductId())
				.productName(item.getProductName())
				.quantity(item.getQuantity())
				.unitPrice(item.getUnitPrice())
				.lineTotal(lineTotal)
				.build();
	}
}
