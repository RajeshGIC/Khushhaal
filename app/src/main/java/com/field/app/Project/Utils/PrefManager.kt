package com.field.app.Project.Utils

import android.content.Context

object PrefManager {

    private const val PREF_NAME = "field_app_prefs"

    private const val KEY_LOGIN_TOKEN = "login_token"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_MOBILE = "mobile"
    private const val KEY_USER_ID = "userId"
    private const val KEY_USER_CITY = "userCity"
    private const val KEY_ACCOUNT_ID = "AccountID"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveLogin(
        context: Context,
        loginToken: String,
        userName: String,
        mobile: String,
        userid: String,
        userCity: String,
        AccountID: String
    ) {
        prefs(context).edit()
            .putString(KEY_LOGIN_TOKEN, loginToken)
            .putString(KEY_USER_NAME, userName)
            .putString(KEY_USER_NAME, userName)
            .putString(KEY_MOBILE, mobile)
            .putString(KEY_USER_ID, userid)
            .putString(KEY_USER_CITY, userCity)
            .putString(KEY_ACCOUNT_ID, AccountID)   // ✅ FIXED
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .apply()
    }

    fun isLoggedIn(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_IS_LOGGED_IN, false)
                && !getLoginToken(context).isNullOrEmpty()
    }

    fun getLoginToken(context: Context): String {
        return prefs(context).getString(KEY_LOGIN_TOKEN, "") ?: ""
    }

    fun getMobile(context: Context): String {
        return prefs(context).getString(KEY_MOBILE, "") ?: ""
    }

    fun getUserid(context: Context): String {
        return prefs(context).getString(KEY_USER_ID, "") ?: ""
    }

    fun getUserName(context: Context): String {
        return prefs(context).getString(KEY_USER_NAME, "") ?: ""
    }

    fun getUserCity(context: Context): String {
        return prefs(context).getString(KEY_USER_CITY, "") ?: ""
    }

    fun getAccountID(context: Context): String {
        return prefs(context).getString(KEY_ACCOUNT_ID, "") ?: ""
    }


    fun clear(context: Context) {
        prefs(context).edit().clear().apply()
    }
}
