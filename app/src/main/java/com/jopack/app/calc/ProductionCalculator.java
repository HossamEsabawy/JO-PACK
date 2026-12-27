package com.jopack.app.calc;

/**
 * Isolated production math. Every number the app shows in «حساب الإنتاج» comes from
 * here, so the linking rules Hossam explains are implemented in this one file without
 * touching any screen.
 *
 * Known so far (confirmed by Hossam, Dec 27 2026):
 *   GSM (grams per square metre) = density (g/cm3) x thickness (micron)
 *
 * Still open: how GSM and «الكمية المطلوبة للإنتاج» turn into the quantity needed
 * from each item. Until that arrives, calculate() returns ok=false and the UI shows
 * placeholders.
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
        public double gsm1;           // وزن المتر المربع للصنف الأول
        public double gsm2;           // وزن المتر المربع للصنف الثاني
        public double need1;          // الكمية المطلوبة من الصنف الأول
        public double need2;          // الكمية المطلوبة من الصنف الثاني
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
        r.error = "المعادلة لم تُحدد بعد";
        return r;
    }
}
