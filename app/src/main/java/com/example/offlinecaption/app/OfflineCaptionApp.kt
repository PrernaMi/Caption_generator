package com.example.offlinecaption.app

import android.app.Application
import com.example.offlinecaption.core.common.AppContainer
import com.example.offlinecaption.core.common.DefaultAppContainer

class OfflineCaptionApp : Application() {
    lateinit var container: AppContainer
        private set

    companion object {
        init {
            try {
                System.loadLibrary("onnxruntime")
                android.util.Log.i("OfflineCaptionApp", "Loaded libonnxruntime.so successfully")
            } catch (e: Throwable) {
                android.util.Log.w("OfflineCaptionApp", "Could not pre-load libonnxruntime: ${e.message}")
            }
            try {
                System.loadLibrary("sherpa-onnx-jni")
                android.util.Log.i("OfflineCaptionApp", "Loaded libsherpa-onnx-jni.so successfully")
            } catch (e: Throwable) {
                android.util.Log.w("OfflineCaptionApp", "Could not pre-load libsherpa-onnx-jni: ${e.message}")
            }
        }   
    }

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
