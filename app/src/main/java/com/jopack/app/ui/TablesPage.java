package com.jopack.app.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.jopack.app.R;
import com.jopack.app.calc.ProductionCalculator;

public class TablesPage extends FrameLayout {

    private final EditText name1;
    private final EditText name2;
    private final EditText thick1;
    private final EditText thick2;
    private final EditText density1;
    private final EditText density2;
    private final EditText finalQty;
    private final EditText output;
    private final TextView need1;
    private final TextView need2;

    public TablesPage(Context context) {
        super(context);
        LayoutInflater.from(context).inflate(R.layout.page_tables, this, true);

        name1 = findViewById(R.id.p_name1);
        name2 = findViewById(R.id.p_name2);
        thick1 = findViewById(R.id.p_thick1);
        thick2 = findViewById(R.id.p_thick2);
        density1 = findViewById(R.id.p_density1);
        density2 = findViewById(R.id.p_density2);
        finalQty = findViewById(R.id.p_final_qty);
        output = findViewById(R.id.p_output);
        need1 = findViewById(R.id.p_need1);
        need2 = findViewById(R.id.p_need2);

        findViewById(R.id.p_calc).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                calculate();
            }
        });
    }

    private void calculate() {
        ProductionCalculator.Input in = new ProductionCalculator.Input();
        in.thickness1 = parse(thick1);
        in.thickness2 = parse(thick2);
        in.density1 = parse(density1);
        in.density2 = parse(density2);
        in.finalQty = parse(finalQty);
        in.output = parse(output);

        ProductionCalculator.Result r = ProductionCalculator.calculate(in);
        if (!r.ok) {
            need1.setText("—");
            need2.setText("—");
            Toast.makeText(getContext(), r.error, Toast.LENGTH_SHORT).show();
            return;
        }
        need1.setText(ProductionCalculator.formatKg(r.need1Kg));
        need2.setText(ProductionCalculator.formatKg(r.need2Kg));
    }

    private double parse(EditText field) {
        String raw = field.getText().toString().trim().replace(",", ".");
        if (raw.isEmpty()) {
            return 0d;
        }
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            return 0d;
        }
    }
}
