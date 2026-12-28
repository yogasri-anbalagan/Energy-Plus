package com.example.myenergyplus

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class ChatStorage(context: Context) {

    private val prefs = context.getSharedPreferences("chat_history", Context.MODE_PRIVATE)

    fun save(messages: List<ChatMessage>) {
        val jsonArray = JSONArray()

        messages.forEach {
            val obj = JSONObject()
            obj.put("text", it.text)
            obj.put("isUser", it.isUser)
            jsonArray.put(obj)
        }

        prefs.edit().putString("messages", jsonArray.toString()).apply()
    }

    fun load(): MutableList<ChatMessage> {
        val json = prefs.getString("messages", null) ?: return mutableListOf()

        val list = mutableListOf<ChatMessage>()
        val jsonArray = JSONArray(json)

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            list.add(
                ChatMessage(
                    obj.getString("text"),
                    obj.getBoolean("isUser")
                )
            )
        }

        return list
    }

    fun clear() {
        prefs.edit().remove("messages").apply()
    }
}