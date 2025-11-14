package ch.collanasolutions.bavtrainaudit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import ch.collanasolutions.bavtrainaudit.ui.navigation.TrainAuditNavigation
import ch.collanasolutions.bavtrainaudit.ui.theme.BAVTrainAuditTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            BAVTrainAuditTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TrainAuditNavigation(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
