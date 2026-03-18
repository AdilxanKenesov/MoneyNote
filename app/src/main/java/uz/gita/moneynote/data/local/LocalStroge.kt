package uz.gita.moneynote.data.local

import android.content.Context
import android.content.SharedPreferences

object LocalStroge {
    private lateinit var prefs: SharedPreferences

    fun init(context: Context){
        prefs = context.getSharedPreferences("local_storage", Context.MODE_PRIVATE)
    }

    var isFirstTime: Boolean
        get() = prefs.getBoolean("First_Time", true)
        set(value) = prefs.edit().putBoolean("First_Time", value).apply()

    fun saveUserData(username: String?, familyId: String?, token: String?){
        prefs.edit().apply{
            token?.let { putString("auth_token", it) }
            familyId?.let { putString("family_id", it) }
            username?.let { putString("user_name", it) }
            apply()
        }
    }

    val token: String?
        get() = prefs.getString("auth_token", null)

    val familyId: String?
        get() = prefs.getString("family_id", null)

    val username: String?
        get() = prefs.getString("user_name", null)

    fun clearUserData(){
        prefs.edit().clear().apply()
    }

}