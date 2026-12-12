package pk1;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.List;

/**
 * خدمة إدارة الطلبات الأساسية في نظام SmartFood.
 * مسؤولة عن إنشاء الطلبات وإضافة العناصر
 * وتأكيد الطلبات وإدارتها وحساب الأسعار.
 */
public class OrderService {

    private final double minOrderValue = 20.0;
    private final DeliveryService deliveryService;

    private PricingStrategy pricingStrategy =
            new NormalPricingStrategy();

    private final NormalPricingStrategy normalPricing =
            new NormalPricingStrategy();

    /**
     * القائمة المشتركة التي تخزن الطلبات في الذاكرة
     * لتظهر مباشرة في لوحة المدير.
     */
    public static ObservableList<Order> allOrders =
            FXCollections.observableArrayList();

    /**
     * منشئ فارغ آمن.
     */
    public OrderService() {
        this.deliveryService = null;
    }

    /**
     * المنشئ الأساسي الذي يستقبل خدمة التوصيل.
     *
     * @param deliveryService خدمة التوصيل
     */
    public OrderService(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    /**
     * إنشاء طلب جديد مع التحقق من الشروط.
     */
    public Order placeOrder(int orderId,
                            Customer customer,
                            Restaurant restaurant,
                            String deliveryAddress)
            throws IllegalArgumentException {

        if (!restaurant.isOpen()) {
            throw new IllegalArgumentException(
                    "Cannot place order from a closed restaurant."
            );
        }

        if (deliveryAddress == null ||
                deliveryAddress.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Invalid delivery address."
            );
        }

        Order newOrder = new Order(
                orderId,
                customer,
                restaurant,
                deliveryAddress
        );

        allOrders.add(newOrder);

        return newOrder;
    }

    /**
     * إضافة صنف إلى الطلب مع التحقق من توفره والكمية.
     */
    public void addItemToOrder(Order order,
                               MenuItem item,
                               int quantity)
            throws IllegalArgumentException {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero."
            );
        }

        if (!item.isAvailable()) {
            throw new IllegalArgumentException(
                    "Item " + item.getName()
                            + " is currently unavailable."
            );
        }

        order.addItem(new OrderItem(item, quantity));
    }

    /**
     * تأكيد الطلب والتحقق من الشروط النهائية.
     */
    public void confirmOrder(
            Order order,
            List<Driver> availableDrivers)
            throws IllegalArgumentException {

        if (order.getItems().isEmpty()) {

            throw new IllegalArgumentException(
                    "Cannot confirm an empty order."
            );
        }

        if (order.calculateTotal() < minOrderValue) {

            throw new IllegalArgumentException(
                    "Order total is below the minimum required value of "
                            + minOrderValue
            );
        }

        order.setStatus(Order.OrderStatus.CONFIRMED);

        if (deliveryService != null) {

            deliveryService.assignDriverToOrder(
                    order,
                    availableDrivers
            );
        }
    }

    /**
     * إلغاء الطلب إذا كان في حالة الانتظار.
     */
    public boolean cancelOrder(Order order) {

        if (order.getStatus() == Order.OrderStatus.PENDING) {

            order.setStatus(Order.OrderStatus.CANCELLED);

            return true;
        }

        return false;
    }

    // ================= PRICING STRATEGY =================

    /**
     * Sets the selected pricing strategy.
     */
    public void setPricingStrategy(
            PricingStrategy pricingStrategy) {

        if (pricingStrategy == null) {

            throw new IllegalArgumentException(
                    "Pricing strategy cannot be null."
            );
        }

        this.pricingStrategy = pricingStrategy;
    }

    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }

    /**
     * Selects a pricing strategy by its name.
     */
    public void selectPricingStrategy(String pricingType) {

        if (pricingType == null) {

            throw new IllegalArgumentException(
                    "Pricing type cannot be null."
            );
        }

        switch (pricingType) {

            case "Normal":
                setPricingStrategy(
                        new NormalPricingStrategy()
                );
                break;

            case "Peak Hour":
                setPricingStrategy(
                        new PeakHourPricingStrategy()
                );
                break;

            case "Express":
                setPricingStrategy(
                        new ExpressPricingStrategy()
                );
                break;

            case "Promotional":
                setPricingStrategy(
                        new PromotionalPricingStrategy()
                );
                break;

            default:
                throw new IllegalArgumentException(
                        "Invalid pricing type."
                );
        }
    }

    /**
     * Returns the currently selected pricing type.
     */
    public String getPricingType() {

        if (pricingStrategy instanceof PeakHourPricingStrategy) {
            return "Peak Hour";
        }

        if (pricingStrategy instanceof ExpressPricingStrategy) {
            return "Express";
        }

        if (pricingStrategy instanceof PromotionalPricingStrategy) {
            return "Promotional";
        }

        if (pricingStrategy instanceof NormalPricingStrategy) {
            return "Normal";
        }

        return pricingStrategy.getClass().getSimpleName();
    }

    /**
     * Calculates the normal delivery fee.
     */
    public double calculateDeliveryFee(
            double subtotal,
            double deliveryDistance) {

        return normalPricing.calculateDeliveryCost(
                subtotal,
                deliveryDistance
        );
    }

    /**
     * Calculates the final price without creating an order.
     * Used by the customer interface to preview prices.
     */
    public double calculateFinalPrice(
            double subtotal,
            double deliveryDistance) {

        if (!Double.isFinite(subtotal) || subtotal < 0) {

            throw new IllegalArgumentException(
                    "Invalid order total."
            );
        }

        if (!Double.isFinite(deliveryDistance)
                || deliveryDistance < 0) {

            throw new IllegalArgumentException(
                    "Invalid delivery distance."
            );
        }

        return pricingStrategy.calculateFinalPrice(
                subtotal,
                deliveryDistance
        );
    }

    /**
     * Calculates and stores the final order pricing.
     */
    public double calculateFinalPrice(
            Order order,
            double deliveryDistance) {

        if (order == null) {

            throw new IllegalArgumentException(
                    "Order cannot be null."
            );
        }

        double subtotal = order.calculateTotal();

        double deliveryFee = calculateDeliveryFee(
                subtotal,
                deliveryDistance
        );

        double normalTotal = subtotal + deliveryFee;

        double finalPrice = calculateFinalPrice(
                subtotal,
                deliveryDistance
        );

        double adjustment = finalPrice - normalTotal;

        order.setDeliveryDistance(deliveryDistance);
        order.setDeliveryFee(deliveryFee);
        order.setPricingAdjustment(adjustment);
        order.setPricingType(getPricingType());

        return finalPrice;
    }
}