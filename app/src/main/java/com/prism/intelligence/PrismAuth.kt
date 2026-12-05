
package com.prism.intelligence

import android.content.Context
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class PrismAuth(context: Context) {

    private val app = context.applicationContext

    private val prefs = app.getSharedPreferences(
        PrismConfig.PREFS,
        Context.MODE_PRIVATE
    )

    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    fun signIn(
        email: String,
        password: String,
        callback: (Boolean, String) -> Unit
    ) {
        val body = JSONObject()
            .put("email", email.trim())
            .put("password", password)

        request(
            "/auth/v1/token?grant_type=password",
            body,
            callback
        )
    }

    fun signUp(
        email: String,
        password: String,
        username: String,
        callback: (Boolean, String) -> Unit
    ) {
        val metadata = JSONObject()
            .put("username", username.trim())
            .put("display_name", username.trim())

        val body = JSONObject()
            .put("email", email.trim())
            .put("password", password)
            .put("data", metadata)

        request(
            "/auth/v1/signup",
            body,
            callback
        )
    }

    private fun request(
        path: String,
        body: JSONObject,
        callback: (Boolean, String) -> Unit
    ) {
        executor.execute {

            var connection: HttpURLConnection? = null

            try {
                connection = URL(
                    PrismConfig.SUPABASE_URL + path
                ).openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                connection.doOutput = true

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
                )

                connection.setRequestProperty(
                    "apikey",
                    PrismConfig.SUPABASE_PUBLISHABLE_KEY
                )

                connection.setRequestProperty(
                    "Authorization",
                    "Bearer ${PrismConfig.SUPABASE_PUBLISHABLE_KEY}"
                )

                OutputStreamWriter(connection.outputStream).use {
                    it.write(body.toString())
                }

                val code = connection.responseCode

                val stream = if (code in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = stream?.bufferedReader()?.use {
                    it.readText()
                }.orEmpty()

                val result = JSONObject(
                    response.ifBlank { "{}" }
                )

                if (code in 200..299) {

                    val access = result.optString("access_token")
                    val refresh = result.optString("refresh_token")
                    val user = result.optJSONObject("user")
                    val userId = user?.optString("id").orEmpty()

                    if (access.isNotBlank() && refresh.isNotBlank()) {

                        prefs.edit()
                            .putString(PrismConfig.ACCESS_TOKEN, access)
                            .putString(PrismConfig.REFRESH_TOKEN, refresh)
                            .putString(PrismConfig.USER_ID, userId)
                            .putString(
                                PrismConfig.USER_EMAIL,
                                body.optString("email")
                            )
                            .apply()

                        deliver(callback, true, "Welcome to PRISM.")

                    } else {
                        deliver(
                            callback,
                            true,
                            "Check your email to confirm your account, then sign in."
                        )
                    }

                } else {

                    val message = result.optString(
                        "msg",
                        result.optString(
                            "message",
                            result.optString(
                                "error_description",
                                "Authentication failed."
                            )
                        )
                    )

                    deliver(callback, false, message)
                }

            } catch (e: Exception) {

                deliver(
                    callback,
                    false,
                    "Connection failed. Check your internet connection."
                )

            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun deliver(
        callback: (Boolean, String) -> Unit,
        success: Boolean,
        message: String
    ) {
        main.post {
            callback(success, message)
        }
    }

    fun isLoggedIn(): Boolean {
        val access = prefs.getString(
            PrismConfig.ACCESS_TOKEN,
            ""
        ).orEmpty()

        val refresh = prefs.getString(
            PrismConfig.REFRESH_TOKEN,
            ""
        ).orEmpty()

        return access.isNotBlank() && refresh.isNotBlank()
    }

    fun signOut() {
        prefs.edit()
            .remove(PrismConfig.ACCESS_TOKEN)
            .remove(PrismConfig.REFRESH_TOKEN)
            .remove(PrismConfig.USER_ID)
            .remove(PrismConfig.USER_EMAIL)
            .remove("registered_fcm_token")
            .apply()
    }
}
