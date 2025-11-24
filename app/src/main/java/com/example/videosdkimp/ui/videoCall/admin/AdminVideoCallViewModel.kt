package com.example.videosdkimp.ui.videoCall.admin

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import com.example.videosdkimp.ui.videoCall.admin.intent.AdminUiIntent
import com.example.videosdkimp.ui.videoCall.admin.state.AdminUiState
import com.example.videosdkimp.utils.Const
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import live.videosdk.rtc.android.Meeting
import live.videosdk.rtc.android.Participant
import live.videosdk.rtc.android.VideoSDK
import live.videosdk.rtc.android.listeners.MeetingEventListener


class AdminVideoCallViewModel : ViewModel() {



    private var _adminUiState = MutableStateFlow(AdminUiState())
    var adminUiState = _adminUiState.asStateFlow()



    fun onIntent(intent: AdminUiIntent) {
        when(intent){
            is AdminUiIntent.JoinMeeting -> {
                initMeeting(intent.context, Const.VIDEO_SDK_TOKEN, intent.roomId)
                _adminUiState.value = _adminUiState.value.copy(
                    loading = true
                )
            }
            AdminUiIntent.AudioMuted -> { toggleMic() }
            AdminUiIntent.VideoMuted -> { toggleWebcam() }
            AdminUiIntent.Screenshot -> {

            }
            AdminUiIntent.LeaveMeeting -> {
                _adminUiState.value = _adminUiState.value.copy(
                    isMeetingLeft = true
                )
                leaveMeeting()
            }
        }
    }




    private var meeting: Meeting? = null
    val participants = mutableStateListOf<Participant>()

    //used in MeetingScreen to handle navigation


    fun initMeeting(context: Context, token: String, meetingId: String ) {
        VideoSDK.config(token)
        if(meeting==null){
            meeting = VideoSDK.initMeeting(
                context, meetingId, "John Doe",
                adminUiState.value.isAudioMuted, adminUiState.value.isVideoMuted, null, null, true, null, null)
        }
        meeting!!.addEventListener(meetingEventListener)
        meeting!!.join()
    }

    private val meetingEventListener: MeetingEventListener = object : MeetingEventListener() {
        override fun onMeetingJoined() {
            Log.d("#meeting", "onMeetingJoined()")
            meeting?.let {
                val updatedList = _adminUiState.value.participants.toMutableList()
                updatedList.add(it.localParticipant)
                _adminUiState.value = _adminUiState.value.copy(
                    participants = updatedList
                )
            }
        }
        override fun onMeetingLeft() {
            Log.d("#meeting", "onMeetingLeft()")
            meeting = null
            _adminUiState.value = _adminUiState.value.copy(
                isMeetingLeft = true
            )
        }

        override fun onParticipantJoined(participant: Participant) {
            val updatedList = _adminUiState.value.participants.toMutableList()
            updatedList.add(participant)
            _adminUiState.value = _adminUiState.value.copy(
                participants = updatedList
            )
        }

        override fun onParticipantLeft(participant: Participant) {
            val updatedList = _adminUiState.value.participants.toMutableList()
            updatedList.remove(participant)
            _adminUiState.value = _adminUiState.value.copy(
                participants = updatedList
            )
        }
    }

    fun toggleMic() {
        if (adminUiState.value.isAudioMuted) {
            meeting?.muteMic()
        } else {
            meeting?.unmuteMic()
        }
        _adminUiState.value = _adminUiState.value.copy(
            isAudioMuted = !_adminUiState.value.isAudioMuted
        )
    }

    fun toggleWebcam() {
        if (adminUiState.value.isVideoMuted) {
            meeting?.disableWebcam()
        } else {
            meeting?.enableWebcam()
        }
        _adminUiState.value = _adminUiState.value.copy(
            isVideoMuted = !_adminUiState.value.isVideoMuted
        )
    }

    fun leaveMeeting() {
        meeting?.leave()
    }
}