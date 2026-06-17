package OrderProcessingSystem.controller;

import OrderProcessingSystem.dto.CreateOrderRequest;
import OrderProcessingSystem.dto.OrderResponse;
import OrderProcessingSystem.dto.UpdateOrderStatusRequest;
import OrderProcessingSystem.model.OrderStatus;
import OrderProcessingSystem.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderService orderService;

	@PostMapping
	public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
		OrderResponse response = orderService.createOrder(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/{orderId}")
	public OrderResponse getOrder(@PathVariable Long orderId) {
		return orderService.getOrderById(orderId);
	}

	@GetMapping
	public List<OrderResponse> listOrders(@RequestParam(required = false) OrderStatus status) {
		return orderService.listOrders(status);
	}

	@PutMapping("/{orderId}/status")
	public OrderResponse updateOrderStatus(
			@PathVariable Long orderId,
			@Valid @RequestBody UpdateOrderStatusRequest request) {
		return orderService.updateOrderStatus(orderId, request.getStatus());
	}

	@DeleteMapping("/{orderId}")
	public OrderResponse cancelOrder(@PathVariable Long orderId) {
		return orderService.cancelOrder(orderId);
	}
}
