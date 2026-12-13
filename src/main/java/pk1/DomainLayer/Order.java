package pk1.DomainLayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a food delivery order.
 * Manages order items, status transitions, pricing,
 * payment status, and observer notifications.
 */
public class Order implements OrderSubject {

    // ================= ORDER STATUS =================

    public enum OrderStatus {
        PENDING,
        CONFIRMED,
        PREPARING,
        READY,
        OUT_FOR_DELIVERY,
        DELIVERED,
        CANCELLED
    }

    // ================= PAYMENT STATUS =================

    public enum PaymentStatus {
        PENDING,
        PAID,
        FAILED
    }

    // ================= FIELDS =================

    private final int orderId;
    private final Customer customer;
    private final Restaurant restaurant;

    private final List<OrderItem> items;

    private OrderStatus status;
    private PaymentStatus paymentStatus;

    private final String deliveryAddress;

    // Delivery pricing
    private double deliveryDistance;
    private double deliveryFee;

    // Dynamic pricing
    private double pricingAdjustment;
    private String pricingType = "Normal";

    // Observer Pattern
    private final List<OrderObserver> observers =
            new ArrayList<>();

    // ================= CONSTRUCTOR =================

    /**
     * Creates a new order with PENDING status.
     */
    public Order(int orderId,
                 Customer customer,
                 Restaurant restaurant,
                 String deliveryAddress) {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer cannot be null."
            );
        }

        if (restaurant == null) {
            throw new IllegalArgumentException(
                    "Restaurant cannot be null."
            );
        }

        if (deliveryAddress == null ||
                deliveryAddress.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Invalid delivery address."
            );
        }

        this.orderId = orderId;
        this.customer = customer;
        this.restaurant = restaurant;
        this.deliveryAddress = deliveryAddress.trim();

        this.items = new ArrayList<>();

        this.status = OrderStatus.PENDING;
        this.paymentStatus = PaymentStatus.PENDING;
    }

    // ================= GETTERS =================

    public int getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    // ================= PAYMENT STATUS =================

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {

        checkOrderModificationAllowed();

        if (paymentStatus == null) {
            throw new IllegalArgumentException(
                    "Payment status cannot be null."
            );
        }

        this.paymentStatus = paymentStatus;
    }

    // ================= ORDER STATUS VALIDATION =================

    /**
     * Updates order status after validating the transition.
     */
    public void setStatus(OrderStatus newStatus) {

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Order status cannot be null."
            );
        }

        if (this.status == newStatus) {
            return;
        }

        if (!isValidTransition(this.status, newStatus)) {
            throw new IllegalStateException(
                    "Invalid order status transition: "
                            + this.status + " -> " + newStatus
            );
        }

        this.status = newStatus;

        notifyObservers();
    }

    /**
     * Checks valid order status transitions.
     */
    private boolean isValidTransition(
            OrderStatus current,
            OrderStatus next) {

        switch (current) {

            case PENDING:
                return next == OrderStatus.CONFIRMED
                        || next == OrderStatus.CANCELLED;

            case CONFIRMED:
                return next == OrderStatus.PREPARING;

            case PREPARING:
                return next == OrderStatus.READY;

            case READY:
                return next == OrderStatus.OUT_FOR_DELIVERY;

            case OUT_FOR_DELIVERY:
                return next == OrderStatus.DELIVERED;

            case DELIVERED:
            case CANCELLED:
                return false;

            default:
                return false;
        }
    }

    // ================= MODIFICATION VALIDATION =================

    /**
     * Prevents modification of delivered or cancelled orders.
     */
    private void checkOrderModificationAllowed() {

        if (status == OrderStatus.DELIVERED ||
                status == OrderStatus.CANCELLED) {

            throw new IllegalStateException(
                    "Cannot modify a completed or cancelled order."
            );
        }
    }

    // ================= ORDER ITEMS =================

    /**
     * Adds an item to the order.
     */
    public void addItem(OrderItem item) {

        checkOrderModificationAllowed();

        if (item == null) {
            throw new IllegalArgumentException(
                    "Order item cannot be null."
            );
        }

        if (item.getQuantity() <= 0) {
            throw new IllegalArgumentException(
                    "Item quantity must be greater than zero."
            );
        }

        items.add(item);
    }

    /**
     * Removes an item from the order.
     */
    public boolean removeItem(OrderItem item) {

        checkOrderModificationAllowed();

        if (item == null) {
            return false;
        }

        return items.remove(item);
    }

    /**
     * Updates the quantity of an existing item.
     */
    public boolean updateItemQuantity(
            OrderItem oldItem,
            int newQuantity) {

        checkOrderModificationAllowed();

        if (oldItem == null || newQuantity <= 0) {
            throw new IllegalArgumentException(
                    "Invalid order item or quantity."
            );
        }

        int index = items.indexOf(oldItem);

        if (index == -1) {
            return false;
        }

        OrderItem updatedItem = new OrderItem(
                oldItem.getMenuItem(),
                newQuantity
        );

        items.set(index, updatedItem);

        return true;
    }

    // ================= TOTAL CALCULATIONS =================

    /**
     * Calculates the subtotal of all order items.
     */
    public double calculateTotal() {

        double total = 0.0;

        for (OrderItem item : items) {
            total += item.getSubtotal();
        }

        return total;
    }

    public double getTotalAmount() {
        return calculateTotal();
    }

    /**
     * Calculates the total quantity of ordered items.
     */
    public int getTotalQuantity() {

        int totalQuantity = 0;

        for (OrderItem item : items) {
            totalQuantity += item.getQuantity();
        }

        return totalQuantity;
    }

    // ================= DELIVERY PRICING =================

    public double getDeliveryDistance() {
        return deliveryDistance;
    }

    public void setDeliveryDistance(double deliveryDistance) {

        checkOrderModificationAllowed();

        if (!Double.isFinite(deliveryDistance)
                || deliveryDistance < 0) {

            throw new IllegalArgumentException(
                    "Invalid delivery distance."
            );
        }

        this.deliveryDistance = deliveryDistance;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(double deliveryFee) {

        checkOrderModificationAllowed();

        if (!Double.isFinite(deliveryFee)
                || deliveryFee < 0) {

            throw new IllegalArgumentException(
                    "Invalid delivery fee."
            );
        }

        this.deliveryFee = deliveryFee;
    }

    // ================= DYNAMIC PRICING =================

    public double getPricingAdjustment() {
        return pricingAdjustment;
    }

    public void setPricingAdjustment(double pricingAdjustment) {

        checkOrderModificationAllowed();

        if (!Double.isFinite(pricingAdjustment)) {
            throw new IllegalArgumentException(
                    "Invalid pricing adjustment."
            );
        }

        this.pricingAdjustment = pricingAdjustment;
    }

    public String getPricingType() {
        return pricingType;
    }

    public void setPricingType(String pricingType) {

        checkOrderModificationAllowed();

        if (pricingType == null ||
                pricingType.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Invalid pricing type."
            );
        }

        this.pricingType = pricingType;
    }

    /**
     * Calculates final order total including delivery
     * fees and pricing adjustments.
     */
    public double calculateFinalTotal() {

        return calculateTotal()
                + deliveryFee
                + pricingAdjustment;
    }

    // ================= OBSERVER PATTERN =================

    @Override
    public void addObserver(OrderObserver observer) {

        if (observer != null &&
                !observers.contains(observer)) {

            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(OrderObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {

        for (OrderObserver observer :
                new ArrayList<>(observers)) {

            observer.update(this);
        }
    }

    // ================= ORDER TYPE POLYMORPHISM =================

    /**
     * Returns the order type.
     */
    public String getOrderType() {
        return "Standard";
    }

    /**
     * Returns additional delivery fee.
     */
    public double getAdditionalDeliveryFee() {
        return 0.0;
    }

    /**
     * Validates order-specific rules.
     */
    public void validateOrderType() {
        // Standard orders follow normal delivery policies.
    }
}