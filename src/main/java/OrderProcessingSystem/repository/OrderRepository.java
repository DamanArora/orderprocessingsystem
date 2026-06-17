package OrderProcessingSystem.repository;

import OrderProcessingSystem.model.Order;
import OrderProcessingSystem.model.OrderStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

	List<Order> findByStatus(OrderStatus status);
}
