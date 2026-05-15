package com.gramavaxi.util

import android.content.Context

object SessionManager {
    private const val PREFS_NAME = "farmer_session"
    private const val KEY_FARMER_ID = "farmer_id"
    private const val KEY_FARMER_NAME = "farmer_name"

    fun saveSession(context: Context, farmerId: Int, farmerName: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_FARMER_ID, farmerId)
            .putString(KEY_FARMER_NAME, farmerName)
            .apply()
    }

    fun currentFarmerId(context: Context): Int {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_FARMER_ID, 0)
    }

    fun isLoggedIn(context: Context): Boolean = currentFarmerId(context) > 0

    fun logout(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
