package pk1.ServiceLayer;

import pk1.DomainLayer.Order;

/**
 * Handles cash payments for customer orders.
 */
public class PaymentService {

    /**
     * Processes a cash payment and records its status.
     *
     * @param order the order being paid
     * @param amountPaid the amount received from the customer
     * @return true if payment succeeds, false otherwise
     */
    public boolean processCashPayment(
            Order order,
            double amountPaid) {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null."
            );
        }

        // Prevent duplicate payments.
        if (order.getPaymentStatus() == Order.PaymentStatus.PAID) {
            return false;
        }

        // Only pending orders can be paid.
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            return false;
        }

        // Validate the received amount.
        if (!Double.isFinite(amountPaid) || amountPaid < 0) {
            order.setPaymentStatus(Order.PaymentStatus.FAILED);
            return false;
        }

        // Calculate the complete order price.
        double totalDue = order.calculateFinalTotal();

        if (!Double.isFinite(totalDue) || totalDue <= 0) {
            order.setPaymentStatus(Order.PaymentStatus.FAILED);
            return false;
        }

        // Reject insufficient payments.
        if (amountPaid < totalDue) {
            order.setPaymentStatus(Order.PaymentStatus.FAILED);
            return false;
        }

        // Record successful payment.
        order.setPaymentStatus(Order.PaymentStatus.PAID);

        // Confirm the order after successful payment.
        order.setStatus(Order.OrderStatus.CONFIRMED);

        return true;
    }
}