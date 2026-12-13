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

class OrderServiceExtraTest {
    Order order() { return new Order(901, new Customer(1,"Test","test@example.com","Nablus"), new Restaurant(1,"Test",true,new ArrayList<>()), "Nablus"); }

    OrderService service=new OrderService(null,mock(NotificationService.class));
    @AfterEach void cleanup(){new OrderRepository().clear(); OrderEventLog.getNotifications().clear();}
    @Test void repositoryIntegration(){Order o=order(); Order created=service.placeOrder(987,o.getCustomer(),o.getRestaurant(),"Nablus"); assertSame(created,new OrderRepository().findById(987)); assertTrue(OrderService.allOrders.contains(created));}
    @Test void invalidCreation(){Order o=order(); assertThrows(IllegalArgumentException.class,()->service.placeOrder(1,o.getCustomer(),null,"Nablus")); assertThrows(IllegalArgumentException.class,()->service.placeOrder(1,o.getCustomer(),o.getRestaurant()," ")); assertThrows(IllegalArgumentException.class,()->service.placeOrder(1,o.getCustomer(),o.getRestaurant(),"Nablus","Unknown",null));}
    @Test void invalidConfirmation(){Order o=order(); assertThrows(IllegalArgumentException.class,()->service.confirmOrder(o,List.of())); o.addItem(new OrderItem(new MenuItem(1,"Meal",5,true),1)); assertThrows(IllegalArgumentException.class,()->service.confirmOrder(o,List.of()));}
    @Test void pricingSelection(){for(String s:List.of("Normal","Peak Hour","Express","Promotional")){service.selectPricingStrategy(s); assertEquals(s,service.getPricingType());} assertThrows(IllegalArgumentException.class,()->service.selectPricingStrategy("Unknown")); assertThrows(IllegalArgumentException.class,()->service.setPricingStrategy(null));}
    @Test void expressFeeNotDuplicated(){Order o=order(); Order e=new ExpressOrder(1,o.getCustomer(),o.getRestaurant(),"Nablus"); e.addItem(new OrderItem(new MenuItem(1,"Meal",25,true),1)); assertEquals(45,service.calculateFinalPrice(e,5),.001); service.selectPricingStrategy("Express"); assertEquals(42,service.calculateFinalPrice(e,5),.001); assertEquals(42,e.calculateFinalTotal(),.001);}

}
