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

class DriverSelectionStrategyTest {
    Order order() { return new Order(901, new Customer(1,"Test","test@example.com","Nablus"), new Restaurant(1,"Test",true,new ArrayList<>()), "Nablus"); }

    Driver driver(int id,double km,double eta) { Driver d=new CarDriver(id,"D"+id,"123"); d.setDistanceKm(km); d.setEtaMinutes(eta); return d; }
    @Test void nearestAndFastestDiffer() { Order o=order(); Driver a=driver(1,1,9), b=driver(2,4,2); assertSame(a,new NearestDriverStrategy().selectDriver(List.of(b,a),o)); assertSame(b,new FastestDriverStrategy().selectDriver(List.of(a,b),o)); }
    @Test void skipsUnavailableAndInvalidMetrics() { Order o=order(); Driver a=driver(1,0,0), b=driver(2,-1,Double.NaN), c=driver(3,4,5); a.setAvailable(false); for(DriverSelectionStrategy s: List.of(new NearestDriverStrategy(),new FastestDriverStrategy())) assertSame(c,s.selectDriver(Arrays.asList(null,a,b,c),o)); }
    @Test void emptyAndNullInputs() { for(DriverSelectionStrategy s: List.of(new NearestDriverStrategy(),new FastestDriverStrategy())) { assertNull(s.selectDriver(null,order())); assertNull(s.selectDriver(List.of(),order())); assertNull(s.selectDriver(List.of(driver(1,1,1)),null)); assertNull(s.selectDriver(List.of(driver(1,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY)),order())); } }
    @Test void skipsIneligibleVehicle() { Order o=order(); o.setDeliveryDistance(10); Driver a=new BicycleDriver(1,"Bike","123"), b=driver(2,4,5); a.setDistanceKm(1); a.setEtaMinutes(1); assertSame(b,new NearestDriverStrategy().selectDriver(List.of(a,b),o)); assertSame(b,new FastestDriverStrategy().selectDriver(List.of(a,b),o)); }

}
