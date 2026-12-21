package com.gusdlcj.amatl

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object KeyCheck {
    fun gemini(k: String): Int {
        return try {
            val con = URL("https://generativelanguage.googleapis.com/v1beta/models?pageSize=1").openConnection() as HttpURLConnection
            con.setRequestProperty("x-goog-api-key", k)
            con.connectTimeout = 10000
            con.readTimeout = 15000
            val code = con.responseCode
            con.disconnect()
            when {
                code in 200..299 -> 0
                code == 400 || code == 401 || code == 403 -> 1
                code == 429 -> 2
                else -> 4
            }
        } catch (e: IOException) {
            3
        } catch (e: Exception) {
            4
        }
    }
}
