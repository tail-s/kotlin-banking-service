package org.example.consumer.handler

import org.example.common.cache.RedisClient
import org.example.common.cache.RedisKeyProvider
import org.example.common.json.JsonUtil
import org.example.consumer.repository.HistoryMongoRepository
import `interface`.Handler
import kotlinx.serialization.builtins.ListSerializer
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.kafka.support.Acknowledgment
import org.springframework.stereotype.Component
import types.dto.History
import types.message.TransactionMessage

@Component
class BankTransactionHandler(
    private val logger : Logger = LoggerFactory.getLogger(BankTransactionHandler::class.java),
    private val historyMongoRepository: HistoryMongoRepository,
    private val redisClient: RedisClient
) : Handler {

    override fun handle(record: ConsumerRecord<String, Any>, acknowledgment: Acknowledgment?) {
        acknowledgment?.let { it

            val rawMessage = record.value()
            logger.info("Received message: {}", rawMessage)

            try {
                val messageString = when (rawMessage) {
                    is String -> rawMessage
                    else -> rawMessage.toString()
                }

                val data = JsonUtil.decodeFromJson(messageString, TransactionMessage.serializer())

                val entity = data.toEntity()
                historyMongoRepository.saveTransactionHistory(entity)

                handlerRedisData(data.fromUlid, data.toDTO())
                handlerRedisData(data.toUlid, data.toDTO())


                it.acknowledge()

                logger.info("message processed: {}", rawMessage)
            } catch (e : Exception) {
                logger.error("Error processing message: {}", rawMessage, e)
            }
        }
    }


    fun handlerRedisData(ulid : String, dto : History) {
        val cacheKey = RedisKeyProvider.historyCacheKey(ulid)
        val cachedValue = redisClient.get(cacheKey)

        if (cachedValue != null) {
            val cachedData : List<History> = JsonUtil.decodeFromJson(cachedValue, ListSerializer(History.serializer()))

            val updatedHistoryList = if (cachedData.size >= 30) {
                val mutableList = cachedData.toMutableList()
                mutableList.removeAt(mutableList.size - 1)
                mutableList.add(0, dto)
                mutableList
            } else {
                val mutableList = cachedData.toMutableList()
                mutableList.add(0, dto)
                mutableList
            }

            val updatedData = JsonUtil.encodeToJson(updatedHistoryList, ListSerializer(History.serializer()))

            redisClient.set(cacheKey, updatedData)

        }
    }

    override fun handleDLQ(record: ConsumerRecord<String, Any>, acknowledgment: Acknowledgment?) {
        TODO("Not yet implemented")
    }
}