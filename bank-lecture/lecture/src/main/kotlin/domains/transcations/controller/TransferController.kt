package org.example.domains.transcations.controller

import org.example.domains.transcations.model.DepositRequest
import org.example.domains.transcations.model.DepositResponse
import org.example.domains.transcations.model.TransferRequest
import org.example.domains.transcations.model.TransferResponse
import org.example.domains.transcations.service.TransactionService
import org.example.types.dto.Response
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping("/api/v1/transactional")
class TransactionalController(
    private val transactionService: TransactionService
) {

    @PostMapping("/deposit")
    fun deposit(@RequestBody(required = true) request : DepositRequest) : Response<DepositResponse> {
        return transactionService.deposit(request.toUlid, request.toAccountId, request.value)
    }

    @PostMapping("/transfer")
    fun transfer(@RequestBody(required = true) request : TransferRequest) : Response<TransferResponse> {
        return transactionService.transfer(request.fromUlid, request.fromAccountId, request.toAccountId, request.value)
    }
}