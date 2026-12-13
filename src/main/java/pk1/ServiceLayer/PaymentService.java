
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

        if (!Double.isFinite(amountPaid) || amountPaid < 0) {
            order.setPaymentStatus(Order.PaymentStatus.FAILED);
            return false;
        }

        if (order.getStatus() != Order.OrderStatus.PENDING) {
            order.setPaymentStatus(Order.PaymentStatus.FAILED);
            return false;
        }

        double totalDue = order.calculateFinalTotal();

        if (!Double.isFinite(totalDue) || totalDue <= 0) {
            order.setPaymentStatus(Order.PaymentStatus.FAILED);
            return false;
        }

        if (amountPaid >= totalDue) {

            order.setPaymentStatus(Order.PaymentStatus.PAID);

            // Confirm the order after successful payment.
            order.setStatus(Order.OrderStatus.CONFIRMED);

            return true;
        }

        order.setPaymentStatus(Order.PaymentStatus.FAILED);
        return false;
    }
}
