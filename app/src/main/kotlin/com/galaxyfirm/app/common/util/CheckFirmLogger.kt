package com.galaxyfirm.app.common.util

import android.util.Log

class GalaxyFirmLogger {

    companion object {

        fun d() {
            Log.d("GALAXYFIRM", logMessage(""))
        }

        fun d(i: Int) {
            Log.d("GALAXYFIRM", "#$i")
        }

        fun d(message: String) {
            Log.d("GALAXYFIRM", logMessage(message))
        }

        fun s() {
            Log.v("GALAXYFIRM", logMessage("START"))
        }

        fun e() {
            Log.v("GALAXYFIRM", logMessage("END"))
        }

        fun e(message: String) {
            Log.e("GALAXYFIRM", logMessage(message))
        }

        fun e(exception: Exception) {
            Log.e("GALAXYFIRM", exception.stackTraceToString())
        }

        fun e(error: Error) {
            Log.e("GALAXYFIRM", error.stackTraceToString())
        }

        fun e(message: String, exception: Exception) {
            Log.e("GALAXYFIRM", "${logMessage(message)}\n${exception.stackTraceToString()}")
        }

        fun e(message: String, error: Error) {
            Log.e("GALAXYFIRM", "${logMessage(message)}\n${error.stackTraceToString()}")
        }

        private fun logMessage(message: String): String {
            val ste = Thread.currentThread().stackTrace
            val className: String = ste[4].className
            val methodName: String = ste[4].methodName

            return StringBuilder().append("[")
                .append(className.substring(className.lastIndexOf(".") + 1))
                .append("::")
                .append(methodName)
                .append("] ")
                .append(message)
                .toString()
        }
    }
}