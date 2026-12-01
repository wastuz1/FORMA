package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.repository.HabitTrackerRepository
import com.example.notifications.FormaNotificationHelper
import com.example.ui.KalaApp
import com.example.ui.KalaViewModel
import com.example.widgets.WidgetGlassPalettes

class MainActivity : ComponentActivity() {
    private var quickAddRequestSeq by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        FormaNotificationHelper.ensureChannel(this)
        handleWidgetIntent(intent)
        setContent {
            val viewModel: KalaViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        KalaViewModel(HabitTrackerRepository(app))
                    }
                }
            )
            KalaApp(
                viewModel = viewModel,
                quickAddRequestSeq = quickAddRequestSeq,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleWidgetIntent(intent)
    }

    private fun handleWidgetIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(WidgetGlassPalettes.EXTRA_QUICK_ADD_TODO, false) == true) {
            intent.removeExtra(WidgetGlassPalettes.EXTRA_QUICK_ADD_TODO)
            quickAddRequestSeq++
        }
    }
}
