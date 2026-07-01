package com.parkit.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.parkit.models.User;
import com.google.gson.Gson;

import java.io.IOException;
import java.security.GeneralSecurityException;

public class AuthManager {

    private static final String PREF_NAME = "parkit_auth";
    private static final String KEY_USER = "user";
    private static final String KEY_LOGGED_IN = "logged_in";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_LANDLORD_MODE = "landlord_mode_active";
    private static final String PREFS_NAME_CORE = "ParkitPrefs";

    private SharedPreferences prefs;
    private SharedPreferences corePrefs;
    private Gson gson;

    public AuthManager(Context context) {
        this.gson = new Gson();
        this.corePrefs = context.getSharedPreferences(PREFS_NAME_CORE, Context.MODE_PRIVATE);

        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            this.prefs = EncryptedSharedPreferences.create(
                    context,
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
            // Fallback a SharedPreferences normal
            this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        }
    }

    public void saveUser(User user) {
        String userJson = gson.toJson(user);
        prefs.edit()
                .putString(KEY_USER, userJson)
                .putString(KEY_TOKEN, user.getToken())
                .apply();
    }

    public User getUser() {
        String userJson = prefs.getString(KEY_USER, null);
        if (userJson != null) {
            return gson.fromJson(userJson, User.class);
        }
        return null;
    }

    public void setLoggedIn(boolean loggedIn) {
        prefs.edit().putBoolean(KEY_LOGGED_IN, loggedIn).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public void logout() {
        prefs.edit().clear().apply();
    }

    public void setArrendadorModeActive(boolean active) {
        corePrefs.edit().putBoolean(KEY_LANDLORD_MODE, active).apply();
    }

    public boolean isArrendadorModeActive() {
        return corePrefs.getBoolean(KEY_LANDLORD_MODE, false);
    }
}
