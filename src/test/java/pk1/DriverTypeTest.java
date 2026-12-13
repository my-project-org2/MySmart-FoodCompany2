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

class DriverTypeTest {
    Order order() { return new Order(901, new Customer(1,"Test","test@example.com","Nablus"), new Restaurant(1,"Test",true,new ArrayList<>()), "Nablus"); }

    @Test void bicycleLimits() { Driver d=new BicycleDriver(1,"B","1"); assertTrue(d.canDeliver(5)); assertFalse(d.canDeliver(5.01)); assertEquals(5,d.getMaxOrderCapacity()); assertEquals("Bicycle",d.getVehicleType()); }
    @Test void motorcycleLimits() { Driver d=new MotorcycleDriver(1,"M","1"); assertTrue(d.canDeliver(20)); assertFalse(d.canDeliver(20.01)); assertEquals(10,d.getMaxOrderCapacity()); assertEquals("Motorcycle",d.getVehicleType()); }
    @Test void carLimits() { CarDriver d=new CarDriver(1,"C","1"); assertTrue(d.canDeliver(100)); assertTrue(d.supportsLargeOrders()); assertEquals(30,d.getMaxOrderCapacity()); assertEquals("Car",d.getVehicleType()); }
    @Test void electricBatteryAndRange() { ElectricVehicleDriver d=new ElectricVehicleDriver(1,"E","1",19); assertFalse(d.canDeliver(1)); d.setBatteryPercentage(20); assertEquals(40,d.getRemainingRange(),0.001); assertTrue(d.canDeliver(40)); assertFalse(d.canDeliver(40.01)); assertEquals(20,d.getBatteryPercentage(),0.001); assertEquals("Electric Car",d.getVehicleType()); assertEquals(30,d.getMaxOrderCapacity()); }
    @Test void invalidBattery() { for(double b:new double[]{-1,101,Double.NaN,Double.POSITIVE_INFINITY}) assertThrows(IllegalArgumentException.class,()->new ElectricVehicleDriver(1,"E","1",b)); }
    @Test void largeOrderEligibility() { Order o=order(); o.setDeliveryDistance(3); o.addItem(new OrderItem(new MenuItem(1,"Meal",5,true),12)); assertFalse(new BicycleDriver(1,"B","1").canDeliver(o)); assertFalse(new MotorcycleDriver(2,"M","1").canDeliver(o)); assertTrue(new CarDriver(3,"C","1").canDeliver(o)); assertTrue(new ElectricVehicleDriver(4,"E","1",80).canDeliver(o)); }
    @Test void invalidDistanceAndAvailability() { Driver d=new Driver(1,"D","1"); assertFalse(d.canDeliver(-1)); assertFalse(d.canDeliver(Double.NaN)); assertFalse(d.canDeliver((Order)null)); d.setAvailable(false); assertFalse(d.canDeliver(1)); }

}
