package com.bravo42.crpilot.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context _context;

    public SessionManager(Context context) {
        this._context = context;
        pref = _context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void setLogin(boolean isLoggedIn) {
        editor.putBoolean(Constants.KEY_IS_LOGGED_IN, isLoggedIn);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(Constants.KEY_IS_LOGGED_IN, false);
    }

    public void saveUserDetail(String key, String value) {
        editor.putString(key, value);
        editor.apply();
    }

    public String getUserDetail(String key, String defaultValue) {
        return pref.getString(key, defaultValue);
    }

    public void saveString(String key, String value) {
        editor.putString(key, value);
        editor.apply();
    }

    public String getString(String key, String defaultValue) {
        return pref.getString(key, defaultValue);
    }

    public void clearSession() {
        // কাস্টম আইপি ইউআরএলটি আগে সেভ করে রাখা হচ্ছে
        String customUrl = pref.getString("custom_api_url", null);
        
        editor.clear();
        editor.apply();
        
        // সেশন ক্লিয়ার করার পর আবার আইপিটি ফিরিয়ে আনা হচ্ছে
        if (customUrl != null) {
            editor.putString("custom_api_url", customUrl);
            editor.apply();
        }
    }
}
