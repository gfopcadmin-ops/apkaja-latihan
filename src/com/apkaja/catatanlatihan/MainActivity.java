package com.apkaja.catatanlatihan;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Catatan Latihan 531 - APK Aja (com.apkaja.catatanlatihan)
 * Program 5/3/1: Training Max per lift, beban mingguan, kalkulator plat barbel,
 * perkiraan 1RM, dan log latihan yang tersimpan lokal (SharedPreferences).
 */
public class MainActivity extends Activity {

    private static final int BG = 0xFF140A0C;
    private static final int CARD = 0xFF241318;
    private static final int ACCENT = 0xFFFF6B4A;
    private static final int GOLD = 0xFFFFD166;
    private static final int TEXT = 0xFFFDF3EF;
    private static final int MUTED = 0xFFBA9A9A;
    private static final int DARK = 0xFF2A0E0A;

    private static final String PREF = "latihan531";
    private static final char REC_SEP = '\u001E';
    private static final char FLD_SEP = '\u001F';
    private static final int MAX_LOG = 200;

    private SharedPreferences prefs;
    private float d;

    private int curLift = 0;
    private boolean loading = false;
    private double barKg = 20;
    private TextView[] liftBtns = new TextView[4];
    private TextView[] barBtns = new TextView[2];
    private EditText tmInput;
    private TextView weeksText;
    private EditText targetInput;
    private TextView platesText;
    private EditText weightInput, r1Input, r2Input, r3Input, noteInput;
    private TextView e1rmText;
    private LinearLayout logBox;
    private TextView logEmpty;

    private final List<String[]> records = new ArrayList<String[]>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        d = getResources().getDisplayMetrics().density;
        prefs = getSharedPreferences(PREF, MODE_PRIVATE);

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        root.setPadding(p, p, p, p);
        sv.addView(root, new ViewGroup.LayoutParams(-1, -2));

        TextView title = tv("Catatan Latihan 531", 24, TEXT, true);
        root.addView(title);
        TextView sub = tv("Program 5/3/1 \u2022 kalkulator beban, plat barbel & log gym. Offline, tanpa izin.", 13, MUTED, false);
        root.addView(sub, lp(0, dp(4), dp(4), dp(14)));

        buildTmCard(root);
        buildWeeksCard(root);
        buildPlateCard(root);
        buildLogCard(root);

        TextView foot = tv("Data tersimpan di perangkat ini saja. Tidak butuh internet, tanpa iklan, tanpa izin.", 12, MUTED, false);
        foot.setPadding(0, dp(14), 0, dp(8));
        root.addView(foot);

        setContentView(sv);

