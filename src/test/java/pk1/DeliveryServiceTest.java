
package pk1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pk1.DomainLayer.Customer;
import pk1.DomainLayer.Driver;
import pk1.DomainLayer.Order;
import pk1.ServiceLayer.DeliveryService;
import pk1.ServiceLayer.NotificationService;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DeliveryServiceTest {

    private NotificationService notificationService;
    private DeliveryService deliveryService;

    private Order order;
    private Customer customer;

    @BeforeEach
    void setUp() {
        notificationService = mock(NotificationService.class);
        deliveryService = new DeliveryService(notificationService);

        order = mock(Order.class);
        customer = mock(Customer.class);

        when(order.getCustomer()).thenReturn(customer);
        when(customer.getEmail()).thenReturn("test@example.com");
    }

    @Test
    void shouldAssignFirstAvailableDriver() {
        Driver unavailable = mock(Driver.class);
        Driver available = mock(Driver.class);

        when(unavailable.isAvailable()).thenReturn(false);
        when(available.isAvailable()).thenReturn(true);
        when(available.getName()).thenReturn("Ahmad");

        boolean result = deliveryService.assignDriverToOrder(
                order,
                Arrays.asList(unavailable, available)
        );

        assertTrue(result);

        verify(available).setAvailable(false);
        verify(unavailable, never()).setAvailable(false);

        verify(notificationService).sendOrderEmail(
                "test@example.com",
                "Midnight Roast - Driver Assigned",
                "Your driver Ahmad has been assigned to your order."
        );
    }

    @Test
    void shouldReturnFalseWhenNoDriverAvailable() {
        Driver driver = mock(Driver.class);

        when(driver.isAvailable()).thenReturn(false);

        boolean result = deliveryService.assignDriverToOrder(
                order,
                Collections.singletonList(driver)
        );

        assertFalse(result);

        verify(driver, never()).setAvailable(false);
        verifyNoInteractions(notificationService);
    }

    @Test
    void shouldReturnFalseForEmptyDriverList() {
        boolean result = deliveryService.assignDriverToOrder(
                order,
                Collections.emptyList()
        );

        assertFalse(result);
        verifyNoInteractions(notificationService);
    }

    @Test
    void shouldAssignOnlyFirstAvailableDriver() {
        Driver first = mock(Driver.class);
        Driver second = mock(Driver.class);

        when(first.isAvailable()).thenReturn(true);
        when(first.getName()).thenReturn("Ali");

        boolean result = deliveryService.assignDriverToOrder(
                order,
                Arrays.asList(first, second)
        );

        assertTrue(result);

        verify(first).setAvailable(false);
        verifyNoInteractions(second);

        verify(notificationService, times(1))
                .sendOrderEmail(
                        "test@example.com",
                        "Midnight Roast - Driver Assigned",
                        "Your driver Ali has been assigned to your order."
                );
    }

    @Test
    void shouldNotifyWhenOutForDelivery() {
        deliveryService.updateDeliveryStatus(
                order,
                Order.OrderStatus.OUT_FOR_DELIVERY
        );

        verify(order).setStatus(
                Order.OrderStatus.OUT_FOR_DELIVERY
        );

        verify(notificationService).sendOrderEmail(
                "test@example.com",
                "Midnight Roast - Out for Delivery",
                "Your order is out for delivery!"
        );
    }

    @Test
    void shouldNotifyWhenDelivered() {
        deliveryService.updateDeliveryStatus(
                order,
                Order.OrderStatus.DELIVERED
        );

        verify(order).setStatus(
                Order.OrderStatus.DELIVERED
        );

        verify(notificationService).sendOrderEmail(
                "test@example.com",
                "Midnight Roast - Order Delivered",
                "Your order has been delivered. Enjoy your meal!"
        );
    }

    @Test
    void shouldNotSendNotificationForOtherStatus() {
        deliveryService.updateDeliveryStatus(
                order,
                Order.OrderStatus.PENDING
        );

        verify(order).setStatus(
                Order.OrderStatus.PENDING
        );

        verifyNoInteractions(notificationService);
    }
}
