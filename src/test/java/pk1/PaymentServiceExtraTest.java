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

class PaymentServiceExtraTest {
    Order order() { return new Order(901, new Customer(1,"Test","test@example.com","Nablus"), new Restaurant(1,"Test",true,new ArrayList<>()), "Nablus"); }

    PaymentService service=new PaymentService();
    Order payable(){Order o=order(); o.addItem(new OrderItem(new MenuItem(1,"Meal",20,true),1)); o.setDeliveryFee(5); return o;}
    @Test void exactAndDuplicate(){Order o=payable(); assertTrue(service.processCashPayment(o,25)); assertEquals(Order.PaymentStatus.PAID,o.getPaymentStatus()); assertEquals(CONFIRMED,o.getStatus()); assertFalse(service.processCashPayment(o,25)); assertEquals(Order.PaymentStatus.PAID,o.getPaymentStatus());}
    @Test void invalidAmountsAndRetry(){Order o=payable(); for(double x:new double[]{-1,Double.NaN,Double.POSITIVE_INFINITY,24.99}) {assertFalse(service.processCashPayment(o,x)); assertEquals(Order.PaymentStatus.FAILED,o.getPaymentStatus()); assertEquals(PENDING,o.getStatus());} assertTrue(service.processCashPayment(o,25));}
    @Test void emptyAndNull(){assertFalse(service.processCashPayment(order(),10)); assertThrows(IllegalArgumentException.class,()->service.processCashPayment(null,10));}
    @Test void cancelledOrder(){Order o=payable(); o.setStatus(CANCELLED); assertFalse(service.processCashPayment(o,25)); assertEquals(Order.PaymentStatus.PENDING,o.getPaymentStatus());}

}
