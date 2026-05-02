package org.example.consumer.repository

import common.exception.CustomException
import common.exception.ErrorCode
import org.example.config.MongoTableCollector
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.stereotype.Repository
import types.entity.TransactionHistoryDocument


@Repository
class HistoryMongoRepository(
    private val template : HashMap<String, MongoTemplate>
){

    fun saveTransactionHistory(event : TransactionHistoryDocument) {
        val template = template(MongoTableCollector.Bank)
        template.save(event)
    }

    private fun template(c : MongoTableCollector) : MongoTemplate {
        val table = template[c.table]

        table?.let {
            return it
        }

        throw CustomException(ErrorCode.FAILED_TO_FIND_MONGO_TEMPLATE)
    }

}