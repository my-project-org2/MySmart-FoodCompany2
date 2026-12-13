package pk1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pk1.DomainLayer.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static pk1.DomainLayer.Order.OrderStatus.*;

class OrderStatusTest {

    private Order order;
    private Customer customer;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {

        customer = mock(Customer.class);
        restaurant = mock(Restaurant.class);

        order = new Order(
                101,
                customer,
                restaurant,
                "Nablus"
        );
    }

    // ================= INITIAL STATUS =================

    @Test
    void testInitialOrderStatus() {
        assertEquals(PENDING, order.getStatus());
    }

    @Test
    void testInitialPaymentStatus() {
        assertEquals(
                Order.PaymentStatus.PENDING,
                order.getPaymentStatus()
        );
    }

    // ================= VALID TRANSITIONS =================

    @Test
    void testPendingToConfirmed() {
        order.setStatus(CONFIRMED);
        assertEquals(CONFIRMED, order.getStatus());
    }

    @Test
    void testConfirmedToPreparing() {
        order.setStatus(CONFIRMED);
        order.setStatus(PREPARING);

        assertEquals(PREPARING, order.getStatus());
    }

    @Test
    void testPreparingToReady() {
        order.setStatus(CONFIRMED);
        order.setStatus(PREPARING);
        order.setStatus(READY);

        assertEquals(READY, order.getStatus());
    }

    @Test
    void testReadyToOutForDelivery() {
        order.setStatus(CONFIRMED);
        order.setStatus(PREPARING);
        order.setStatus(READY);
        order.setStatus(OUT_FOR_DELIVERY);

        assertEquals(OUT_FOR_DELIVERY, order.getStatus());
    }

    @Test
    void testCompleteOrderLifecycle() {

        completeOrder();

        assertEquals(DELIVERED, order.getStatus());
    }

    @Test
    void testPendingToCancelled() {

        order.setStatus(CANCELLED);

        assertEquals(CANCELLED, order.getStatus());
    }

    // ================= INVALID TRANSITIONS =================

    @Test
    void testCannotSkipConfirmed() {

        assertThrows(
                IllegalStateException.class,
                () -> order.setStatus(PREPARING)
        );

        assertEquals(PENDING, order.getStatus());
    }

    @Test
    void testCannotSkipPreparing() {

        order.setStatus(CONFIRMED);

        assertThrows(
                IllegalStateException.class,
                () -> order.setStatus(READY)
        );

        assertEquals(CONFIRMED, order.getStatus());
    }

    @Test
    void testCannotSkipReady() {

        order.setStatus(CONFIRMED);
        order.setStatus(PREPARING);

        assertThrows(
                IllegalStateException.class,
                () -> order.setStatus(OUT_FOR_DELIVERY)
        );

        assertEquals(PREPARING, order.getStatus());
    }

    @Test
    void testCannotDeliverPendingOrder() {

        assertThrows(
                IllegalStateException.class,
                () -> order.setStatus(DELIVERED)
        );
    }

    @Test
    void testCannotReturnToPending() {

        order.setStatus(CONFIRMED);

        assertThrows(
                IllegalStateException.class,
                () -> order.setStatus(PENDING)
        );
    }

    @Test
    void testCannotCancelConfirmedOrder() {

        order.setStatus(CONFIRMED);

        assertThrows(
                IllegalStateException.class,
                () -> order.setStatus(CANCELLED)
        );
    }

    @Test
    void testCannotChangeDeliveredStatus() {

        completeOrder();

        assertThrows(
                IllegalStateException.class,
                () -> order.setStatus(PENDING)
        );

        assertEquals(DELIVERED, order.getStatus());
    }

    @Test
    void testCannotReopenCancelledOrder() {

        order.setStatus(CANCELLED);

        assertThrows(
                IllegalStateException.class,
                () -> order.setStatus(CONFIRMED)
        );

        assertEquals(CANCELLED, order.getStatus());
    }

    @Test
    void testNullOrderStatus() {

        assertThrows(
                IllegalArgumentException.class,
                () -> order.setStatus(null)
        );

        assertEquals(PENDING, order.getStatus());
    }

