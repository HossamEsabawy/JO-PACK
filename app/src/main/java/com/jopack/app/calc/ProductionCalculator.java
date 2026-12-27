package com.jopack.app.calc;

import java.util.Locale;

/**
 * Isolated production math. Every number the app shows in «حساب الإنتاج» comes from
 * here, so any change to the linking rules happens in this one file.
 *
 * Rule (from Hossam, Dec 27 2026):
 *   GSM of an item      = density x thickness
 *   total GSM           = GSM1 + GSM2
 *   share of an item    = its GSM / total GSM
 *   quantity of an item = share x الكمية المطلوبة للإنتاج
 *
 * Example: GSM 20 and 30 -> total 50 -> 40% and 60% -> production 1000 -> 400 and 600.
 *
 * «الكمية المطلوبة للإنتاج» is in kilograms (confirmed by Hossam, Dec 27 2026), so
 * each result is kilograms too.
 */
public final class ProductionCalculator {

    public static class Input {
        public double thickness1;     // سمك الصنف الأول (ميكرون)
        public double density1;       // كثافة الصنف الأول
        public double thickness2;     // سمك الصنف الثاني (ميكرون)
        public double density2;       // كثافة الصنف الثاني
        public double productionQty;  // الكمية المطلوبة للإنتاج
    }

    public static class Result {
        public boolean ok;
        public String error = "";
        public double gsm1;
        public double gsm2;
        public double share1;         // 0..1
        public double share2;         // 0..1
        public double need1;
        public double need2;
    }

    private ProductionCalculator() {
    }

    /** GSM = density x thickness. */
    public static double gsm(double density, double thicknessMicron) {
        if (density <= 0 || thicknessMicron <= 0) {
            return 0d;
        }
        return density * thicknessMicron;
    }

    public static Result calculate(Input in) {
        Result r = new Result();
        r.gsm1 = gsm(in.density1, in.thickness1);
        r.gsm2 = gsm(in.density2, in.thickness2);

        double total = r.gsm1 + r.gsm2;
        if (total <= 0) {
            r.error = "أدخل الكثافة والسمك للصنفين";
            return r;
        }
        if (in.productionQty <= 0) {
            r.error = "أدخل الكمية المطلوبة للإنتاج";
            return r;
        }

        r.share1 = r.gsm1 / total;
        r.share2 = r.gsm2 / total;
        r.need1 = r.share1 * in.productionQty;
        r.need2 = r.share2 * in.productionQty;
        r.ok = true;
        return r;
    }

    /** Two decimals, as kilograms. 400 -> "400.00 كجم", 433.333 -> "433.33 كجم" */
    public static String formatKg(double value) {
        return String.format(Locale.US, "%.2f كجم", value);
    }

    /** 0.4 -> "40%" */
    public static String formatShare(double share) {
        return String.format(Locale.US, "%d%%", Math.round(share * 100d));
    }
}
