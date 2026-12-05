
package com.prism.intelligence

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class PrismPost(
    val id: String,
    val authorId: String,
    val body: String,
    val visibility: String,
    val createdAt: String
)

class PrismRepository(context: Context) {

    private val app = context.applicationContext

    fun loadFeed(
        callback: (Boolean, List<PrismPost>, String) -> Unit
    ) {

        val path =
            "posts?select=id,author_id,body,visibility,created_at" +
            "&order=created_at.desc&limit=30"

        PrismApi.get(
            app,
            path,
            PrismApi.Result { success, response ->

                if (!success) {
                    callback(false, emptyList(), response)
                    return@Result
                }

                try {
                    val array = JSONArray(response)
                    val result = mutableListOf<PrismPost>()

                    for (i in 0 until array.length()) {
                        val item = array.optJSONObject(i) ?: continue

                        result.add(
                            PrismPost(
                                id = item.optString("id"),
                                authorId = item.optString("author_id"),
                                body = item.optString("body"),
                                visibility = item.optString(
                                    "visibility",
                                    "public"
                                ),
                                createdAt = item.optString("created_at")
                            )
                        )
                    }

                    callback(true, result, "Feed updated.")

                } catch (e: Exception) {
                    callback(
                        false,
                        emptyList(),
                        "Unable to read the feed response."
                    )
                }
            }
        )
    }

    fun createPost(
        content: String,
        callback: (Boolean, String) -> Unit
    ) {

        val clean = content.trim()

        if (clean.isEmpty()) {
            callback(false, "Write something before publishing.")
            return
        }

        val prefs = app.getSharedPreferences(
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
            .put("author_id", userId)
            .put("body", clean)
            .put("visibility", "public")

        PrismApi.post(
            app,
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
