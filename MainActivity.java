package com.antipelecehan.wa;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private EditText nomor, waktu, kronologi;
    private LinearLayout layout;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(24), dp(20), dp(24));
        scroll.addView(layout);
        setContentView(scroll);

        teks("Anti Pelecehan WA", 26).setGravity(Gravity.CENTER);
        teks("Sebelum memblokir atau menghapus chat, ambil tangkapan layar sebagai bukti.", 15);

        nomor = isian(1, "Nomor terlapor, contoh +62...", InputType.TYPE_CLASS_PHONE);
        waktu = isian(2, "Tanggal dan jam kejadian", InputType.TYPE_CLASS_TEXT);
        kronologi = isian(3, "Tuliskan kronologi kejadian...",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        kronologi.setMinLines(5);
        kronologi.setGravity(Gravity.TOP);

        tombol("Lihat laporan", v -> {
            if (validasi()) info("Laporan", isiLaporan());
        });
        tombol("Salin laporan", v -> {
            if (!validasi()) return;
            ClipboardManager c = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            c.setPrimaryClip(ClipData.newPlainText("Laporan pelecehan", isiLaporan()));
            pesan("Laporan disalin");
        });
        tombol("Bagikan laporan", v -> {
            if (!validasi()) return;
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_TEXT, isiLaporan());
            startActivity(Intent.createChooser(i, "Bagikan laporan"));
        });
        tombol("Cara melapor di WhatsApp", v -> info("Lapor di WhatsApp",
                "1. Ambil tangkapan layar bukti.\n"
                + "2. Buka chat pelaku.\n"
                + "3. Ketuk menu, lalu pilih Laporkan.\n"
                + "4. Blokir nomor tersebut."));
        tombol("Buka bantuan WhatsApp", v ->
                buka("https://www.whatsapp.com/contact/"));
        tombol("Hubungi SAPA 129 (perempuan dan anak)", v ->
                buka("https://wa.me/628111129129"));
    }

    private int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }

    private TextView teks(String isi, int ukuran) {
        TextView t = new TextView(this);
        t.setText(isi);
        t.setTextSize(ukuran);
        t.setPadding(0, 0, 0, dp(12));
        layout.addView(t);
        return t;
    }

    private EditText isian(int id, String petunjuk, int jenis) {
        EditText e = new EditText(this);
        e.setId(id); // agar isi tidak hilang saat layar diputar
        e.setHint(petunjuk);
        e.setInputType(jenis);
        layout.addView(e);
        return e;
    }

    private void tombol(String label, View.OnClickListener aksi) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setOnClickListener(aksi);
        layout.addView(b);
    }

    private void buka(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            pesan("Tidak ada aplikasi untuk membuka tautan ini");
        }
    }

    private void info(String judul, String isi) {
        new AlertDialog.Builder(this)
                .setTitle(judul)
                .setMessage(isi)
                .setPositiveButton("Tutup", null)
                .show();
    }

    private boolean validasi() {
        String n = nomor.getText().toString().replaceAll("[\\s\\-()]", "");
        if (!n.matches("\\+?[0-9]{8,15}")) {
            nomor.setError("Masukkan nomor yang valid");
            return false;
        }
        if (kronologi.getText().toString().trim().isEmpty()) {
            kronologi.setError("Masukkan kronologi");
            return false;
        }
        return true;
    }

    private String isiLaporan() {
        String w = waktu.getText().toString().trim();
        return "LAPORAN PELECEHAN WHATSAPP\n\n"
                + "Nomor terlapor:\n" + nomor.getText().toString().trim()
                + "\n\nWaktu kejadian:\n" + (w.isEmpty() ? "-" : w)
                + "\n\nKronologi kejadian:\n" + kronologi.getText().toString().trim()
                + "\n\nMohon laporan ini ditinjau dan ditindaklanjuti.";
    }

    private void pesan(String teks) {
        Toast.makeText(this, teks, Toast.LENGTH_SHORT).show();
    }
}