    @Test
    void testSameStatusDoesNotThrowException() {

        assertDoesNotThrow(
                () -> order.setStatus(PENDING)
        );

        assertEquals(PENDING, order.getStatus());
    }

    // ================= DELIVERED ORDER PROTECTION =================

    @Test
    void testCannotAddItemAfterDelivery() {

        completeOrder();

        OrderItem item = mock(OrderItem.class);

        assertThrows(
                IllegalStateException.class,
                () -> order.addItem(item)
        );
    }

    @Test
    void testCannotRemoveItemAfterDelivery() {

        OrderItem item = mock(OrderItem.class);

        when(item.getQuantity()).thenReturn(2);

        order.addItem(item);

        completeOrder();

        assertThrows(
                IllegalStateException.class,
                () -> order.removeItem(item)
        );

        assertTrue(order.getItems().contains(item));
    }

    @Test
    void testCannotUpdateQuantityAfterDelivery() {

        OrderItem item = mock(OrderItem.class);

        when(item.getQuantity()).thenReturn(2);

        order.addItem(item);

        completeOrder();

        assertThrows(
                IllegalStateException.class,
                () -> order.updateItemQuantity(item, 5)
        );

        assertEquals(2, order.getTotalQuantity());
    }

    @Test
    void testCannotChangeDistanceAfterDelivery() {

        completeOrder();

        assertThrows(
                IllegalStateException.class,
                () -> order.setDeliveryDistance(10)
        );
    }

    @Test
    void testCannotChangeDeliveryFeeAfterDelivery() {

        completeOrder();

        assertThrows(
                IllegalStateException.class,
                () -> order.setDeliveryFee(15)
        );
    }

    @Test
    void testCannotChangePricingAdjustmentAfterDelivery() {

        completeOrder();

        assertThrows(
                IllegalStateException.class,
                () -> order.setPricingAdjustment(5)
        );
    }

    @Test
    void testCannotChangePricingTypeAfterDelivery() {

        completeOrder();

        assertThrows(
                IllegalStateException.class,
                () -> order.setPricingType("Express")
        );
    }

    @Test
    void testCannotChangePaymentAfterDelivery() {

        completeOrder();

        assertThrows(
                IllegalStateException.class,
                () -> order.setPaymentStatus(
                        Order.PaymentStatus.PAID
                )
        );
    }

    // ================= CANCELLED ORDER PROTECTION =================

    @Test
    void testCannotAddItemAfterCancellation() {

        order.setStatus(CANCELLED);

        OrderItem item = mock(OrderItem.class);

        assertThrows(
                IllegalStateException.class,
                () -> order.addItem(item)
        );
    }

    @Test
    void testCannotChangeFeeAfterCancellation() {

        order.setStatus(CANCELLED);

        assertThrows(
                IllegalStateException.class,
                () -> order.setDeliveryFee(10)
        );
    }

    @Test
    void testCannotChangePaymentAfterCancellation() {

        order.setStatus(CANCELLED);

        assertThrows(
                IllegalStateException.class,
                () -> order.setPaymentStatus(
                        Order.PaymentStatus.PAID
                )
        );
    }

    // ================= OBSERVER TESTING =================

    @Test
    void testObserverNotifiedOnStatusChange() {

        OrderObserver observer = mock(OrderObserver.class);

        order.addObserver(observer);

        order.setStatus(CONFIRMED);

        verify(observer, times(1)).update(order);
    }

    @Test
    void testObserverNotNotifiedOnInvalidTransition() {

        OrderObserver observer = mock(OrderObserver.class);

        order.addObserver(observer);

        assertThrows(
                IllegalStateException.class,
                () -> order.setStatus(DELIVERED)
        );

        verifyNoInteractions(observer);
    }

    @Test
    void testObserverNotNotifiedOnSameStatus() {

        OrderObserver observer = mock(OrderObserver.class);

        order.addObserver(observer);

        order.setStatus(PENDING);

        verifyNoInteractions(observer);
    }

    // ================= HELPER METHOD =================

    private void completeOrder() {

        order.setStatus(CONFIRMED);
        order.setStatus(PREPARING);
        order.setStatus(READY);
        order.setStatus(OUT_FOR_DELIVERY);
        order.setStatus(DELIVERED);
    }
}