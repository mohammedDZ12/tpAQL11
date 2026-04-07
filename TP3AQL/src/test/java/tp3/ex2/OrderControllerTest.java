package tp3.ex2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests d'intégration - Exercice 2
 * Interaction OrderController -> OrderService -> OrderDao
 */
@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private OrderDao orderDao;

    private OrderService orderService;
    private OrderController orderController;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderDao);
        orderController = new OrderController(orderService);
    }

    @Test
    @DisplayName("createOrder doit appeler OrderService.createOrder avec la bonne commande")
    void testCreateOrder_CallsServiceWithCorrectOrder() {
        // Arrange
        Order order = new Order("CMD-001", "Laptop", 1, 999.99);

        // On mock directement OrderService pour vérifier son appel
        OrderService mockOrderService = mock(OrderService.class);
        OrderController controller = new OrderController(mockOrderService);

        // Act
        controller.createOrder(order);

        // Assert
        verify(mockOrderService, times(1)).createOrder(order);
    }

    @Test
    @DisplayName("createOrder doit propager l'appel jusqu'à OrderDao.saveOrder")
    void testCreateOrder_PropagatesCallToDao() {
        // Arrange
        Order order = new Order("CMD-002", "Smartphone", 2, 499.99);

        // Act
        orderController.createOrder(order);

        // Assert - on vérifie que le DAO est bien appelé avec la même commande
        verify(orderDao, times(1)).saveOrder(order);
    }

    @Test
    @DisplayName("createOrder avec commande null doit lever IllegalArgumentException")
    void testCreateOrder_NullOrder_ThrowsException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> orderController.createOrder(null));
        verify(orderDao, never()).saveOrder(any());
    }

    @Test
    @DisplayName("createOrder doit passer l'objet commande exact au DAO")
    void testCreateOrder_PassesExactOrderObjectToDao() {
        // Arrange
        Order order = new Order("CMD-003", "Tablet", 3, 299.99);

        // Act
        orderController.createOrder(order);

        // Assert - capture de l'argument passé au DAO
        verify(orderDao).saveOrder(argThat(savedOrder ->
                savedOrder.getId().equals("CMD-003") &&
                savedOrder.getProduct().equals("Tablet") &&
                savedOrder.getQuantity() == 3 &&
                savedOrder.getPrice() == 299.99
        ));
    }

    @Test
    @DisplayName("createOrder ne doit appeler saveOrder qu'une seule fois")
    void testCreateOrder_SaveOrderCalledExactlyOnce() {
        // Arrange
        Order order = new Order("CMD-004", "Monitor", 1, 350.00);

        // Act
        orderController.createOrder(order);

        // Assert
        verify(orderDao, times(1)).saveOrder(any());
    }
}
