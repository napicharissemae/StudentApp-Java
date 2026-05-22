package com.studentapp;

import okhttp3.OkHttpClient;
import okhttp3.Request;

public class SupabaseClient {

    private static final String SUPABASE_URL = "https://ubjovexxqomdmwbmdudp.supabase.co";
    private static final String SUPABASE_KEY = "sb_publishable_t36eS_wFGg5_ZrVhRTEs2A_o8QRDG4e";

    private static final OkHttpClient client = new OkHttpClient();

    public static String getUrl() {
        return SUPABASE_URL;
    }

    public static String getKey() {
        return SUPABASE_KEY;
    }

    public static OkHttpClient getClient() {
        return client;
    }

    public static Request.Builder getRequestBuilder(String endpoint) {
        return new Request.Builder()
                .url(SUPABASE_URL + "/rest/v1/" + endpoint)
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation");
    }
}