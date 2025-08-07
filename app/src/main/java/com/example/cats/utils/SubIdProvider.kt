package com.example.cats.utils

import java.util.UUID

object SubIdProvider {
    private val subId: String = "cats_" + UUID.randomUUID().toString()
    fun getSubId(): String = subId
}


