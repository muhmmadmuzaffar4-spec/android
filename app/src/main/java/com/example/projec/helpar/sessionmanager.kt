package com.example.projec.helpar

import android.content.Context
import android.content.SharedPreferences
import com.example.projec.model.loginmodel
import com.google.gson.Gson

class sessionmanager private constructor(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    var isLoggin: Boolean
        get() = prefs.getBoolean("is_loggin", false)
        set(value) = prefs.edit().putBoolean("is_loggin", value).apply()

    var loginSession: loginmodel?
        get() {
            val json = prefs.getString("login_session", null)
            return if (json != null) {
                try {
                    Gson().fromJson(json, loginmodel::class.java)
                } catch (e: Exception) {
                    null
                }
            } else null
        }
        set(value) {
            val json = Gson().toJson(value)
            prefs.edit().putString("login_session", json).apply()
            isLoggin = value != null
        }

    fun getUserId(): Int {
        return loginSession?.id_user ?: 0
    }

    fun getNama(): String? {
        return loginSession?.nama
    }

    fun getToken(): String? {
        return loginSession?.token
    }

    fun updatePhoto(newPhotoUrl: String?) {
        val current = loginSession
        if (current != null) {
            loginSession = current.copy(photo = newPhotoUrl)
        }
    }

    fun logout() {
        prefs.edit().clear().apply()
    }

    companion object {
        @Volatile
        private var instance: sessionmanager? = null

        fun init(context: Context): sessionmanager {
            return instance ?: synchronized(this) {
                instance ?: sessionmanager(context.applicationContext).also { instance = it }
            }
        }

        fun currentToken(): String? {
            return instance?.getToken()
        }
    }
}
