package com.example.cats

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.cats.di.appModule
import com.example.cats.featureflags.FeatureFlags
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import java.io.File

class MyApplication : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@MyApplication)
            modules(appModule)
        }
    }

    override fun newImageLoader(): ImageLoader {
        if (!FeatureFlags.optimizedImageLoader) {
            return ImageLoader.Builder(this).build()
        }
        return ImageLoader.Builder(this)
            .memoryCache(
                MemoryCache.Builder(this)
                    .maxSizePercent(0.12)
                    .build()
            )
            .diskCache(
                DiskCache.Builder()
                    .directory(File(cacheDir, "image_cache"))
                    .maxSizePercent(0.02)
                    .build()
            )
            .allowRgb565(true)
            .allowHardware(true)
            .respectCacheHeaders(true)
            .crossfade(true)
            .build()
    }
}
