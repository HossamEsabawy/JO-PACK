package com.jopack.app.calc;

/**
 * Isolated production math. Every number the app will show in «حساب الإنتاج» comes
 * from here, so the linking rules Hossam explains later are implemented in this one
 * file without touching any screen.
 *
 * The formula is intentionally not fixed yet: the app shows the inputs and the two
 * result rows, and this method fills them in once the rule is known.
 */
public final class ProductionCalculator {

    public static class Input {
        public double thickness1;     // سمك الصنف الأول
        public double density1;       // كثافة الصنف الأول
        public double thickness2;     // سمك الصنف الثاني
        public double density2;       // كثافة الصنف الثاني
        public double productionQty;  // الكمية المطلوبة للإنتاج
    }

    public static class Result {
        public boolean ok;
        public String error = "";
        public double need1;          // الكمية المطلوبة من الصنف الأول
        public double need2;          // الكمية المطلوبة من الصنف الثاني
    }

    private ProductionCalculator() {
    }

    public static Result calculate(Input in) {
        Result r = new Result();
        r.error = "المعادلة لم تُحدد بعد";
        return r;
    }
}
