package pt.unl.fct.iadi.orderprocessingplatform

import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import pt.unl.fct.iadi.orderprocessingplatform.domain.Order
import pt.unl.fct.iadi.orderprocessingplatform.domain.PaymentRequest
import pt.unl.fct.iadi.orderprocessingplatform.payment.PaymentGateway
import pt.unl.fct.iadi.orderprocessingplatform.pricing.PriceCalculator
import java.math.BigDecimal
import java.math.RoundingMode

@Component
class OrderProcessor(
    private val priceCalculator: PriceCalculator,
    private val paymentGateway: PaymentGateway
) : CommandLineRunner {

    override fun run(vararg args: String?) {
        val order = Order(
            id = "ORD-2026-001",
            userId = "user123",
            items = listOf(
                Order.OrderItem(productId = "LAPTOP-001", quantity = 2, price = 999.99),
                Order.OrderItem(productId = "MOUSE-042", quantity = 3, price = 29.99),
                Order.OrderItem(productId = "KEYBOARD-123", quantity = 1, price = 149.99)
            )
        )

        processOrder(order).forEach { println(it) }
    }

    fun processOrder(order: Order): List<String> {
        val total = priceCalculator.calculateTotalPrice(order)
        val roundedTotal = BigDecimal(total).setScale(2, RoundingMode.HALF_UP).toDouble()

        val paymentRequest = PaymentRequest(orderId = order.id, amount = roundedTotal)
        val receipt = paymentGateway.processPayment(paymentRequest)

        val lines = mutableListOf<String>()
        lines += "Order ID: ${order.id}"
        lines += "User ID: ${order.userId}"
        lines += "Created at: ${order.createdAt}"
        lines += ""
        lines += "Items:"
        order.items.forEach { item ->
            val itemTotal = BigDecimal(item.quantity * item.price).setScale(2, RoundingMode.HALF_UP).toDouble()
            lines += "  - ${item.productId}: ${item.quantity} x \$${"%.2f".format(item.price)} = \$${"%.2f".format(itemTotal)}"
        }
        lines += ""
        lines += "Total Price: \$${"%.2f".format(roundedTotal)}"
        lines += "Calculator Used: ${priceCalculator::class.simpleName}"
        lines += ""
        lines += "Payment Status: ${receipt.status}"

        val gateway = receipt.metadata["gateway"]?.toString()
        if (gateway != null) lines += "Payment Gateway: $gateway"

        val transactionId = receipt.metadata["transactionId"]?.toString()
        if (transactionId != null) lines += "Transaction ID: $transactionId"

        val reason = receipt.metadata["reason"]?.toString()
        if (reason != null) lines += "Reason: $reason"

        lines += ""
        lines += "=== Processing Complete ==="
        return lines
    }
}