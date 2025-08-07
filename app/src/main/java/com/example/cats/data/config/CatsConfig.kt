package com.example.cats.data.config

import com.example.cats.BuildConfig

object CatsConfig {
    const val BASE_URL = BuildConfig.CAT_API_BASE_URL
    const val API_KEY = BuildConfig.CAT_API_KEY
    const val DEFAULT_LIMIT = 20
    const val DEFAULT_SIZE = "med"
    const val DEFAULT_MIME_TYPE = "jpg"
    const val DEFAULT_FORMAT = "json"
    const val DEFAULT_ORDER = "ASC"
}
