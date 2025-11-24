package com.example.videosdkimp.ui.main.join

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.videosdkimp.ui.components.MyButton
import com.example.videosdkimp.ui.components.MyInputField
import com.example.videosdkimp.ui.videoCall.NetworkManager
import com.example.videosdkimp.ui.videoCall.admin.AdminVideoCallActivity
import com.example.videosdkimp.ui.videoCall.server.ServerVideoCallActivity
import com.example.videosdkimp.utils.Const


@Composable
fun StartJoinCallScreen() {
    var roomId by rememberSaveable {
        mutableStateOf("")
    }
    val context = LocalContext.current as Activity
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        MyInputField(
            roomId,
            onValueChange = { roomId = it },
            placeholder = "Enter Room ID"
        )

        Spacer(Modifier.height(60.dp))

        Row(modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly) {
            MyButton(text = "Start Call") {
                NetworkManager.createMeetingId(Const.VIDEO_SDK_TOKEN) { meetingId ->
                    val intent = Intent(context, AdminVideoCallActivity::class.java)
                    intent.putExtra(Const.ROOM_ID, meetingId)
                    context.startActivity(intent)
                }
            }

            MyButton(text = "Join Call",
                enabled = roomId.isNotEmpty()) {
                val intent = Intent(context, AdminVideoCallActivity::class.java)
                intent.putExtra(Const.ROOM_ID, roomId)
                context.startActivity(intent)
            }
        }

    }
}

@Preview
@Composable
fun StartJoinCallScreenPreview() {
    StartJoinCallScreen()
}