package com.oatime.app;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import java.io.IOException;

public class LoginActivity extends AppCompatActivity {

    private boolean registerMode = false;
    private TextInputLayout tilEmail, tilPass, tilPass2;
    private TextView tvHeading, tvSwitch;
    private Button btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Store.get().isLoggedIn()) {
            route();
            return;
        }
        setContentView(R.layout.activity_login);

        tilEmail = findViewById(R.id.tilEmail);
        tilPass = findViewById(R.id.tilPass);
        tilPass2 = findViewById(R.id.tilPass2);
        tvHeading = findViewById(R.id.tvHeading);
        tvSwitch = findViewById(R.id.tvSwitch);
        btnSubmit = findViewById(R.id.btnSubmit);

        tvSwitch.setOnClickListener(v -> {
            registerMode = !registerMode;
            tilPass2.setVisibility(registerMode ? View.VISIBLE : View.GONE);
            tvHeading.setText(registerMode ? "Buat akun baru" : "Masuk ke akunmu");
            btnSubmit.setText(registerMode ? "Daftar" : "Masuk");
            tvSwitch.setText(registerMode ? "Sudah punya akun? Masuk" : "Belum punya akun? Daftar");
            tilEmail.setError(null);
            tilPass.setError(null);
            tilPass2.setError(null);
        });
        btnSubmit.setOnClickListener(v -> submit());
    }

    private String val(TextInputLayout til) {
        return til.getEditText() == null ? "" : til.getEditText().getText().toString().trim();
    }

    private void setBusy(boolean busy) {
        btnSubmit.setEnabled(!busy);
        tvSwitch.setEnabled(!busy);
        btnSubmit.setText(busy ? "Memproses..." : (registerMode ? "Daftar" : "Masuk"));
    }

    private void submit() {
        tilEmail.setError(null);
        tilPass.setError(null);
        tilPass2.setError(null);
        final String email = val(tilEmail).toLowerCase();
        final String pass = val(tilPass);

        if (!email.contains("@") || email.length() < 5) {
            tilEmail.setError("Masukkan email yang valid");
            return;
        }
        if (pass.length() < 6) {
            tilPass.setError("Kata sandi minimal 6 karakter");
            return;
        }
        if (registerMode && !pass.equals(val(tilPass2))) {
            tilPass2.setError("Kata sandi tidak sama");
            return;
        }
        if (!SupabaseClient.isConfigured()) {
            Toast.makeText(this, "Isi dulu SUPABASE_URL dan SUPABASE_ANON_KEY di Config.java", Toast.LENGTH_LONG).show();
            return;
        }

        setBusy(true);
        final boolean reg = registerMode;
        new Thread(() -> {
            String error = null;
            boolean needCode = false;
            try {
                if (reg) needCode = SupabaseClient.signUp(email, pass);
                else SupabaseClient.signIn(email, pass);
            } catch (SupabaseClient.ApiException e) {
                String m = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
                if (!reg && m.contains("not confirmed")) {
                    // akun belum diverifikasi: kirim ulang kode lalu minta kodenya
                    needCode = true;
                    try {
                        SupabaseClient.resendSignupCode(email);
                    } catch (Exception ignored) {
                    }
                } else {
                    error = friendly(e);
                }
            } catch (IOException e) {
                error = "Tidak ada koneksi internet. Coba lagi.";
            } catch (Exception e) {
                error = "Terjadi kesalahan: " + e.getMessage();
            }
            final String err = error;
            final boolean askCode = needCode;
            runOnUiThread(() -> {
                if (err != null) {
                    setBusy(false);
                    if (err.startsWith("Email atau kata sandi")) tilPass.setError(err);
                    else Toast.makeText(this, err, Toast.LENGTH_LONG).show();
                } else if (askCode) {
                    showCodeDialog(email);
                } else {
                    finishLogin(email);
                }
            });
        }).start();
    }

    private void finishLogin(String email) {
        Store.get().loginLocal(email);
        // tarik data dari cloud (mis. login di perangkat lain), lalu lanjut
        SyncManager.pull(Store.get(), (ok, changed, msg) -> route());
    }

    /** Dialog untuk memasukkan kode verifikasi yang dikirim ke email. */
    private void showCodeDialog(final String email) {
        View v = getLayoutInflater().inflate(R.layout.dialog_code, null);
        final TextInputLayout til = v.findViewById(R.id.tilCode);
        ((TextView) v.findViewById(R.id.tvCodeInfo)).setText(
                "Kami mengirim kode verifikasi ke " + email
                        + ". Masukkan kodenya di bawah. Cek juga folder Spam. "
                        + "Bila kode tidak datang, mungkin email ini sudah terdaftar: batalkan lalu pilih Masuk.");

        final AlertDialog d = new MaterialAlertDialogBuilder(this)
                .setTitle("Verifikasi email")
                .setView(v)
                .setCancelable(false)
                .setPositiveButton("Verifikasi", null)
                .setNeutralButton("Kirim ulang", null)
                .setNegativeButton("Batal", (x, w) -> setBusy(false))
                .create();
        d.show();

        final Button btnOk = d.getButton(AlertDialog.BUTTON_POSITIVE);
        final Button btnResend = d.getButton(AlertDialog.BUTTON_NEUTRAL);

        btnOk.setOnClickListener(b -> {
            final String code = val(til).replace(" ", "");
            if (code.length() < 6) {
                til.setError("Masukkan kode dari email");
                return;
            }
            til.setError(null);
            btnOk.setEnabled(false);
            new Thread(() -> {
                String error = null;
                try {
                    SupabaseClient.verifySignupCode(email, code);
                } catch (IOException e) {
                    error = "Tidak ada koneksi internet. Coba lagi.";
                } catch (Exception e) {
                    error = "Kode salah atau sudah kedaluwarsa. Coba kirim ulang.";
                }
                final String err = error;
                runOnUiThread(() -> {
                    if (err != null) {
                        btnOk.setEnabled(true);
                        til.setError(err);
                    } else {
                        d.dismiss();
                        finishLogin(email);
                    }
                });
            }).start();
        });

        btnResend.setOnClickListener(b -> {
            btnResend.setEnabled(false);
            new Thread(() -> {
                String msg;
                try {
                    SupabaseClient.resendSignupCode(email);
                    msg = "Kode baru dikirim ke email";
                } catch (IOException e) {
                    msg = "Tidak ada koneksi internet";
                } catch (SupabaseClient.ApiException e) {
                    msg = e.status == 429 ? "Terlalu cepat. Tunggu sebentar lalu coba lagi." : e.getMessage();
                }
                final String m = msg;
                runOnUiThread(() -> {
                    Toast.makeText(this, m, Toast.LENGTH_LONG).show();
                    // jeda 60 detik sebelum boleh kirim ulang lagi
                    new CountDownTimer(60000, 1000) {
                        @Override
                        public void onTick(long ms) {
                            btnResend.setText("Kirim ulang (" + (ms / 1000) + ")");
                        }

                        @Override
                        public void onFinish() {
                            btnResend.setText("Kirim ulang");
                            btnResend.setEnabled(true);
                        }
                    }.start();
                });
            }).start();
        });
    }

    private String friendly(SupabaseClient.ApiException e) {
        String m = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
        if (m.contains("already")) return "Email sudah terdaftar. Silakan masuk.";
        if (m.contains("invalid login") || m.contains("invalid_credentials")) return "Email atau kata sandi salah";
        if (m.contains("at least")) return "Kata sandi terlalu pendek (minimal 6 karakter)";
        if (m.contains("rate limit") || e.status == 429) {
            return "Batas pengiriman email tercapai. Tunggu beberapa saat, atau atur SMTP sendiri di Supabase.";
        }
        return e.getMessage() == null ? "Gagal masuk" : e.getMessage();
    }

    private void route() {
        Class<?> next = Store.get().profile == null ? SetupActivity.class : MainActivity.class;
        startActivity(new Intent(this, next));
        finish();
    }
}
