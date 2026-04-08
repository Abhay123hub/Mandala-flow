package com.rebuildingminds.mandalaflow

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rebuildingminds.mandalaflow.ui.navigation.MandalaFlowApp
import com.rebuildingminds.mandalaflow.ui.theme.MandalaFlowTheme

/**
 * Entry point for the Mandala Flow game.
 *
 * To launch from another activity in the Rebuilding Minds app:
 * ```
 * MandalaFlowActivity.start(context)
 * ```
 */
class MandalaFlowActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MandalaFlowTheme {
                MandalaFlowApp()
            }
        }
    }

    companion object {
        /**
         * Launch MandalaFlowActivity from any Context.
         * Use this from the main Rebuilding Minds app to open the game.
         */
        fun start(context: Context) {
            context.startActivity(Intent(context, MandalaFlowActivity::class.java))
        }
    }
}
