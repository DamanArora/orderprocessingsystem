package OrderProcessingSystem.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import tools.jackson.databind.ObjectMapper;
import OrderProcessingSystem.dto.CreateOrderRequest;
import OrderProcessingSystem.dto.OrderItemRequest;
import OrderProcessingSystem.dto.UpdateOrderStatusRequest;
import OrderProcessingSystem.model.OrderStatus;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OrderControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void createOrder_shouldReturnCreatedOrder() throws Exception {
		CreateOrderRequest request = CreateOrderRequest.builder()
				.customerId("customer-456")
				.items(List.of(
						OrderItemRequest.builder()
								.productId("prod-10")
								.productName("Headphones")
								.quantity(1)
								.unitPrice(new BigDecimal("99.00"))
								.build()))
				.build();

		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").exists())
				.andExpect(jsonPath("$.status").value("PENDING"))
				.andExpect(jsonPath("$.items", hasSize(1)))
				.andExpect(jsonPath("$.totalAmount").value(99.00));
	}

	@Test
	void getOrder_shouldReturnOrderById() throws Exception {
		Long orderId = createSampleOrder();

		mockMvc.perform(get("/api/orders/{orderId}", orderId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(orderId))
				.andExpect(jsonPath("$.customerId").value("customer-456"));
	}

	@Test
	void getOrder_shouldReturn404WhenMissing() throws Exception {
		mockMvc.perform(get("/api/orders/{orderId}", 99999))
				.andExpect(status().isNotFound());
	}

	@Test
	void listOrders_shouldFilterByStatus() throws Exception {
		Long orderId = createSampleOrder();

		mockMvc.perform(get("/api/orders").param("status", "PENDING"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id == " + orderId + ")]").exists());
	}

	@Test
	void updateOrderStatus_shouldUpdateStatus() throws Exception {
		Long orderId = createSampleOrder();
		UpdateOrderStatusRequest request = UpdateOrderStatusRequest.builder()
				.status(OrderStatus.PROCESSING)
				.build();

		mockMvc.perform(put("/api/orders/{orderId}/status", orderId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PROCESSING"));
	}

	@Test
	void cancelOrder_shouldCancelPendingOrder() throws Exception {
		Long orderId = createSampleOrder();

		mockMvc.perform(delete("/api/orders/{orderId}", orderId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CANCELLED"));
	}

	@Test
	void cancelOrder_shouldRejectNonPendingOrder() throws Exception {
		Long orderId = createSampleOrder();
		UpdateOrderStatusRequest request = UpdateOrderStatusRequest.builder()
				.status(OrderStatus.PROCESSING)
				.build();

		mockMvc.perform(put("/api/orders/{orderId}/status", orderId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)));

		mockMvc.perform(delete("/api/orders/{orderId}", orderId))
				.andExpect(status().isBadRequest());
	}

	private Long createSampleOrder() throws Exception {
		CreateOrderRequest request = CreateOrderRequest.builder()
				.customerId("customer-456")
				.items(List.of(
						OrderItemRequest.builder()
								.productId("prod-10")
								.productName("Headphones")
								.quantity(1)
								.unitPrice(new BigDecimal("99.00"))
								.build()))
				.build();

		MvcResult result = mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andReturn();

		return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
	}
}
