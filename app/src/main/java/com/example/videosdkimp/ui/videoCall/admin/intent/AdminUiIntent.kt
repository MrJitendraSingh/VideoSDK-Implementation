package com.example.videosdkimp.ui.videoCall.admin.intent

import android.content.Context

sealed class AdminUiIntent {
    data class JoinMeeting(var roomId: String, var context: Context) : AdminUiIntent()
    object AudioMuted : AdminUiIntent()
    object VideoMuted : AdminUiIntent()
    object Screenshot : AdminUiIntent()
    object LeaveMeeting : AdminUiIntent()
}