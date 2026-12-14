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

    /**
     * Represents the stages of the order lifecycle.
     */
    public enum OrderStatus {
        /** Awaiting confirmation. */
        PENDING,
        /** Confirmed for processing. */
        CONFIRMED,
        /** Being prepared. */
        PREPARING,
        /** Ready for delivery. */
        READY,
        /** On the way to the customer. */
        OUT_FOR_DELIVERY,
        /** Successfully delivered. */
        DELIVERED,
        /** Cancelled before confirmation. */
        CANCELLED
    }

    // ================= PAYMENT STATUS =================

    /**
     * Represents the payment state of an order.
     */
    public enum PaymentStatus {
        /** Awaiting payment. */
        PENDING,
        /** Payment completed. */
        PAID,
        /** Payment failed. */
        FAILED
    }

    // ================= FIELDS =================

    /**
     * The identifier of this order.
     */
    private final int orderId;
    /**
     * The customer who placed the order.
     */
    private final Customer customer;
    /**
     * The restaurant responsible for preparing the order.
     */
    private final Restaurant restaurant;

    /**
     * The items included in this order.
     */
    private final List<OrderItem> items;

    /**
     * The current lifecycle status.
     */
    private OrderStatus status;
    /**
     * The current payment status.
     */
    private PaymentStatus paymentStatus;

    /**
     * The trimmed destination address.
     */
    private final String deliveryAddress;

    // Delivery pricing
    /**
     * The delivery distance used for pricing.
     */
    private double deliveryDistance;
    /**
     * The delivery charge.
     */
    private double deliveryFee;

    // Dynamic pricing
    /**
     * The signed adjustment applied to the subtotal.
     */
    private double pricingAdjustment;
    /**
     * The selected pricing type, initially Normal.
     */
    private String pricingType = "Normal";

    // Observer Pattern
    /**
     * The registered observers notified of status changes.
     */
    private final List<OrderObserver> observers =
            new ArrayList<>();

    // ================= CONSTRUCTOR =================

    /**
     * Creates an empty order with pending order and payment statuses.
     * @param orderId the order identifier
     * @param customer the customer placing the order
     * @param restaurant the restaurant preparing the order
     * @param deliveryAddress the destination address
     * @throws IllegalArgumentException if the customer or restaurant is null, or the address is null or blank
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

    /**
     * Returns the order identifier.
     * @return the order identifier
     */
    public int getOrderId() {
        return orderId;
    }

    /**
     * Returns the customer placing the order.
     * @return the customer placing the order
     */
    public Customer getCustomer() {
        return customer;
    }

    /**
     * Returns the restaurant preparing the order.
     * @return the restaurant preparing the order
     */
    public Restaurant getRestaurant() {
        return restaurant;
    }

    /**
     * Returns an unmodifiable view of the order items.
     * @return an unmodifiable view of the order items
     */
    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Returns the current order status.
     * @return the current order status
     */
    public OrderStatus getStatus() {
        return status;
    }

    /**
     * Returns the delivery address.
     * @return the delivery address
     */
    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    // ================= PAYMENT STATUS =================

    /**
     * Returns the current payment status.
     * @return the current payment status
     */
    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    /**
     * Updates the payment status.
     * @param paymentStatus the new payment status
     * @throws IllegalArgumentException if the payment status is null
     * @throws IllegalStateException if the order is delivered or cancelled
     */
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
     * Validates and applies a status transition, then notifies observers. An unchanged status is ignored.
     * @param newStatus the requested status
     * @throws IllegalArgumentException if the status is null
     * @throws IllegalStateException if the transition is invalid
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
     * Determines whether the requested lifecycle transition is permitted.
     * @param current the current status
     * @param next the requested status
     * @return true if the transition is permitted; false otherwise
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
     * Checks whether the order may be modified.
     * @throws IllegalStateException if the order is delivered or cancelled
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
     * Adds a valid item to the order.
     * @param item the item to add
     * @throws IllegalArgumentException if the item is null or its quantity is not positive
     * @throws IllegalStateException if the order is delivered or cancelled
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
     * @param item the item to remove
     * @return true if the item was removed; false otherwise, including null input
     * @throws IllegalStateException if the order is delivered or cancelled
     */
    public boolean removeItem(OrderItem item) {

        checkOrderModificationAllowed();

        if (item == null) {
            return false;
        }

        return items.remove(item);
    }

    /**
     * Replaces an existing item with an item of the requested quantity.
     * @param oldItem the existing item
     * @param newQuantity the new positive quantity
     * @return true if the item was updated; false if it was not found
     * @throws IllegalArgumentException if the item is null or the quantity is not positive
     * @throws IllegalStateException if the order is delivered or cancelled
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
     * Returns the sum of item subtotals, excluding delivery and pricing adjustments.
     * @return the sum of item subtotals, excluding delivery and pricing adjustments
     */
    public double calculateTotal() {

        double total = 0.0;

        for (OrderItem item : items) {
            total += item.getSubtotal();
        }

        return total;
    }

    /**
     * Returns the item subtotal returned by calculateTotal().
     * @return the item subtotal returned by calculateTotal()
     */
    public double getTotalAmount() {
        return calculateTotal();
    }

    /**
     * Returns the sum of all item quantities.
     * @return the sum of all item quantities
     */
    public int getTotalQuantity() {

        int totalQuantity = 0;

        for (OrderItem item : items) {
            totalQuantity += item.getQuantity();
        }

        return totalQuantity;
    }

    // ================= DELIVERY PRICING =================

    /**
     * Returns the delivery distance.
     * @return the delivery distance
     */
    public double getDeliveryDistance() {
        return deliveryDistance;
    }

    /**
     * Updates the delivery distance.
     * @param deliveryDistance the new delivery distance
     * @throws IllegalArgumentException if the distance is negative or not finite
     * @throws IllegalStateException if the order is delivered or cancelled
     */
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

    /**
     * Returns the delivery fee.
     * @return the delivery fee
     */
    public double getDeliveryFee() {
        return deliveryFee;
    }

    /**
     * Updates the delivery fee.
     * @param deliveryFee the new delivery fee
     * @throws IllegalArgumentException if the fee is negative or not finite
     * @throws IllegalStateException if the order is delivered or cancelled
     */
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

    /**
     * Returns the signed pricing adjustment.
     * @return the signed pricing adjustment
     */
    public double getPricingAdjustment() {
        return pricingAdjustment;
    }

    /**
     * Updates the pricing adjustment.
     * @param pricingAdjustment the new pricing adjustment
     * @throws IllegalArgumentException if the adjustment is not finite
     * @throws IllegalStateException if the order is delivered or cancelled
     */
    public void setPricingAdjustment(double pricingAdjustment) {

        checkOrderModificationAllowed();

        if (!Double.isFinite(pricingAdjustment)) {
            throw new IllegalArgumentException(
                    "Invalid pricing adjustment."
            );
        }

        this.pricingAdjustment = pricingAdjustment;
    }

    /**
     * Returns the pricing type.
     * @return the pricing type
     */
    public String getPricingType() {
        return pricingType;
    }

    /**
     * Updates the pricing type.
     * @param pricingType the new pricing type
     * @throws IllegalArgumentException if the type is null or blank
     * @throws IllegalStateException if the order is delivered or cancelled
     */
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
     * Returns the subtotal plus delivery fee and pricing adjustment.
     * @return the subtotal plus delivery fee and pricing adjustment
     */
    public double calculateFinalTotal() {

        return calculateTotal()
                + deliveryFee
                + pricingAdjustment;
    }

    // ================= OBSERVER PATTERN =================

    /**
     * Registers an observer if it is non-null and not already registered.
     * @param observer the observer to register
     */
    @Override
    public void addObserver(OrderObserver observer) {

        if (observer != null &&
                !observers.contains(observer)) {

            observers.add(observer);
        }
    }

    /**
     * Unregisters the specified observer if present.
     * @param observer the observer to remove
     */
    @Override
    public void removeObserver(OrderObserver observer) {
        observers.remove(observer);
    }

    /**
     * Notifies registered observers using a snapshot of the observer list.
     */
    @Override
    public void notifyObservers() {

        for (OrderObserver observer :
                new ArrayList<>(observers)) {

            observer.update(this);
        }
    }

    // ================= ORDER TYPE POLYMORPHISM =================

    /**
     * Returns the string Standard for the base order implementation.
     * @return the string Standard for the base order implementation
     */
    public String getOrderType() {
        return "Standard";
    }

    /**
     * Returns zero for the base order implementation.
     * @return zero for the base order implementation
     */
    public double getAdditionalDeliveryFee() {
        return 0.0;
    }

    /**
     * Validates order-specific rules. The base implementation imposes no additional rules.
     */
    public void validateOrderType() {
        // Standard orders follow normal delivery policies.
    }
}
