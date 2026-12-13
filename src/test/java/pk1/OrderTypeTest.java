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

class OrderTypeTest {
    Order order() { return new Order(901, new Customer(1,"Test","test@example.com","Nablus"), new Restaurant(1,"Test",true,new ArrayList<>()), "Nablus"); }

    @Test void standard() { Order o=order(); Order s=new StandardOrder(1,o.getCustomer(),o.getRestaurant(),"Nablus"); assertEquals("Standard",s.getOrderType()); assertEquals(0,s.getAdditionalDeliveryFee(),0.001); assertDoesNotThrow(s::validateOrderType); }
    @Test void express() { Order o=order(); Order e=new ExpressOrder(1,o.getCustomer(),o.getRestaurant(),"Nablus"); assertEquals("Express",e.getOrderType()); assertEquals(10,e.getAdditionalDeliveryFee(),0.001); }
    @Test void scheduledFuture() { Order o=order(); LocalDateTime t=LocalDateTime.now().plusDays(1); ScheduledOrder s=new ScheduledOrder(1,o.getCustomer(),o.getRestaurant(),"Nablus",t); assertEquals(t,s.getScheduledTime()); assertEquals("Scheduled",s.getOrderType()); assertDoesNotThrow(s::validateOrderType); }
    @Test void scheduledInvalid() { Order o=order(); assertThrows(IllegalArgumentException.class,()->new ScheduledOrder(1,o.getCustomer(),o.getRestaurant(),"Nablus",null)); assertThrows(IllegalArgumentException.class,()->new ScheduledOrder(1,o.getCustomer(),o.getRestaurant(),"Nablus",LocalDateTime.now().minusDays(1))); }

}
