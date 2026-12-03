package com.iscroat.vitae

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iscroat.vitae.ui.VitaeNavGraph
import com.iscroat.vitae.ui.theme.VitaeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as VitaeApp).container
        setContent {
            val settings by container.settingsStore.settings.collectAsStateWithLifecycle()
            VitaeTheme(settings = settings) {
                VitaeNavGraph()
            }
        }
    }
}
