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

class DiscountStrategyTest {

    @Test void discounts(){assertEquals(85,new PercentageDiscountStrategy(.15).applyDiscount(100),.001); assertEquals(100,new PercentageDiscountStrategy(0).applyDiscount(100),.001); assertEquals(0,new PercentageDiscountStrategy(1).applyDiscount(100),.001);}
    @Test void invalidRates(){for(double x:new double[]{-1,1.01,Double.NaN,Double.POSITIVE_INFINITY}) assertThrows(IllegalArgumentException.class,()->new PercentageDiscountStrategy(x));}
    @Test void invalidTotals(){DiscountStrategy d=new PercentageDiscountStrategy(.15); for(double x:new double[]{-1,Double.NaN,Double.POSITIVE_INFINITY}) assertThrows(IllegalArgumentException.class,()->d.applyDiscount(x));}

}
