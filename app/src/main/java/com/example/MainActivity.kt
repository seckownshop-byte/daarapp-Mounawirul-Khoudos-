package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.data.DaaraDatabase
import com.example.data.DaaraRepository
import com.example.ui.DaaraAppUI
import com.example.ui.DaaraViewModel
import com.example.ui.DaaraViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private lateinit var database: DaaraDatabase
    private lateinit var repository: DaaraRepository
    private lateinit var viewModel: DaaraViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. Initialize SQLite Room Database
        database = Room.databaseBuilder(
            applicationContext,
            DaaraDatabase::class.java,
            "daara_mounawirul_sudur_registry.db"
        )
        .fallbackToDestructiveMigration()
        .build()

        // 2. Initialize Repository
        repository = DaaraRepository(database.daaraDao())

        // 3. Initialize ViewModel via factory
        val factory = DaaraViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[DaaraViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    DaaraAppUI(viewModel = viewModel)
                }
            }
        }
    }
}

