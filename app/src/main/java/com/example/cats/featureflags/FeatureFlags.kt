package com.example.cats.featureflags

object FeatureFlags {
    /**
     * Implementing this feature allows us to optimize the image loading process in runtime, if needed.
     * Of course in a real world we would link this flag to a remote feature flag service.
     */
    @Volatile
    var optimizedImageLoader: Boolean = true
}


