package pk1;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.List;
import java.time.LocalDateTime;

/**
 * خدمة إدارة الطلبات في نظام Smart Food Delivery.
 * مسؤولة عن إنشاء الطلبات وإدارتها والتسعير والإشعارات.
 */
public class OrderService {

    private final double minOrderValue = 20.0;

    private final DeliveryService deliveryService;
    private final NotificationService notificationService;

    private PricingStrategy pricingStrategy =
            new NormalPricingStrategy();

    private final NormalPricingStrategy normalPricing =
            new NormalPricingStrategy();

    public static ObservableList<Order> allOrders =
            FXCollections.observableArrayList();

    // ================= CONSTRUCTORS =================

    public OrderService() {
        this(null, new NotificationService());
    }

    public OrderService(DeliveryService deliveryService) {
        this(deliveryService, new NotificationService());
    }

    public OrderService(
            DeliveryService deliveryService,
            NotificationService notificationService) {

        if (notificationService == null) {
            throw new IllegalArgumentException(
                    "Notification service cannot be null."
            );
        }

        this.deliveryService = deliveryService;
        this.notificationService = notificationService;
    }

    // ================= ORDER CREATION =================

    /**
     * Creates a standard order by default.
     * Maintains compatibility with existing code.
     */
    public Order placeOrder(
            int orderId,
            Customer customer,
            Restaurant restaurant,
            String deliveryAddress) {

        return placeOrder(
                orderId,
                customer,
                restaurant,
                deliveryAddress,
                "Standard",
                null
        );
    }

    /**
     * Creates an order based on its selected type.
     */
    public Order placeOrder(
            int orderId,
            Customer customer,
            Restaurant restaurant,
            String deliveryAddress,
            String orderType,
            LocalDateTime scheduledTime) {

        if (restaurant == null || !restaurant.isOpen()) {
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

        if (orderType == null) {
            throw new IllegalArgumentException(
                    "Order type cannot be null."
            );
        }

        Order newOrder;

        // ================= POLYMORPHISM =================

        switch (orderType) {

            case "Standard":

                newOrder = new StandardOrder(
                        orderId,
                        customer,
                        restaurant,
                        deliveryAddress
                );

                break;

            case "Express":

                newOrder = new ExpressOrder(
                        orderId,
                        customer,
                        restaurant,
                        deliveryAddress
                );

                break;

            case "Scheduled":

                newOrder = new ScheduledOrder(
                        orderId,
                        customer,
                        restaurant,
                        deliveryAddress,
                        scheduledTime
                );

                break;

            default:

                throw new IllegalArgumentException(
                        "Invalid order type."
                );
        }

        // Validate the selected order type.
        newOrder.validateOrderType();

        // ================= OBSERVER PATTERN =================

        newOrder.addObserver(
                new CustomerNotificationObserver(
                        notificationService
                )
        );

        ManagerDashboard.registerOrderObserver(newOrder);

        allOrders.add(newOrder);

        return newOrder;
    }

    // ================= ADD ORDER ITEMS =================

    public void addItemToOrder(
            Order order,
            MenuItem item,
            int quantity) {

        if (order == null || item == null) {

            throw new IllegalArgumentException(
                    "Order and item cannot be null."
            );
        }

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

    // ================= CONFIRM ORDER =================

    public void confirmOrder(
            Order order,
            List<Driver> availableDrivers) {

        if (order == null) {

            throw new IllegalArgumentException(
                    "Order cannot be null."
            );
        }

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

        // Polymorphic validation.
        order.validateOrderType();

        // Automatically notifies registered observers.
        order.setStatus(Order.OrderStatus.CONFIRMED);

        if (deliveryService != null) {

            deliveryService.assignDriverToOrder(
                    order,
                    availableDrivers
            );
        }
    }

    // ================= CANCEL ORDER =================

    public boolean cancelOrder(Order order) {

        if (order == null) {
            return false;
        }

        if (order.getStatus() == Order.OrderStatus.PENDING) {

            order.setStatus(Order.OrderStatus.CANCELLED);

            return true;
        }

        return false;
    }

    // ================= PRICING STRATEGY =================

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

    // ================= DELIVERY COST =================

    public double calculateDeliveryFee(
            double subtotal,
            double deliveryDistance) {

        return normalPricing.calculateDeliveryCost(
                subtotal,
                deliveryDistance
        );
    }

    // ================= PRICE PREVIEW =================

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

    // ================= FINAL ORDER PRICE =================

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

        // Polymorphic additional delivery fee.
        double additionalFee =
                order.getAdditionalDeliveryFee();

        // Avoid charging two express surcharges.
        if (additionalFee > 0 &&
                pricingStrategy instanceof ExpressPricingStrategy) {

            finalPrice = normalTotal;
        }

        finalPrice += additionalFee;

        double adjustment = finalPrice - normalTotal;

        order.setDeliveryDistance(deliveryDistance);
        order.setDeliveryFee(deliveryFee);
        order.setPricingAdjustment(adjustment);
        order.setPricingType(getPricingType());

        return finalPrice;
    }
}