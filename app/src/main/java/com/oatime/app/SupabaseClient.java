package com.oatime.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/** Klien sederhana untuk Supabase Auth dan REST (PostgREST). Panggil dari thread latar belakang. */
public class SupabaseClient {

    public static class ApiException extends Exception {
        public final int status;

        public ApiException(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build();

    private static SharedPreferences sp;

    public static void init(Context c) {
        sp = c.getApplicationContext().getSharedPreferences("supabase", Context.MODE_PRIVATE);
    }

    // ---------- Status sesi ----------

    public static boolean isConfigured() {
        return Config.SUPABASE_URL.startsWith("https://")
                && !Config.SUPABASE_URL.contains("GANTI")
                && !Config.SUPABASE_ANON_KEY.contains("GANTI");
    }

    public static boolean isSignedIn() {
        return sp != null && !sp.getString("refresh", "").isEmpty();
    }

    public static String userId() {
        return sp == null ? "" : sp.getString("uid", "");
    }

    /** Ada perubahan lokal yang belum terkirim ke cloud. */
    public static boolean isDirty() {
        return sp != null && sp.getBoolean("dirty_" + userId(), false);
    }

    public static void setDirty(boolean dirty) {
        if (sp != null && !userId().isEmpty()) {
            sp.edit().putBoolean("dirty_" + userId(), dirty).apply();
        }
    }

    public static void signOut() {
        if (sp != null) {
            sp.edit().remove("access").remove("refresh").remove("expires_at").remove("uid").apply();
        }
    }

    // ---------- Auth ----------

    private static JSONObject creds(String email, String pass) throws ApiException {
        try {
            JSONObject b = new JSONObject();
            b.put("email", email);
            b.put("password", pass);
            return b;
        } catch (JSONException e) {
            throw new ApiException(500, "Data tidak valid");
        }
    }

    /**
     * Mendaftarkan akun. Mengembalikan true bila email harus diverifikasi dengan kode
     * (pengaturan Confirm email di Supabase aktif), false bila langsung masuk.
     */
    public static boolean signUp(String email, String pass) throws IOException, ApiException {
        String resp = authPost("/auth/v1/signup", creds(email, pass));
        try {
            JSONObject o = new JSONObject(resp);
            if (o.has("access_token")) {
                saveSession(o);
                return false;
            }
        } catch (JSONException e) {
            // tidak ada sesi: perlu verifikasi kode
        }
        return true;
    }

    /** Memverifikasi kode yang dikirim ke email, lalu menyimpan sesi login. */
    public static void verifySignupCode(String email, String code) throws IOException, ApiException {
        ApiException first = null;
        for (String type : new String[]{"email", "signup"}) {
            try {
                JSONObject b = new JSONObject();
                b.put("type", type);
                b.put("email", email);
                b.put("token", code);
                saveSession(new JSONObject(authPost("/auth/v1/verify", b)));
                return;
            } catch (ApiException e) {
                if (first == null) first = e;
            } catch (JSONException e) {
                throw new ApiException(500, "Respons verifikasi tidak valid");
            }
        }
        throw first == null ? new ApiException(500, "Verifikasi gagal") : first;
    }

    /** Mengirim ulang kode verifikasi pendaftaran. */
    public static void resendSignupCode(String email) throws IOException, ApiException {
        try {
            JSONObject b = new JSONObject();
            b.put("type", "signup");
            b.put("email", email);
            authPost("/auth/v1/resend", b);
        } catch (JSONException e) {
            throw new ApiException(500, "Data tidak valid");
        }
    }

    public static void signIn(String email, String pass) throws IOException, ApiException {
        String resp = authPost("/auth/v1/token?grant_type=password", creds(email, pass));
        try {
            saveSession(new JSONObject(resp));
        } catch (JSONException e) {
            throw new ApiException(500, "Respons login tidak valid");
        }
    }

    private static synchronized void refresh() throws IOException, ApiException {
        String rt = sp.getString("refresh", "");
        if (rt.isEmpty()) throw new ApiException(401, "Sesi berakhir. Silakan masuk lagi.");
        try {
            JSONObject b = new JSONObject();
            b.put("refresh_token", rt);
            saveSession(new JSONObject(authPost("/auth/v1/token?grant_type=refresh_token", b)));
        } catch (JSONException e) {
            throw new ApiException(500, "Respons sesi tidak valid");
        } catch (ApiException e) {
            if (e.status == 400 || e.status == 401) signOut();
            throw e;
        }
    }

    private static void saveSession(JSONObject o) throws JSONException {
        long exp = System.currentTimeMillis() + o.optLong("expires_in", 3600) * 1000L;
        sp.edit()
                .putString("access", o.getString("access_token"))
                .putString("refresh", o.getString("refresh_token"))
                .putLong("expires_at", exp)
                .putString("uid", o.getJSONObject("user").getString("id"))
                .apply();
    }

    private static synchronized String accessToken() throws IOException, ApiException {
        if (System.currentTimeMillis() > sp.getLong("expires_at", 0) - 60000L) refresh();
        return sp.getString("access", "");
    }

    private static String authPost(String path, JSONObject body) throws IOException, ApiException {
        Request req = new Request.Builder()
                .url(Config.SUPABASE_URL + path)
                .header("apikey", Config.SUPABASE_ANON_KEY)
                .header("Content-Type", "application/json")
                .post(RequestBody.create(body.toString(), JSON))
                .build();
        try (Response r = HTTP.newCall(req).execute()) {
            String s = r.body() != null ? r.body().string() : "";
            if (!r.isSuccessful()) throw new ApiException(r.code(), errMsg(s));
            return s;
        }
    }

    private static String errMsg(String body) {
        try {
            JSONObject o = new JSONObject(body);
            for (String k : new String[]{"msg", "error_description", "message", "error"}) {
                if (o.has(k) && !o.isNull(k)) return o.getString(k);
            }
        } catch (JSONException ignored) {
        }
        return body.isEmpty() ? "Kesalahan tidak dikenal" : body;
    }

    // ---------- REST (tabel) ----------

    private static String rest(String method, String path, String body, String prefer)
            throws IOException, ApiException {
        for (int attempt = 0; attempt < 2; attempt++) {
            Request.Builder rb = new Request.Builder()
                    .url(Config.SUPABASE_URL + "/rest/v1/" + path)
                    .header("apikey", Config.SUPABASE_ANON_KEY)
                    .header("Authorization", "Bearer " + accessToken())
                    .header("Content-Type", "application/json");
            if (prefer != null) rb.header("Prefer", prefer);
            switch (method) {
                case "POST":
                    rb.post(RequestBody.create(body == null ? "" : body, JSON));
                    break;
                case "DELETE":
                    rb.delete();
                    break;
                default:
                    rb.get();
                    break;
            }
            try (Response r = HTTP.newCall(rb.build()).execute()) {
                String s = r.body() != null ? r.body().string() : "";
                if (r.code() == 401 && attempt == 0) {
                    refresh();
                    continue;
                }
                if (!r.isSuccessful()) throw new ApiException(r.code(), errMsg(s));
                return s;
            }
        }
        throw new ApiException(401, "Sesi berakhir. Silakan masuk lagi.");
    }

    public static JSONArray select(String table) throws IOException, ApiException {
        String s = rest("GET", table + "?select=*", null, null);
        try {
            return new JSONArray(s.isEmpty() ? "[]" : s);
        } catch (JSONException e) {
            throw new ApiException(500, "Data dari server tidak valid");
        }
    }

    public static void upsert(String table, JSONArray rows, String onConflict) throws IOException, ApiException {
        if (rows == null || rows.length() == 0) return;
        rest("POST", table + "?on_conflict=" + onConflict, rows.toString(),
                "resolution=merge-duplicates,return=minimal");
    }

    public static void deleteWhere(String table, String filter) throws IOException, ApiException {
        rest("DELETE", table + "?" + filter, null, "return=minimal");
    }
}
