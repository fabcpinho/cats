package com.example.cats.utils

import java.util.UUID

object SubIdProvider {
    private val subId: String = "fp_cats_app" + UUID.randomUUID().toString()
    fun getSubId(): String = subId
}


