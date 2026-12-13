
package pk1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pk1.DomainLayer.*;
import pk1.ServiceLayer.PaymentService;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentServiceTest {

    private PaymentService paymentService;
    private Order order;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService();

        Customer customer = new Customer(
                1,
                "Test Customer",
                "test@example.com",
                "Ramallah"
        );

        MenuItem menuItem = mock(MenuItem.class);
        when(menuItem.getPrice()).thenReturn(10.0);

        Restaurant restaurant = new Restaurant(
                1,
                "Test Restaurant",
                true,
                Collections.singletonList(menuItem)
        );

        order = new Order(
                999,
                customer,
                restaurant,
                "Ramallah"
        );

        order.addItem(new OrderItem(menuItem, 2));
    }

    @Test
    void processCashPaymentWithEnoughAmount() {
        boolean result =
                paymentService.processCashPayment(order, 25.0);

        assertTrue(result);
        assertEquals(Order.OrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    void processCashPaymentWithExactAmount() {
        boolean result =
                paymentService.processCashPayment(order, 20.0);

        assertTrue(result);
        assertEquals(Order.OrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    void processCashPaymentWithInsufficientAmount() {
        boolean result =
                paymentService.processCashPayment(order, 19.0);

        assertFalse(result);
        assertEquals(Order.OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void processCashPaymentWithZeroAmount() {
        boolean result =
                paymentService.processCashPayment(order, 0.0);

        assertFalse(result);
        assertEquals(Order.OrderStatus.PENDING, order.getStatus());
    }
}
