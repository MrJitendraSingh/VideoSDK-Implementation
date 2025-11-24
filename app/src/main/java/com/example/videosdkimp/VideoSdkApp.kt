package com.example.videosdkimp

import android.app.Application
import live.videosdk.rtc.android.VideoSDK

class VideoSdkApp : Application() {

    override fun onCreate() {
        super.onCreate()
        VideoSDK.initialize(this)
    }
}