// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import ch.collanasolutions.bavtrainaudit.ui.navigation.CustomAppBar
import ch.collanasolutions.bavtrainaudit.ui.navigation.TrainAuditNavigation
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            BAVTrainAuditTheme {
                    TrainAuditNavigation(
                        onExitApp = { finish() }
                    )
            }
        }
    }
}
