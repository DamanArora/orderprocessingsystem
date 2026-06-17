package OrderProcessingSystem.dto;

import java.math.BigDecimal;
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
public class OrderItemResponse {

	private String productId;
	private String productName;
	private int quantity;
	private BigDecimal unitPrice;
	private BigDecimal lineTotal;
}
