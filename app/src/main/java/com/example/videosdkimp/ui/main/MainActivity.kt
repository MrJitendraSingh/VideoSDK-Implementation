package com.example.videosdkimp.ui.main

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.videosdkimp.ui.main.join.StartJoinCallScreen
import com.example.videosdkimp.ui.main.permissions.PermissionScreen
import com.example.videosdkimp.ui.theme.VideoSdkImpTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VideoSdkImpTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MyApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}


@Composable
fun MyApp(modifier: Modifier){
    var permissions by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxSize()
    ) {
        if (!permissions){
            PermissionScreen {
                permissions = true
            }
        } else {
            StartJoinCallScreen()
        }

    }
}


@Preview(showBackground = true)
@Composable
fun MyAppPreview() {
    VideoSdkImpTheme {
        MyApp(Modifier)
    }
}