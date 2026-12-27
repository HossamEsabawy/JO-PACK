package com.jopack.app.calc;

import java.util.Locale;

/**
 * Isolated production math. Every number the app computes for «حساب الإنتاج» comes
 * from here, so the linking rules Hossam will describe later are implemented in one
 * place without touching any screen.
 *
 * Provisional model (stage 1), to be replaced once he explains how the tables link:
 *   grammage of a layer (g/m2) = thickness (micron) x density (g/cm3)
 *   finished product = two layers, one per item
 *   final quantity is treated as kilograms
 *   output, when given, is treated as a yield percentage
 *   needed weight of each item = area x its own grammage, in kilograms
 */
public final class ProductionCalculator {

    public static class Input {
        public double thickness1;   // micron
        public double density1;     // g/cm3
        public double thickness2;   // micron
        public double density2;     // g/cm3
        public double finalQty;     // kilograms
        public double output;       // yield percent, 0 when not given
    }

    public static class Result {
        public boolean ok;
        public String error = "";
        public double areaM2;
        public double need1Kg;
        public double need2Kg;
    }

    private ProductionCalculator() {
    }

    public static Result calculate(Input in) {
        Result r = new Result();

        if (in.thickness1 <= 0 && in.thickness2 <= 0) {
            r.error = "أدخل السمك والكثافة للصنف الأول أو الثاني";
            return r;
        }
        if (in.finalQty <= 0) {
            r.error = "أدخل الكمية المطلوبة للمنتج النهائي";
            return r;
        }

        double g1 = in.thickness1 > 0 ? in.thickness1 * Math.max(in.density1, 0d) : 0d;
        double g2 = in.thickness2 > 0 ? in.thickness2 * Math.max(in.density2, 0d) : 0d;
        double totalG = g1 + g2;

        if (totalG <= 0) {
            r.error = "أدخل الكثافة للصنف";
            return r;
        }

        double qty = in.finalQty;
        if (in.output > 0 && in.output <= 100) {
            qty = qty * 100d / in.output;
        }

        double area = qty * 1000d / totalG;   // square metres
        r.areaM2 = area;
        r.need1Kg = area * g1 / 1000d;
        r.need2Kg = area * g2 / 1000d;
        r.ok = true;
        return r;
    }

    public static String formatKg(double kg) {
        if (kg <= 0) {
            return "—";
        }
        return String.format(Locale.US, "%.2f كجم", kg);
    }
}
