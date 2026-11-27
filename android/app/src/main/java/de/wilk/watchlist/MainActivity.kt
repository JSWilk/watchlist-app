package de.wilk.watchlist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import de.wilk.watchlist.data.UserSession
import de.wilk.watchlist.ui.navigation.WatchlistNavGraph
import de.wilk.watchlist.ui.theme.WatchlistTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UserSession.init(this)
        enableEdgeToEdge()
        setContent {
            WatchlistTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    WatchlistNavGraph()
                }
            }
        }
    }
}
