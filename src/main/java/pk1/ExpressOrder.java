package pk1;

public class ExpressOrder extends Order {
    private static final double EXPRESS_FEE = 10.0; // رسوم إضافية للتوصيل السريع (US5.2)

    public ExpressOrder(int orderId, Customer customer, Restaurant restaurant, String deliveryAddress) {
        super(orderId, customer, restaurant, deliveryAddress);
    }

    @Override
    public double calculateTotal() {
        return super.calculateTotal() + EXPRESS_FEE;
    }
}