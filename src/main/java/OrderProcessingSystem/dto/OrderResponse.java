package OrderProcessingSystem.dto;

import OrderProcessingSystem.model.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {

	private Long id;
	private String customerId;
	private OrderStatus status;
	private List<OrderItemResponse> items;
	private BigDecimal totalAmount;
	private Instant createdAt;
	private Instant updatedAt;
}
