package pt.unl.fct.iadi.orderprocessingplatform.domain

import java.util.Collections.emptyMap

data class Receipt(
    val orderId: String,
    val status: ReceiptStatus,
    val metadata: Map<String, Any> = emptyMap()
)