        curLift = prefs.getInt("lift", 0);
        barKg = prefs.getFloat("bar", 20f);
        if (barKg != 15) barKg = 20;
        loadRecords();
        selectLift(curLift);
        refreshBarButtons();
        updatePlates();
        renderLog();
    }

    // ---------------------------------------------------------------- cards

    private void buildTmCard(LinearLayout root) {
        LinearLayout c = card();
        crack(c, "Training Max (TM)");
        TextView note = tv("TM = sekitar 90% dari 1RM. Contoh: 1RM 100 kg \u2192 TM 90 kg. Naikkan TM 2,5 kg tiap selesai satu siklus 4 minggu (5 kg untuk Squat & Deadlift).", 12, MUTED, false);
        c.addView(note, lp(0, 0, 0, dp(10)));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            TextView b = new TextView(this);
            b.setText(LiftLogic.LIFTS_SHORT[i]);
            b.setGravity(Gravity.CENTER);
            b.setTextSize(13);
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setPadding(dp(2), dp(10), dp(2), dp(10));
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { selectLift(idx); }
            });
            row.addView(b, lp(0, 0, dp(6), dp(12), 1f));
            liftBtns[i] = b;
        }
        c.addView(row);

        TextView lbl = tv("Training Max (kg)", 12, GOLD, true);
        c.addView(lbl, lp(0, 0, 0, dp(4)));

        tmInput = numInput("Contoh: 90");
        c.addView(tmInput, lp(-1, dp(48), 0, dp(6)));
        tmInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c2) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c2) { }
            @Override public void afterTextChanged(Editable s) {
                if (loading) return;
                double v = parse(s.toString());
                if (v > 0) prefs.edit().putFloat("tm_" + curLift, (float) v).apply();
                updateWeeks();
            }
        });
        root.addView(c, lp(-1, -2, 0, dp(12)));
    }

    private void buildWeeksCard(LinearLayout root) {
        LinearLayout c = card();
        crack(c, "Beban mingguan (3 set kerja)");
        weeksText = tv("", 14, TEXT, false);
        weeksText.setLineSpacing(dp(4), 1f);
        c.addView(weeksText, lp(-1, -2, 0, dp(8)));
        TextView note = tv("Set terakhir bertanda + : lakukan sebanyak mungkin (minimal sesuai target). Minggu 4 adalah deload: beban ringan, fokus teknik. Plat: 2,5 kg terkecil; pembulatan ke 2,5 kg terdekat.", 12, MUTED, false);
        c.addView(note);
        root.addView(c, lp(-1, -2, 0, dp(12)));
    }

    private void buildPlateCard(LinearLayout root) {
        LinearLayout c = card();
        crack(c, "Hitung plat barbel");
        TextView lbl = tv("Target berat total (kg)", 12, GOLD, true);
        c.addView(lbl, lp(0, 0, 0, dp(4)));
        targetInput = numInput("Contoh: 100");
        c.addView(targetInput, lp(-1, dp(48), 0, dp(8)));
        targetInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c2) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c2) { }
            @Override public void afterTextChanged(Editable s) { updatePlates(); }
        });

        TextView bl = tv("Berat bar", 12, GOLD, true);
        c.addView(bl, lp(0, 0, 0, dp(4)));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 2; i++) {
            final double v = LiftLogic.BAR_KG[i];
            TextView bt = new TextView(this);
            bt.setText(LiftLogic.kg(v) + " kg");
            bt.setGravity(Gravity.CENTER);
            bt.setTextSize(14);
            bt.setTypeface(Typeface.DEFAULT_BOLD);
            bt.setPadding(dp(4), dp(10), dp(4), dp(10));
            bt.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    barKg = v;
                    prefs.edit().putFloat("bar", (float) v).apply();
                    refreshBarButtons();
                    updatePlates();
                }
            });
            row.addView(bt, lp(0, 0, dp(8), dp(12), 1f));
            barBtns[i] = bt;
        }
        c.addView(row);

        platesText = tv("", 14, TEXT, false);
        platesText.setLineSpacing(dp(3), 1f);
        c.addView(platesText, lp(-1, -2, 0, dp(6)));
        TextView note = tv("Plat yang dihitung: 25, 20, 15, 10, 5, 2,5, 1,25 kg per sisi. Berat total = berat bar + 2 \u00d7 plat per sisi.", 12, MUTED, false);
        c.addView(note);
        root.addView(c, lp(-1, -2, 0, dp(12)));
    }

    private void buildLogCard(LinearLayout root) {
        LinearLayout c = card();
        crack(c, "Log latihan");
        TextView note = tv("Pilih lift di kartu Training Max di atas, lalu isi beban dan repetisi tiap set. Tekan lama sebuah catatan untuk menghapus.", 12, MUTED, false);
        c.addView(note, lp(0, 0, 0, dp(10)));

        weightInput = numInput("Beban (kg)");
        c.addView(weightInput, lp(-1, dp(48), 0, dp(8)));

        LinearLayout repsRow = new LinearLayout(this);
        repsRow.setOrientation(LinearLayout.HORIZONTAL);
        r1Input = numInput("Set 1");
        r2Input = numInput("Set 2 (opsional)");
        r3Input = numInput("Set 3 (opsional)");
        repsRow.addView(r1Input, lp(0, dp(48), dp(6), 0, 1f));
        repsRow.addView(r2Input, lp(0, dp(48), dp(6), 0, 1f));
        repsRow.addView(r3Input, lp(0, dp(48), 0, 0, 1f));
        c.addView(repsRow, lp(-1, -2, 0, dp(8)));

        noteInput = new EditText(this);
        noteInput.setHint("Catatan (opsional): rasa, RPE, dll");
        noteInput.setTextSize(14);
        noteInput.setTextColor(TEXT);
        noteInput.setHintTextColor(MUTED);
        noteInput.setBackground(bgDrawable(DARK, 0, 10));
        noteInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        c.addView(noteInput, lp(-1, dp(48), 0, dp(6)));

        e1rmText = tv("", 13, GOLD, true);
        c.addView(e1rmText, lp(0, 0, 0, dp(8)));
        TextWatcher w = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c2) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c2) { }
            @Override public void afterTextChanged(Editable s) { updateE1rm(); }
        };
        weightInput.addTextChangedListener(w);
        r1Input.addTextChangedListener(w);
        r2Input.addTextChangedListener(w);
        r3Input.addTextChangedListener(w);

        TextView save = new TextView(this);
        save.setText("Simpan latihan");
        save.setGravity(Gravity.CENTER);
        save.setTextSize(15);
        save.setTextColor(0xFF201010);
        save.setTypeface(Typeface.DEFAULT_BOLD);
        save.setBackground(bgDrawable(ACCENT, 0, 12));
        save.setPadding(dp(8), dp(13), dp(8), dp(13));
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { saveRecord(); }
        });
        c.addView(save, lp(-1, -2, 0, dp(6)));

        logEmpty = tv("Belum ada catatan. Simpan latihan pertamamu!", 13, MUTED, false);
        logEmpty.setPadding(0, dp(6), 0, dp(2));
        c.addView(logEmpty);

        logBox = new LinearLayout(this);
        logBox.setOrientation(LinearLayout.VERTICAL);
        c.addView(logBox, lp(-1, -2, 0, 0));

        root.addView(c, lp(-1, -2, 0, dp(4)));
    }

    // ---------------------------------------------------------------- TM / weeks

    private void selectLift(int idx) {
        curLift = idx;
        prefs.edit().putInt("lift", idx).apply();
        for (int i = 0; i < 4; i++) {
            boolean on = i == idx;
            liftBtns[i].setTextColor(on ? 0xFF201010 : TEXT);
            liftBtns[i].setBackground(bgDrawable(on ? ACCENT : DARK, 0, 10));
        }
        loading = true;
        float tm = prefs.getFloat("tm_" + idx, 0f);
        tmInput.setText(tm > 0 ? LiftLogic.kg(tm) : "");
        loading = false;
        updateWeeks();
    }

    private void updateWeeks() {
        double tm = parse(tmInput.getText().toString());
        if (tm <= 0) {
            weeksText.setText("Masukkan Training Max dulu (misalnya 90 kg) untuk melihat beban tiap minggu.\n\n"
                    + "Format 5/3/1 klasik:\nMinggu 1: 65% \u00d7 5, 75% \u00d7 5, 85% \u00d7 5+\nMinggu 2: 70% \u00d7 3, 80% \u00d7 3, 90% \u00d7 3+\n"
                    + "Minggu 3: 75% \u00d7 5, 85% \u00d7 3, 95% \u00d7 1+\nMinggu 4: 40% \u00d7 5, 50% \u00d7 5, 60% \u00d7 5 (deload)");
            weeksText.setTextColor(MUTED);
            return;
        }
        weeksText.setTextColor(TEXT);
        StringBuilder sb = new StringBuilder();
        sb.append("Lift: ").append(LiftLogic.LIFTS[curLift]).append("  \u2022  TM ").append(LiftLogic.kg(tm)).append(" kg\n");
        double[] wu = LiftLogic.warmWeights(tm);
        sb.append("Pemanasan: ").append(LiftLogic.kg(wu[0])).append(" kg \u00d7 5, ")
                .append(LiftLogic.kg(wu[1])).append(" kg \u00d7 5, ").append(LiftLogic.kg(wu[2])).append(" kg \u00d7 3\n\n");
        for (int w = 0; w < 4; w++) {
            double[] ws = LiftLogic.weekWeights(tm, w);
            sb.append(LiftLogic.WEEK_NAME[w]).append("\n");
            sb.append("   ").append(LiftLogic.kg(ws[0])).append(" kg \u00d7 ").append(LiftLogic.REPS[w][0]).append("   \u2022   ")
                    .append(LiftLogic.kg(ws[1])).append(" kg \u00d7 ").append(LiftLogic.REPS[w][1]).append("   \u2022   ")
                    .append(LiftLogic.kg(ws[2])).append(" kg \u00d7 ").append(LiftLogic.REPS[w][2]).append("\n");
            if (w < 3) sb.append("\n");
        }
        weeksText.setText(sb.toString());
    }

    // ---------------------------------------------------------------- plates

    private void refreshBarButtons() {
        for (int i = 0; i < 2; i++) {
            boolean on = Math.abs(LiftLogic.BAR_KG[i] - barKg) < 0.01;
            barBtns[i].setTextColor(on ? 0xFF201010 : TEXT);
            barBtns[i].setBackground(bgDrawable(on ? ACCENT : DARK, 0, 10));
        }
    }

    private void updatePlates() {
        double target = parse(targetInput.getText().toString());
        if (target <= 0) {
            platesText.setTextColor(MUTED);
            platesText.setText("Masukkan target berat total, misalnya 100 kg.");
            return;
        }
        LiftLogic.PlateResult r = LiftLogic.plates(target, barKg);
        StringBuilder sb = new StringBuilder();
        sb.append("Target ").append(LiftLogic.kg(target)).append(" kg \u2022 bar ").append(LiftLogic.kg(barKg)).append(" kg\n");
        if (r.perSide.isEmpty()) {
            sb.append("Tanpa plat. Berat bar saja = ").append(LiftLogic.kg(r.closestTotal)).append(" kg");
            if (r.diff < 0) sb.append(" (target ").append(LiftLogic.kg(Math.abs(r.diff))).append(" kg di bawah berat bar).");
            platesText.setTextColor(GOLD);
            platesText.setText(sb.toString());
            return;
        }
        sb.append("Per sisi: ");
        for (int i = 0; i < r.perSide.size(); i++) {
            if (i > 0) sb.append(" + ");
            sb.append(LiftLogic.kg(r.perSide.get(i)));
        }
        sb.append(" kg\nTotal terpasang: ").append(LiftLogic.kg(r.closestTotal)).append(" kg");
        if (r.exact) {
            sb.append(" \u2014 pas!");
            platesText.setTextColor(TEXT);
        } else {
            sb.append("\nSelisih ").append(LiftLogic.kg(Math.abs(r.diff))).append(" kg ");
            if (r.diff > 0) sb.append("(kurang dari target). ");
            sb.append("Kombinasi plat yang ada tidak bisa pas ke target ini; pakai berat terdekat yang bisa dipasang.");
            platesText.setTextColor(GOLD);
        }
        platesText.setText(sb.toString());
    }

    // ---------------------------------------------------------------- log

    private void updateE1rm() {
        double w = parse(weightInput.getText().toString());
        int[] reps = new int[]{ (int) parse(r1Input.getText().toString()), (int) parse(r2Input.getText().toString()), (int) parse(r3Input.getText().toString()) };
        int best = 0;
        for (int r : reps) if (r > best && r <= 30) best = r;
        if (w > 0 && best > 0) {
            e1rmText.setText("Perkiraan 1RM (Epley): " + LiftLogic.kg(LiftLogic.epley1RM(w, best)) + " kg  (dari " + LiftLogic.kg(w) + " kg \u00d7 " + best + ")");
        } else {
            e1rmText.setText("");
        }
    }

    private void saveRecord() {
        double w = parse(weightInput.getText().toString());
        int a = (int) parse(r1Input.getText().toString());
        int b2 = (int) parse(r2Input.getText().toString());
        int c = (int) parse(r3Input.getText().toString());
        if (w <= 0 || a <= 0) {
            toast("Isi beban (kg) dan repetisi Set 1 dulu.");
            return;
        }
        if (a > 30 || b2 > 30 || c > 30) {
            toast("Repetisi maksimal 30.");
            return;
        }
        String note = noteInput.getText().toString().trim().replace(FLD_SEP, ' ').replace(REC_SEP, ' ');
        if (note.length() > 120) note = note.substring(0, 120);
        String date = new SimpleDateFormat("dd-MM-yyyy", Locale.US).format(new Date());
        String rec = LiftLogic.LIFTS[curLift] + FLD_SEP + date + FLD_SEP + LiftLogic.kg(w) + FLD_SEP
                + a + FLD_SEP + b2 + FLD_SEP + c + FLD_SEP + note;
        records.add(0, rec.split(String.valueOf(FLD_SEP), -1));
        if (records.size() > MAX_LOG) records.remove(records.size() - 1);
        persistRecords();
        weightInput.setText("");
        r1Input.setText("");
        r2Input.setText("");
        r3Input.setText("");
        noteInput.setText("");
        e1rmText.setText("");
        renderLog();
        toast("Latihan tersimpan.");
    }

    private void loadRecords() {
        records.clear();
        String all = prefs.getString("log", "");
        if (all.length() == 0) return;
        String[] parts = all.split(String.valueOf(REC_SEP));
        for (String p : parts) {
            if (p.length() == 0) continue;
            String[] f = p.split(String.valueOf(FLD_SEP), -1);
            if (f.length >= 7) records.add(f);
        }
    }

    private void persistRecords() {
        StringBuilder sb = new StringBuilder();
        for (String[] f : records) {
            if (sb.length() > 0) sb.append(REC_SEP);
            for (int i = 0; i < 7; i++) {
                if (i > 0) sb.append(FLD_SEP);
                sb.append(f[i]);
            }
        }
        prefs.edit().putString("log", sb.toString()).apply();
    }

    private void renderLog() {
        logBox.removeAllViews();
        logEmpty.setVisibility(records.isEmpty() ? View.VISIBLE : View.GONE);
        for (int i = 0; i < records.size(); i++) {
            final int idx = i;
            final String[] f = records.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setBackground(bgDrawable(DARK, 0, 10));
            row.setPadding(dp(12), dp(10), dp(12), dp(10));
            TextView l1 = tv(f[0] + "  \u2022  " + f[2] + " kg \u00d7 " + repsLabel(f), 15, TEXT, true);
            row.addView(l1);
            String extra = f[1];
            double w = parse(f[2]);
            int best = 0;
            for (int k = 3; k <= 5; k++) { int r = (int) parse(f[k]); if (r > best && r <= 30) best = r; }
            if (w > 0 && best > 0) extra += "  \u2022  e1RM \u2248 " + LiftLogic.kg(LiftLogic.epley1RM(w, best)) + " kg";
            TextView l2 = tv(extra, 12, MUTED, false);
            row.addView(l2, lp(0, dp(2), 0, 0));
            if (f.length > 6 && f[6].length() > 0) {
                row.addView(tv(f[6], 12, GOLD, false), lp(0, dp(3), 0, 0));
            }
            row.setLongClickable(true);
            row.setOnLongClickListener(new View.OnLongClickListener() {
                @Override public boolean onLongClick(View v) {
                    confirmDelete(idx);
                    return true;
                }
            });
            logBox.addView(row, lp(-1, -2, 0, dp(6)));
        }
    }

    private String repsLabel(String[] f) {
        StringBuilder sb = new StringBuilder(f[3]);
        if (parse(f[4]) > 0) sb.append("/").append(f[4]);
        if (parse(f[5]) > 0) sb.append("/").append(f[5]);
        return sb.toString();
    }

    private void confirmDelete(final int idx) {
        if (idx < 0 || idx >= records.size()) return;
        final String[] f = records.get(idx);
        new AlertDialog.Builder(this)
                .setTitle("Hapus catatan?")
                .setMessage(f[0] + " " + f[1] + " \u2022 " + f[2] + " kg \u00d7 " + repsLabel(f))
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dlg, int which) {
                        records.remove(idx);
                        persistRecords();
                        renderLog();
                    }
                })
                .show();
    }

    // ---------------------------------------------------------------- ui helpers

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(bgDrawable(CARD, 0xFF3A1F24, 16));
        c.setPadding(dp(14), dp(14), dp(14), dp(14));
        return c;
    }

    private void crack(LinearLayout c, String text) {
        TextView t = tv(text, 16, ACCENT, true);
        c.addView(t, lp(0, 0, 0, dp(8)));
    }

    private EditText numInput(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        e.setSingleLine(true);
        e.setTextSize(16);
        e.setTextColor(TEXT);
        e.setHintTextColor(MUTED);
        e.setBackground(bgDrawable(DARK, 0, 10));
        e.setPadding(dp(12), dp(8), dp(12), dp(8));
        return e;
    }

    private TextView tv(String text, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private GradientDrawable bgDrawable(int fill, int stroke, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(radius));
        if (stroke != 0) g.setStroke(dp(1), stroke);
        return g;
    }

    private LinearLayout.LayoutParams lp(int w, int h, int mt, int mb) { return lp(w, h, mt, mb, 0f); }

    private LinearLayout.LayoutParams lp(int w, int h, int mt, int mb, float weight) {
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(w < 0 ? ViewGroup.LayoutParams.MATCH_PARENT : (w == 0 ? 0 : dp(w)), h < 0 ? ViewGroup.LayoutParams.WRAP_CONTENT : dp(h));
        l.setMargins(0, dp(mt), 0, dp(mb));
        if (weight > 0) l.weight = weight;
        return l;
    }

    private int dp(float v) { return (int) (v * d + 0.5f); }

    private double parse(String s) {
        if (s == null) return 0;
        s = s.trim().replace(',', '.');
        if (s.isEmpty()) return 0;
        try { return Double.parseDouble(s); } catch (Exception e) { return 0; }
    }

    private void toast(String msg) {
        android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_SHORT).show();
    }
}