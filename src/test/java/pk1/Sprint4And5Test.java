package pk1;

import org.junit.jupiter.api.Test;
import pk1.DomainLayer.*;

import static org.junit.jupiter.api.Assertions.*;

public class Sprint4And5Test {

    @Test
    public void testNormalVsPeakPricingStrategy() {
        PricingStrategy normal = new NormalPricingStrategy();
        PricingStrategy peak = new PeakHourPricingStrategy();

        double normalPrice = normal.calculateFinalPrice(25.0, 10.0);
        double peakPrice = peak.calculateFinalPrice(25.0, 10.0);

        assertTrue(peakPrice > normalPrice, "Peak hour pricing should be higher than normal pricing (US4.3)");
    }

    @Test
    public void testExpressOrderAdditionalFee() {
        Customer customer = new Customer(1, "Noor", "noor@example.com", "Nablus");
        Restaurant restaurant = new Restaurant(1, "Roast", true, null);

        Order standardOrder = new StandardOrder(1, customer, restaurant, "Nablus");
        Order expressOrder = new ExpressOrder(2, customer, restaurant, "Nablus");

        MenuItem item = new MenuItem(1, "Coffee", 20.0, true);
        standardOrder.addItem(new OrderItem(item, 1));
        expressOrder.addItem(new OrderItem(item, 1));

        assertEquals(20.0, standardOrder.calculateTotal());
        assertEquals(20.0, expressOrder.calculateTotal());
        assertEquals(10.0, expressOrder.getAdditionalDeliveryFee());
        assertEquals(34.0, new pk1.ServiceLayer.OrderService().calculateFinalPrice(expressOrder, 1.0), "Express order should add express delivery fee (US5.2)");
    }

    @Test
    public void testBicycleDriverDistanceLimit() {
        BicycleDriver driver = new BicycleDriver(1, "Ahmad", "0599000000");

        assertTrue(driver.canDeliver(3.0), "Bicycle driver can deliver short distances");
        assertFalse(driver.canDeliver(8.0), "Bicycle driver cannot deliver distances over 5km (US5.4)");
    }
}