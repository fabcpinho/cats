package com.example.cats

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cats.ui.viewmodel.CatsUiState
import com.example.cats.ui.viewmodel.CatsViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : AppCompatActivity() {

    private val catsViewModel: CatsViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        Log.d("CATS_TAG", "🚀 MainActivity created - Starting API test...")


        lifecycleScope.launch {
            catsViewModel.catsState.collect { state ->
                when (state) {
                    is CatsUiState.Loading -> {
                        Log.d("CATS_TAG", "⏳ Loading cats...")
                    }

                    is CatsUiState.Success -> {
                        Log.d("CATS_TAG", "🎉 UI State Success - Received ${state.cats.size} cats")
                        state.cats.forEachIndexed { index, cat ->
                            Log.d("CATS_TAG", "UI Cat $index: ${cat.id} - ${cat.url}")
                        }
                    }

                    is CatsUiState.Error -> {
                        Log.e("CATS_TAG", "💥 UI State Error: ${state.message}")
                    }
                }
            }
        }


        lifecycleScope.launch {
            kotlinx.coroutines.delay(5000)
            Log.d("CATS_TAG", "🔄 Testing refresh...")
            catsViewModel.refreshCats()
        }
    }
}