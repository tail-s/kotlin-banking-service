package org.example.config

import common.exception.CustomException
import common.exception.ErrorCode
import org.example.consumer.handler.BankTransactionHandler
import `interface`.Handler
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.common.serialization.StringDeserializer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.annotation.EnableKafka
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory
import org.springframework.kafka.core.DefaultKafkaConsumerFactory
import org.springframework.kafka.listener.AcknowledgingMessageListener
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer
import org.springframework.kafka.listener.ContainerProperties

@EnableKafka
@Configuration
class KafkaConsumer(
    private val bankTransactionHandler: BankTransactionHandler,
    private val topicConfig : TopicConfig,
) {

    @Bean
    fun consumerConfigs() : Map<String, Any> {
        val props : MutableMap<String, Any> = HashMap()

        // 고정 값
        props[ConsumerConfig.RECONNECT_BACKOFF_MS_CONFIG] = "500" // 연결이 실패하는 경우에 대해서 재연결 시도 간격 ms
        props[ConsumerConfig.RECONNECT_BACKOFF_MAX_MS_CONFIG] = "5000" // 최디 재연결 가격 ms
        props[ConsumerConfig.RETRY_BACKOFF_MS_CONFIG]  = "500" // 실패한 요청에 대해서 재시도 가격 ms

        props[ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG] = "30000" // 컨슈머와 브로커와의 세션을 유지하는 최대 시간
        props[ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG] = "3000" // healthcheck 전송 간격

        // config value
        props[ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG] = topicConfig.info.bootstrapServers // 연결하고자 하는 서버 url
        props[ConsumerConfig.AUTO_OFFSET_RESET_CONFIG] = topicConfig.info.consumer.autoOffsetReset // 초기의 오프셋 위치를 설정하는 earliest, latest
        props[ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG] = topicConfig.info.consumer.autoCommit // auto commit
        props[ConsumerConfig.GROUP_ID_CONFIG] = topicConfig.info.consumer.groupId

        props[ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG] = StringDeserializer::class.java
        props[ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG] = StringDeserializer::class.java

        return props
    }

    @Bean(name = ["factoryHandlerMapper"])
    fun factoryHandlerMapper() : Map<String, ConcurrentMessageListenerContainer<String, Any>> {
        val containerMap = HashMap<String, ConcurrentMessageListenerContainer<String, Any>>()

        topicConfig.topics.forEach { (name, properties) ->
            if (properties.enabled) {
                var handler : Handler

                when(name) {
                    "transactions" -> handler = bankTransactionHandler
                    // 필요한 경우에 따라 핸들러 맵핑
                    else -> {
                        throw CustomException(ErrorCode.FAILED_TO_FIND_TOPIC_HANDLER)
                    }
                }

                val factory = createKafkaListenerContainerFactory(properties)
                val container = factory.createContainer(name)

                container.setupMessageListener(AcknowledgingMessageListener { record , acknowledgement ->
                    try {
                        handler.handle(record, acknowledgement)
                    } catch (e: Exception) {
                        handler.handleDLQ(record, acknowledgement)
                    }
                })

                containerMap[name] = container
            }
        }

        return containerMap
    }


    private fun createKafkaListenerContainerFactory(
        properties : TopicProperties
    ): ConcurrentKafkaListenerContainerFactory<String, Any> {
        val config = consumerConfigs().toMutableMap()
        config[ConsumerConfig.MAX_POLL_RECORDS_CONFIG] = properties.maxPollRecords

        val factory = ConcurrentKafkaListenerContainerFactory<String, Any>()

        factory.consumerFactory = DefaultKafkaConsumerFactory<String, Any>(config)
        factory.containerProperties.ackMode = ContainerProperties.AckMode.MANUAL
        factory.containerProperties.pollTimeout = properties.pollingInterval

        return factory
    }
}