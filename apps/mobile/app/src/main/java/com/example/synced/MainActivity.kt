package com.example.synced

import android.content.BroadcastReceiver
import android.content.Context
import android.net.wifi.p2p.WifiP2pManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.synced.core.theme.SyncedTheme

class MainActivity : ComponentActivity() {

    val manager: WifiP2pManager? by lazy(LazyThreadSafetyMode.NONE){
            getSystemService(Context.WIFI_P2P_SERVICE) as WifiP2pManager?
        }

    var channel: WifiP2pManager.Channel ?= null
    var reciever: BroadcastReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        channel = manager?.initialize(this, mainLooper, null)
//        channel?.also { channel ->
//            reciever = WiFiDirectBroadCast
//        }

        enableEdgeToEdge()
        setContent {
            SyncedTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    SyncedTheme {
        Greeting("Android")
    }
}