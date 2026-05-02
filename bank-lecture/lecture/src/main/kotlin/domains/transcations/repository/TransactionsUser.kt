package org.example.domains.transcations.repository

import org.example.types.entity.User
import org.springframework.data.jpa.repository.JpaRepository

interface TransactionsUser : JpaRepository<User, String> {
    fun findByUlid(uuid: String): User
}