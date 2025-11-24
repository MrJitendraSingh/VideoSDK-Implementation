package com.example.videosdkimp.ui.main.permissions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RequestMultiplePermissions(
    permissions: List<String>,
    onGranted: () -> Unit = {},
    onDenied: () -> Unit = {}
) {
    val multiplePermissionsState = rememberMultiplePermissionsState(permissions)

    LaunchedEffect(Unit) {
        multiplePermissionsState.launchMultiplePermissionRequest()
    }

    when {
        multiplePermissionsState.allPermissionsGranted -> {
            onGranted()
        }

        multiplePermissionsState.shouldShowRationale -> {
            onDenied()
        }

        else -> {
            // First time or permanently denied.
            onDenied()
        }
    }
}
