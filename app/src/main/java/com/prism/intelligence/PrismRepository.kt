
package com.prism.intelligence

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class PrismPost(
    val id: String,
    val userId: String,
    val content: String,
    val createdAt: String
)

class PrismRepository(context: Context) {

    private val appContext = context.applicationContext

    fun loadFeed(callback: (Boolean, List<PrismPost>, String) -> Unit) {

        val path =
            "posts?select=id,user_id,content,created_at&order=created_at.desc&limit=30"

        PrismApi.get(
            appContext,
            path,
            PrismApi.Result { success, response ->

                if (!success) {
                    callback(false, emptyList(), response)
                    return@Result
                }

                try {
                    val array = JSONArray(response)
                    val posts = mutableListOf<PrismPost>()

                    for (i in 0 until array.length()) {
                        val item = array.optJSONObject(i) ?: continue

                        posts.add(
                            PrismPost(
                                id = item.optString("id"),
                                userId = item.optString("user_id"),
                                content = item.optString("content"),
                                createdAt = item.optString("created_at")
                            )
                        )
                    }

                    callback(true, posts, "Feed updated.")

                } catch (e: Exception) {
                    callback(false, emptyList(), "Unable to read posts.")
                }
            }
        )
    }

    fun createPost(
        content: String,
        callback: (Boolean, String) -> Unit
    ) {

        val cleanContent = content.trim()

        if (cleanContent.isEmpty()) {
            callback(false, "Write something before publishing.")
            return
        }

        val prefs = appContext.getSharedPreferences(
            PrismConfig.PREFS,
            Context.MODE_PRIVATE
        )

        val userId = prefs.getString(
            PrismConfig.USER_ID,
            ""
        ).orEmpty()

        if (userId.isBlank()) {
            callback(false, "Please sign in again.")
            return
        }

        val body = JSONObject()
            .put("user_id", userId)
            .put("content", cleanContent)

        PrismApi.post(
            appContext,
            "posts",
            body,
            PrismApi.Result { success, response ->

                if (success) {
                    callback(true, "Your post has been published.")
                } else {
                    callback(false, response)
                }
            }
        )
    }
}
