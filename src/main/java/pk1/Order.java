package pk1;

import java.util.ArrayList;
import java.util.List;


public class Order implements OrderSubject {

    /**
     * الحالات الممكنة للطلب.
     */
    public enum OrderStatus {
        PENDING,
        CONFIRMED,
        PREPARING,
        READY,
        OUT_FOR_DELIVERY,
        DELIVERED,
        CANCELLED
    }

    private int orderId;
    private Customer customer;
    private Restaurant restaurant;
    private List<OrderItem> items;
    private OrderStatus status;
    private String deliveryAddress;

    // Delivery Pricing
    private double deliveryDistance;
    private double deliveryFee;

    // Dynamic Pricing
    private double pricingAdjustment;
    private String pricingType = "Normal";

    // Observer Pattern
    private final List<OrderObserver> observers =
            new ArrayList<>();

    /**
     * إنشاء طلب جديد.
     *
     * @param orderId معرف الطلب
     * @param customer العميل
     * @param restaurant المطعم
     * @param deliveryAddress عنوان التوصيل
     */
    public Order(int orderId, Customer customer,
                 Restaurant restaurant, String deliveryAddress) {

        this.orderId = orderId;
        this.customer = customer;
        this.restaurant = restaurant;
        this.deliveryAddress = deliveryAddress;
        this.items = new ArrayList<>();
        this.status = OrderStatus.PENDING;
    }

    /**
     * @return معرف الطلب
     */
    public int getOrderId() {
        return orderId;
    }

    /**
     * @return العميل صاحب الطلب
     */
    public Customer getCustomer() {
        return customer;
    }

    /**
     * @return المطعم المرتبط بالطلب
     */
    public Restaurant getRestaurant() {
        return restaurant;
    }

    /**
     * @return قائمة عناصر الطلب
     */
    public List<OrderItem> getItems() {
        return items;
    }

    /**
     * @return حالة الطلب الحالية
     */
    public OrderStatus getStatus() {
        return status;
    }

    /**
     * يحدد حالة جديدة للطلب ويبلغ المراقبين
     * عند حدوث تغيير في الحالة.
     *
     * @param status الحالة الجديدة
     */
    public void setStatus(OrderStatus status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Order status cannot be null."
            );
        }

        if (this.status != status) {

            this.status = status;

            notifyObservers();
        }
    }

    /**
     * @return عنوان التوصيل
     */
    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    /**
     * يضيف عنصراً جديداً إلى الطلب.
     *
     * @param item العنصر المراد إضافته
     */
    public void addItem(OrderItem item) {
        items.add(item);
    }

    /**
     * يحسب مجموع أسعار الوجبات.
     *
     * @return مجموع أسعار الأصناف
     */
    public double calculateTotal() {

        double total = 0.0;

        for (OrderItem item : items) {
            total += item.getSubtotal();
        }

        return total;
    }

    /**
     * @return مجموع أسعار الوجبات دون التوصيل
     */
    public double getTotalAmount() {
        return calculateTotal();
    }

    // ================= DELIVERY PRICING =================

    public double getDeliveryDistance() {
        return deliveryDistance;
    }

    public void setDeliveryDistance(double deliveryDistance) {
        this.deliveryDistance = deliveryDistance;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(double deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    // ================= DYNAMIC PRICING =================

    /**
     * Returns the pricing adjustment.
     * Positive values represent surcharges.
     * Negative values represent discounts.
     */
    public double getPricingAdjustment() {
        return pricingAdjustment;
    }

    public void setPricingAdjustment(double pricingAdjustment) {
        this.pricingAdjustment = pricingAdjustment;
    }

    public String getPricingType() {
        return pricingType;
    }

    public void setPricingType(String pricingType) {
        this.pricingType = pricingType;
    }

    /**
     * Calculates the final total including delivery
     * and dynamic pricing adjustments.
     *
     * @return final order total
     */
    public double calculateFinalTotal() {

        return calculateTotal()
                + deliveryFee
                + pricingAdjustment;
    }

    // ================= OBSERVER PATTERN =================

    /**
     * Registers an observer to receive order updates.
     *
     * @param observer observer to register
     */
    @Override
    public void addObserver(OrderObserver observer) {

        if (observer != null
                && !observers.contains(observer)) {

            observers.add(observer);
        }
    }

    /**
     * Removes a registered observer.
     *
     * @param observer observer to remove
     */
    @Override
    public void removeObserver(OrderObserver observer) {

        observers.remove(observer);
    }

    /**
     * Notifies all registered observers
     * about the current order state.
     */
    @Override
    public void notifyObservers() {

        for (OrderObserver observer :
                new ArrayList<>(observers)) {

            observer.update(this);
        }
    }
    // ================= ORDER TYPE POLYMORPHISM =================

    public String getOrderType() {
        return "Standard";
    }

    public double getAdditionalDeliveryFee() {
        return 0.0;
    }

    public void validateOrderType() {
        // Standard orders follow normal delivery policies.
    }
    public int getTotalQuantity() {

        int totalQuantity = 0;

        for (OrderItem item : items) {
            totalQuantity += item.getQuantity();
        }

        return totalQuantity;
    }

}