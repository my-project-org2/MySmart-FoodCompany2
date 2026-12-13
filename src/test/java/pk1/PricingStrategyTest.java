package pk1;

import org.junit.jupiter.api.Test;
import pk1.DomainLayer.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PricingStrategyTest {

    private static final double DELTA = 0.0001;

    // ================= NORMAL PRICING =================

    @Test
    void testNormalDeliveryCost() {
        PricingStrategy strategy = new NormalPricingStrategy();

        assertEquals(10.0,
                strategy.calculateDeliveryCost(25, 5), DELTA);
    }

    @Test
    void testNormalFinalPrice() {
        PricingStrategy strategy = new NormalPricingStrategy();

        assertEquals(35.0,
                strategy.calculateFinalPrice(25, 5), DELTA);
    }

    @Test
    void testFreeDeliveryAtThreshold() {
        PricingStrategy strategy = new NormalPricingStrategy();

        assertEquals(0.0,
                strategy.calculateDeliveryCost(30, 5), DELTA);
    }

    @Test
    void testFreeDeliveryAboveThreshold() {
        PricingStrategy strategy = new NormalPricingStrategy();

        assertEquals(0.0,
                strategy.calculateDeliveryCost(50, 10), DELTA);

        assertEquals(50.0,
                strategy.calculateFinalPrice(50, 10), DELTA);
    }

    @Test
    void testBelowFreeDeliveryThreshold() {
        PricingStrategy strategy = new NormalPricingStrategy();

        assertEquals(4.0,
                strategy.calculateDeliveryCost(29.99, 1), DELTA);
    }

    @Test
    void testZeroOrderTotal() {
        PricingStrategy strategy = new NormalPricingStrategy();

        assertEquals(0.0,
                strategy.calculateDeliveryCost(0, 5), DELTA);

        assertEquals(0.0,
                strategy.calculateFinalPrice(0, 5), DELTA);
    }

    @Test
    void testZeroDistance() {
        PricingStrategy strategy = new NormalPricingStrategy();

        assertEquals(2.50,
                strategy.calculateDeliveryCost(25, 0), DELTA);
    }

    @Test
    void testNegativeOrderTotal() {
        PricingStrategy strategy = new NormalPricingStrategy();

        assertThrows(IllegalArgumentException.class,
                () -> strategy.calculateDeliveryCost(-10, 5));
    }

    @Test
    void testNegativeDistance() {
        PricingStrategy strategy = new NormalPricingStrategy();

        assertThrows(IllegalArgumentException.class,
                () -> strategy.calculateDeliveryCost(25, -5));
    }

    @Test
    void testInvalidOrderTotal() {
        PricingStrategy strategy = new NormalPricingStrategy();

        assertThrows(IllegalArgumentException.class,
                () -> strategy.calculateDeliveryCost(Double.NaN, 5));

        assertThrows(IllegalArgumentException.class,
                () -> strategy.calculateDeliveryCost(
                        Double.POSITIVE_INFINITY, 5));
    }

    @Test
    void testInvalidDistance() {
        PricingStrategy strategy = new NormalPricingStrategy();

        assertThrows(IllegalArgumentException.class,
                () -> strategy.calculateDeliveryCost(25, Double.NaN));

        assertThrows(IllegalArgumentException.class,
                () -> strategy.calculateDeliveryCost(
                        25, Double.POSITIVE_INFINITY));
    }

    // ================= PEAK HOUR PRICING =================

    @Test
    void testPeakHourDeliveryCost() {
        PricingStrategy strategy = new PeakHourPricingStrategy();

        assertEquals(13.0,
                strategy.calculateDeliveryCost(25, 5), DELTA);
    }

    @Test
    void testPeakHourFinalPrice() {
        PricingStrategy strategy = new PeakHourPricingStrategy();

        assertEquals(38.0,
                strategy.calculateFinalPrice(25, 5), DELTA);
    }

    @Test
    void testPeakHourFreeDelivery() {
        PricingStrategy strategy = new PeakHourPricingStrategy();

        assertEquals(0.0,
                strategy.calculateDeliveryCost(40, 5), DELTA);

        assertEquals(40.0,
                strategy.calculateFinalPrice(40, 5), DELTA);
    }

    @Test
    void testPeakHourInvalidInput() {
        PricingStrategy strategy = new PeakHourPricingStrategy();

        assertThrows(IllegalArgumentException.class,
                () -> strategy.calculateFinalPrice(25, -1));
    }

    // ================= EXPRESS PRICING =================

    @Test
    void testExpressDeliveryCost() {
        PricingStrategy strategy = new ExpressPricingStrategy();

        assertEquals(10.0,
                strategy.calculateDeliveryCost(25, 5), DELTA);
    }

    @Test
    void testExpressFinalPrice() {
        PricingStrategy strategy = new ExpressPricingStrategy();

        assertEquals(42.0,
                strategy.calculateFinalPrice(25, 5), DELTA);
    }

    @Test
    void testExpressWithFreeDelivery() {
        PricingStrategy strategy = new ExpressPricingStrategy();

        assertEquals(0.0,
                strategy.calculateDeliveryCost(40, 5), DELTA);

        assertEquals(48.0,
                strategy.calculateFinalPrice(40, 5), DELTA);
    }

    @Test
    void testExpressInvalidInput() {
        PricingStrategy strategy = new ExpressPricingStrategy();

        assertThrows(IllegalArgumentException.class,
                () -> strategy.calculateFinalPrice(-25, 5));
    }

    // ================= PROMOTIONAL PRICING =================

    @Test
    void testPromotionalDeliveryCost() {
        PricingStrategy strategy =
                new PromotionalPricingStrategy();

        assertEquals(10.0,
                strategy.calculateDeliveryCost(25, 5), DELTA);
    }

    @Test
    void testPromotionalFinalPrice() {
        PricingStrategy strategy =
                new PromotionalPricingStrategy();

        assertEquals(29.75,
                strategy.calculateFinalPrice(25, 5), DELTA);
    }

    @Test
    void testPromotionalFreeDelivery() {
        PricingStrategy strategy =
                new PromotionalPricingStrategy();

        assertEquals(0.0,
                strategy.calculateDeliveryCost(40, 5), DELTA);

        assertEquals(34.0,
                strategy.calculateFinalPrice(40, 5), DELTA);
    }

    @Test
    void testCustomPromotionalDiscount() {
        PricingStrategy strategy =
                new PromotionalPricingStrategy(
                        new PercentageDiscountStrategy(0.20));

        assertEquals(28.0,
                strategy.calculateFinalPrice(25, 5), DELTA);
    }

    @Test
    void testNullDiscountStrategy() {
        assertThrows(IllegalArgumentException.class,
                () -> new PromotionalPricingStrategy(null));
    }

    @Test
    void testPromotionalInvalidInput() {
        PricingStrategy strategy =
                new PromotionalPricingStrategy();

        assertThrows(IllegalArgumentException.class,
                () -> strategy.calculateFinalPrice(25, -5));
    }

    // ================= MOCKITO =================

    @Test
    void testPromotionalPricingWithMockDiscount() {

        DiscountStrategy mockDiscount =
                mock(DiscountStrategy.class);

        when(mockDiscount.applyDiscount(35.0))
                .thenReturn(30.0);

        PricingStrategy strategy =
                new PromotionalPricingStrategy(mockDiscount);

        double result =
                strategy.calculateFinalPrice(25, 5);

        assertEquals(30.0, result, DELTA);

        verify(mockDiscount, times(1))
                .applyDiscount(35.0);
    }
}