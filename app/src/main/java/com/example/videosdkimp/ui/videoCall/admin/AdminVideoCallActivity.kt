package com.example.videosdkimp.ui.videoCall.admin

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.videosdkimp.R
import com.example.videosdkimp.ui.components.LabelIconButton
import com.example.videosdkimp.ui.components.MyButton
import com.example.videosdkimp.ui.theme.VideoSdkImpTheme
import com.example.videosdkimp.ui.videoCall.admin.intent.AdminUiIntent
import com.example.videosdkimp.ui.videoCall.admin.state.AdminUiState
import com.example.videosdkimp.utils.Const
import live.videosdk.rtc.android.Participant
import live.videosdk.rtc.android.Stream
import live.videosdk.rtc.android.VideoView
import live.videosdk.rtc.android.listeners.ParticipantEventListener
import org.webrtc.VideoTrack

class AdminVideoCallActivity : ComponentActivity() {

    private val viewModel: AdminVideoCallViewModel by viewModels()
    var roomId: String ?= null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intent.getStringExtra(Const.ROOM_ID)?.let {
            roomId = it
        }

        enableEdgeToEdge()
        setContent {
            VideoSdkImpTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AdminVideoCallScreen(
                        modifier = Modifier.padding(innerPadding),
                        viewModel = viewModel,
                        meetingId = roomId!!,
                        context = this,
                        onIntent = {viewModel.onIntent(it)}
                    )
                }
            }
        }
    }
}


@Composable
fun AdminVideoCallScreen(
    modifier: Modifier,
    viewModel: AdminVideoCallViewModel,
    meetingId: String,
    context: Context,
    onIntent: (AdminUiIntent) -> Unit) {

    val adminUiState = viewModel.adminUiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.initMeeting(context, Const.VIDEO_SDK_TOKEN, meetingId)
    }
    Box(modifier = modifier.fillMaxSize()) {
        adminUiState.value.participants.forEachIndexed { index, participant ->
            if (index == 0){
                ParticipantVideoView(
                    participant = participant,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                ParticipantVideoView(
                    participant = participant,
                    modifier = Modifier.height(200.dp)
                        .width(140.dp)
                        .align(Alignment.BottomEnd)
                )
            }

        }

        Header(meetingId)
        ControlButtons(modifier = Modifier.align(Alignment.BottomCenter), adminUiState.value) { onIntent(it) }
    }
}
@Composable
fun Header(meetingId: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        contentAlignment = Alignment.TopStart
    ) {
        Row {
            Text("MeetingID: ", fontSize = 28.sp)
            Text(meetingId, fontSize = 25.sp)
        }
    }
}




@Composable
fun ControlButtons(modifier: Modifier, adminUiState: AdminUiState, onIntent: (AdminUiIntent) -> Unit) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LabelIconButton(
            if(adminUiState.isAudioMuted) R.drawable.ic_mic_on_icon else R.drawable.ic_mic_off_icon,
            "Mic",
            onClick = { onIntent(AdminUiIntent.AudioMuted) })
        LabelIconButton(
            if(adminUiState.isVideoMuted) R.drawable.ic_video_camera_on_icon else R.drawable.ic_video_camera_off_icon,
            "Cam",
            onClick = { onIntent(AdminUiIntent.VideoMuted) })
        LabelIconButton(
            R.drawable.ic_exit_to_icon,
            "Exit",
            onClick = { onIntent(AdminUiIntent.LeaveMeeting) }
        )
    }
}

@Preview
@Composable
fun ControlButtonPreview(){
    ControlButtons(Modifier, AdminUiState()) { }
}

@Composable
fun ParticipantVideoView(
    modifier: Modifier,
    participant: Participant
) {
    var isVideoEnabled by remember { mutableStateOf(false) }

    LaunchedEffect(participant) {
        isVideoEnabled = participant.streams.any { (_, stream) ->
            stream.kind.equals("video", ignoreCase = true) && stream.track != null
        }
    }
    Box(
        modifier = modifier
            .background(if (isVideoEnabled) Color.DarkGray else Color.Gray)
    ) {
        AndroidView(
            factory = { context ->
                VideoView(context).apply {
                    for ((_, stream) in participant.streams) {
                        if (stream.kind.equals("video", ignoreCase = true)) {
                            val videoTrack = stream.track as VideoTrack
                            addTrack(videoTrack)
                            isVideoEnabled = true
                        }
                    }
                }
            },
            update = { videoView ->
                participant.addEventListener(object : ParticipantEventListener() {
                    override fun onStreamEnabled(stream: Stream) {
                        if (stream.kind.equals("video", ignoreCase = true)) {
                            val videoTrack = stream.track as VideoTrack
                            videoView.addTrack(videoTrack)
                            isVideoEnabled = true
                        }
                    }

                    override fun onStreamDisabled(stream: Stream) {
                        if (stream.kind.equals("video", ignoreCase = true)) {
                            videoView.removeTrack()
                            isVideoEnabled = false
                        }
                    }
                })
            },
            onRelease = { videoView ->
                videoView.releaseSurfaceViewRenderer()
            },
            modifier = Modifier.fillMaxSize()
        )

        if (!isVideoEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.DarkGray),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Camera Off",
                    color = Color.White
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0x99000000))
                .padding(4.dp)
        ) {
            Text(
                text = participant.displayName,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}
@Composable
fun ParticipantsGrid(
    participants: List<Participant>,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        items(participants.size) { index ->
//            ParticipantVideoView(
//                participant = participants[index],
//            )
        }
    }
}
