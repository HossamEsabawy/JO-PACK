package com.jopack.app.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.jopack.app.R;
import com.jopack.app.data.ProdItem;
import com.jopack.app.calc.ProductionCalculator;
import com.jopack.app.data.Repository;

import java.util.List;

/**
 * Business tables. One add card with a segmented control picks which of the two
 * dropdowns (الصنف الأول / الصنف الثاني) the new item belongs to.
 */
public class TablesPage extends FrameLayout {

    private static final int SLOT_1 = 1;
    private static final int SLOT_2 = 2;

    private final EditText aName;
    private final EditText aDensity;
    private final EditText aThick;
    private final TextView seg1;
    private final TextView seg2;
    private final TextView dd1Value;
    private final TextView dd1Meta;
    private final TextView dd2Value;
    private final TextView dd2Meta;
    private final EditText qtyField;
    private final TextView need1View;
    private final TextView need2View;
    private final TextView hintView;

    private int targetSlot = SLOT_1;
    private ProdItem selected1;
    private ProdItem selected2;

    public TablesPage(Context context) {
        super(context);
        LayoutInflater.from(context).inflate(R.layout.page_tables, this, true);

        aName = findViewById(R.id.a_name);
        aDensity = findViewById(R.id.a_density);
        aThick = findViewById(R.id.a_thick);
        seg1 = findViewById(R.id.seg1);
        seg2 = findViewById(R.id.seg2);
        dd1Value = findViewById(R.id.dd1_value);
        dd1Meta = findViewById(R.id.dd1_meta);
        dd2Value = findViewById(R.id.dd2_value);
        dd2Meta = findViewById(R.id.dd2_meta);
        qtyField = findViewById(R.id.q_qty);
        need1View = findViewById(R.id.r_need1);
        need2View = findViewById(R.id.r_need2);
        hintView = findViewById(R.id.calc_hint);

        findViewById(R.id.a_add).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                addItem(targetSlot, aName, aDensity, aThick);
            }
        });
        seg1.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                setTargetSlot(SLOT_1);
            }
        });
        seg2.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                setTargetSlot(SLOT_2);
            }
        });
        findViewById(R.id.dd1).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                openPicker(SLOT_1);
            }
        });
        findViewById(R.id.dd2).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                openPicker(SLOT_2);
            }
        });
        qtyField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                recalc();
            }
        });
    }

    private void setTargetSlot(int slot) {
        targetSlot = slot;
        boolean first = slot == SLOT_1;
        seg1.setBackgroundResource(first ? R.drawable.bg_segment_on : android.R.color.transparent);
        seg1.setTextColor(getContext().getColor(first ? R.color.white : R.color.primary));
        seg2.setBackgroundResource(first ? android.R.color.transparent : R.drawable.bg_segment_on);
        seg2.setTextColor(getContext().getColor(first ? R.color.primary : R.color.white));
    }

    private void addItem(int slot, EditText nameField, EditText densityField, EditText thickField) {
        Repository repo = Repository.get();
        if (repo == null) {
            return;
        }
        String name = nameField.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(getContext(), R.string.tables_name_required, Toast.LENGTH_SHORT).show();
            nameField.requestFocus();
            return;
        }

        double density = parse(densityField);
        double thickness = parse(thickField);
        repo.addProdItem(slot, name, density, thickness);

        nameField.setText("");
        densityField.setText("");
        thickField.setText("");

        Toast.makeText(getContext(), R.string.tables_saved, Toast.LENGTH_SHORT).show();

        // Select what was just added in its own dropdown.
        List<ProdItem> items = repo.prodItems(slot);
        if (!items.isEmpty()) {
            select(slot, items.get(items.size() - 1));
        }
    }

    private void openPicker(final int slot) {
        Repository repo = Repository.get();
        if (repo == null) {
            return;
        }
        final List<ProdItem> items = repo.prodItems(slot);
        if (items.isEmpty()) {
            Toast.makeText(getContext(), R.string.tables_no_items, Toast.LENGTH_SHORT).show();
            return;
        }
        final String[] names = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            names[i] = items.get(i).name;
        }
        new AlertDialog.Builder(getContext())
                .setTitle(R.string.tables_pick_title)
                .setItems(names, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        select(slot, items.get(which));
                    }
                })
                .show();
    }

    private void select(int slot, ProdItem item) {
        String meta = getContext().getString(R.string.tables_meta,
                Repository.trimNumber(item.density), Repository.trimNumber(item.thickness));
        if (slot == SLOT_1) {
            selected1 = item;
            dd1Value.setText(item.name);
            dd1Meta.setText(meta);
            dd1Meta.setVisibility(VISIBLE);
        } else {
            selected2 = item;
            dd2Value.setText(item.name);
            dd2Meta.setText(meta);
            dd2Meta.setVisibility(VISIBLE);
        }
        recalc();
    }

    /** Live result: share of each item x the production quantity. */
    private void recalc() {
        double qty = parse(qtyField);
        if (qty <= 0) {
            need1View.setText("—");
            need2View.setText("—");
            hintView.setVisibility(GONE);
            return;
        }
        if (selected1 == null || selected2 == null) {
            need1View.setText("—");
            need2View.setText("—");
            hintView.setText(R.string.tables_need_both);
            hintView.setVisibility(VISIBLE);
            return;
        }

        ProductionCalculator.Input in = new ProductionCalculator.Input();
        in.density1 = selected1.density;
        in.thickness1 = selected1.thickness;
        in.density2 = selected2.density;
        in.thickness2 = selected2.thickness;
        in.productionQty = qty;

        ProductionCalculator.Result r = ProductionCalculator.calculate(in);
        if (!r.ok) {
            need1View.setText("—");
            need2View.setText("—");
            hintView.setText(r.error);
            hintView.setVisibility(VISIBLE);
            return;
        }

        hintView.setVisibility(GONE);
        need1View.setText(ProductionCalculator.formatKg(r.need1) + " · " + ProductionCalculator.formatShare(r.share1));
        need2View.setText(ProductionCalculator.formatKg(r.need2) + " · " + ProductionCalculator.formatShare(r.share2));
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
