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

class DeliveryServiceTest {
    Order order() { return new Order(901, new Customer(1,"Test","test@example.com","Nablus"), new Restaurant(1,"Test",true,new ArrayList<>()), "Nablus"); }

    NotificationService notification=mock(NotificationService.class);
    DeliveryService service=new DeliveryService(notification);
    @Test void assignsFirstEligible(){Order o=order(); Driver a=new CarDriver(1,"A","1"), b=new CarDriver(2,"B","1"), c=new CarDriver(3,"C","1"); a.setAvailable(false); assertTrue(service.assignDriverToOrder(o,List.of(a,b,c))); assertFalse(b.isAvailable()); assertTrue(c.isAvailable()); verify(notification).sendOrderEmail("test@example.com","Midnight Roast - Driver Assigned","Your driver B has been assigned to your order.");}
    @Test void noEligibleDriver(){Driver d=new BicycleDriver(1,"B","1"); Order o=order(); o.setDeliveryDistance(10); assertFalse(service.assignDriverToOrder(o,List.of(d))); assertFalse(service.assignDriverToOrder(o,List.of())); assertFalse(service.assignDriverToOrder(o,null)); verifyNoInteractions(notification);}
    @Test void observerHandlesDeliveryNotifications(){Order o=order(); o.addObserver(new CustomerNotificationObserver(notification)); o.setStatus(CONFIRMED); o.setStatus(PREPARING); o.setStatus(READY); clearInvocations(notification); service.updateDeliveryStatus(o,OUT_FOR_DELIVERY); service.updateDeliveryStatus(o,DELIVERED); verify(notification).sendOrderEmail("test@example.com","Smart Food Delivery - Order Update","Your order #901 status has changed to: OUT_FOR_DELIVERY"); verify(notification).sendOrderEmail("test@example.com","Smart Food Delivery - Order Update","Your order #901 status has changed to: DELIVERED");}
    @Test void rejectsInvalidStatus(){assertThrows(IllegalArgumentException.class,()->service.updateDeliveryStatus(null,READY)); assertThrows(IllegalArgumentException.class,()->service.updateDeliveryStatus(order(),null)); assertThrows(IllegalStateException.class,()->service.updateDeliveryStatus(order(),DELIVERED));}
    @Test void rejectsStrategyReturningOutsider(){Driver d=new CarDriver(1,"A","1"), other=new CarDriver(2,"B","1"); service.setStrategy((drivers,o)->other); assertNull(service.selectDriver(order(),List.of(d)));}

}
