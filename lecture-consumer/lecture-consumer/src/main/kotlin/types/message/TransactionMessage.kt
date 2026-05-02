package types.message

import org.example.common.json.BigDecimalSerializer
import org.example.common.json.LocalDateTimeSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import types.dto.History
import types.entity.TransactionHistoryDocument
import java.math.BigDecimal
import java.time.LocalDateTime

@Serializable
data class TransactionMessage(
    @SerialName("fromUlid")
    val fromUlid: String,
    @SerialName("fromName")
    val fromName: String,
    @SerialName("fromAccountID")
    val fromAccountID: String,

    @SerialName("toUlid")
    val toUlid: String,
    @SerialName("toName")
    val toName: String,
    @SerialName("toAccountID")
    val toAccountID: String,

    @SerialName("value")
    @Serializable(with = BigDecimalSerializer::class)
    val value: BigDecimal,

    @SerialName("time")
    @Serializable(with = LocalDateTimeSerializer::class)
    var time: LocalDateTime = LocalDateTime.now()
) {
    fun toEntity()  : TransactionHistoryDocument{
        return TransactionHistoryDocument(
            fromUlid = fromUlid,
            toUlid = toUlid,
            value = value,
            time = time
        )
    }

    fun toDTO() : History {
        return History(
            fromUlid = fromUlid,
            fromUser = fromName,
            toUlid = toUlid,
            toUser = toName,
            value = value,
            time = time
        )
    }
}