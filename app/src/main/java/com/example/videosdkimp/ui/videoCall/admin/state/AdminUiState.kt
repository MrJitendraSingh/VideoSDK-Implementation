package com.example.videosdkimp.ui.videoCall.admin.state

import live.videosdk.rtc.android.Participant

data class AdminUiState(
    val loading: Boolean = false,
    val isVideoMuted: Boolean = false,
    val isAudioMuted: Boolean = false,
    val isMeetingLeft: Boolean = false,
    val participants: List<Participant> = emptyList(),
    val error: String? = null
)
