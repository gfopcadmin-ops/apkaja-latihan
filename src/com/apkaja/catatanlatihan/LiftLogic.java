package com.apkaja.catatanlatihan;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Perhitungan program 5/3/1, plat barbel, dan perkiraan 1RM (murni Java). */
public class LiftLogic {

    public static final String[] LIFTS = {"Squat", "Bench Press", "Deadlift", "Overhead Press"};
    public static final String[] LIFTS_SHORT = {"Squat", "Bench", "Deadlift", "OHP"};

    /** persentase dari Training Max untuk 3 set kerja tiap minggu */
    public static final double[][] PCT = {
            {65, 75, 85},
            {70, 80, 90},
            {75, 85, 95},
            {40, 50, 60}
    };
    public static final String[][] REPS = {
            {"5", "5", "5+"},
            {"3", "3", "3+"},
            {"5", "3", "1+"},
            {"5", "5", "5"}
    };
    public static final String[] WEEK_NAME = {
            "Minggu 1 \u2014 5/5/5+",
            "Minggu 2 \u2014 3/3/3+",
            "Minggu 3 \u2014 5/3/1+",
            "Minggu 4 \u2014 Deload (ringan)"
    };
    public static final double[] WARMUP_PCT = {40, 50, 60};
    public static final String[] WARMUP_REPS = {"5", "5", "3"};

    public static final double[] PLATES = {25, 20, 15, 10, 5, 2.5, 1.25};
    public static final double[] BAR_KG = {20, 15};

    public static double round25(double kg) { return Math.round(kg / 2.5) * 2.5; }

    public static double setWeight(double tm, double pct) { return round25(tm * pct / 100.0); }

    public static double[] weekWeights(double tm, int week) {
        double[] out = new double[3];
        for (int i = 0; i < 3; i++) out[i] = setWeight(tm, PCT[week][i]);
        return out;
    }

    public static double[] warmWeights(double tm) {
        double[] out = new double[3];
        for (int i = 0; i < 3; i++) out[i] = setWeight(tm, WARMUP_PCT[i]);
        return out;
    }

    public static class PlateResult {
        public final List<Double> perSide = new ArrayList<Double>();
        public double closestTotal = 0;
        public double diff = 0; // target - closest (positif = kurang, negatif = di bawah berat bar)
        public boolean exact = false;
    }

    public static PlateResult plates(double targetKg, double barKg) {
        PlateResult r = new PlateResult();
        double perSide = (targetKg - barKg) / 2.0;
        if (perSide < -1e-9) {
            r.closestTotal = barKg;
            r.diff = targetKg - barKg;
            r.exact = false;
            return r;
        }
        double rem = perSide;
        for (double p : PLATES) {
            while (rem >= p - 1e-9) {
                r.perSide.add(p);
                rem -= p;
            }
        }
        double per = 0;
        for (double p : r.perSide) per += p;
        r.closestTotal = barKg + 2 * per;
        r.diff = targetKg - r.closestTotal;
        r.exact = Math.abs(r.diff) < 0.005;
        return r;
    }

    /** Perkiraan 1RM rumus Epley. */
    public static double epley1RM(double weight, int reps) {
        if (reps <= 1) return weight;
        if (weight <= 0 || reps <= 0) return 0;
        return weight * (1.0 + reps / 30.0);
    }

    public static String num(double v, int decimals) {
        return String.format(new Locale("id", "ID"), "%." + decimals + "f", v);
    }

    /** berat tanpa desimal nol: 80,0 -> "80"; 82,5 -> "82,5" */
    public static String kg(double v) {
        double r = Math.round(v * 100.0) / 100.0;
        if (Math.abs(r - Math.rint(r)) < 1e-6) return String.valueOf((long) Math.rint(r));
        return num(r, 2).replaceAll("0$", "").replaceAll(",$", "");
    }
}