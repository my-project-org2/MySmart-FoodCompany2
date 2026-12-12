package pk1;

import java.util.ArrayList;
import java.util.List;

/**
 * يمثل طلب الطعام في نظام التوصيل الذكي.
 * يحتوي على تفاصيل العميل والمطعم والأصناف
 * وحالة الطلب وتفاصيل التسعير.
 *
 * @author Noor Shakhsher
 * @version 1.0
 */
public class Order {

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
     * يحدد حالة جديدة للطلب.
     *
     * @param status الحالة الجديدة
     */
    public void setStatus(OrderStatus status) {
        this.status = status;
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
}