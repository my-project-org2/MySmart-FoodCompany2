package pk1;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import pk1.DomainLayer.*;
import pk1.ServiceLayer.*;
import pk1.PersistenceLayer.OrderRepository;
import java.util.*;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static pk1.DomainLayer.Order.OrderStatus.*;

class OrderObserverTest {
    Order order() { return new Order(901, new Customer(1,"Test","test@example.com","Nablus"), new Restaurant(1,"Test",true,new ArrayList<>()), "Nablus"); }

    @Test void sendsCustomerEmail() { Order o=order(); NotificationService n=mock(NotificationService.class); o.addObserver(new CustomerNotificationObserver(n)); o.setStatus(CONFIRMED); verify(n).sendOrderEmail("test@example.com","Smart Food Delivery - Order Update","Your order #901 status has changed to: CONFIRMED"); }
    @Test void ignoresMissingOrderOrCustomer() { NotificationService n=mock(NotificationService.class); CustomerNotificationObserver observer=new CustomerNotificationObserver(n); observer.update(null); observer.update(mock(Order.class)); verifyNoInteractions(n); }
    @Test void duplicateAndRemovedObserver() { Order o=order(); OrderObserver observer=mock(OrderObserver.class); o.addObserver(null); o.addObserver(observer); o.addObserver(observer); o.setStatus(CONFIRMED); o.removeObserver(observer); o.setStatus(PREPARING); verify(observer,times(1)).update(o); }
    @Test void eventLogRecordsStatus() { Order o=order(); OrderEventLog.getNotifications().clear(); try { OrderEventLog.registerOrderObserver(null); OrderEventLog.registerOrderObserver(o); o.setStatus(CONFIRMED); assertTrue(OrderEventLog.getNotifications().get(0).contains("Order #901 status changed to CONFIRMED")); } finally { OrderEventLog.getNotifications().clear(); } }

}
