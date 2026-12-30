package com.jopack.app.ui;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.zxing.integration.android.IntentIntegrator;
import com.jopack.app.R;
import com.jopack.app.data.Item;
import com.jopack.app.data.Repository;

import java.util.List;

/**
 * One inventory section: raw materials or finished product.
 * Each section has its own add card and its own withdraw card over its own table.
 */
public class StockPage extends LinearLayout {

    public static final int REQUEST_CAMERA = 77;

    private final String kind;
    private final boolean product;

    private final InventoryAdapter adapter;
    private final ListView list;
    private final TextView empty;
    private final LinearLayout addForm;
    private final LinearLayout withdrawForm;
    private final TextView segAdd;
    private final TextView segWithdraw;

    private EditText fBarcode;
    private EditText fName;
    private EditText fType;
    private EditText fSize;
    private EditText fWeight;
    private EditText fMicron;
    private EditText fQty;
    private EditText scanTarget;
    private TextView codeHint;

    private TextView pickValue;
    private TextView pickMeta;
    private EditText codeSearch;
    private EditText wQty;
    private Item picked;

    public StockPage(Context context, String kind) {
        super(context);
        this.kind = kind;
        this.product = Item.KIND_PRODUCT.equals(kind);
        setOrientation(VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.page_stock, this, true);

        adapter = new InventoryAdapter(context, kind);
        list = findViewById(R.id.list);
        empty = findViewById(R.id.empty);
        addForm = findViewById(R.id.add_form);
        withdrawForm = findViewById(R.id.withdraw_form);
        segAdd = findViewById(R.id.seg_add);
        segWithdraw = findViewById(R.id.seg_withdraw);

        list.setAdapter(adapter);
        empty.setText(product ? R.string.inv_product_empty : R.string.inv_raw_empty);

        buildTableHeader();
        buildAddForm();
        buildWithdrawForm();

        segAdd.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                setMode(true);
            }
        });
        segWithdraw.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                setMode(false);
            }
        });

        setMode(true);
        refresh();
    }

    // ---------------------------------------------------------------- forms

    private void buildAddForm() {
        fBarcode = field(R.string.inv_barcode, android.text.InputType.TYPE_CLASS_TEXT);
        fName = field(R.string.inv_name, android.text.InputType.TYPE_CLASS_TEXT);

        LinearLayout barcodeRow = row();
        barcodeRow.addView(fBarcode, weight(1f, 0, 0));
        TextView scan = button(R.string.inv_scan, true);
        scan.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                scanTarget = fBarcode;
                beginScan();
            }
        });
        barcodeRow.addView(scan, wrap(8, 0));
        addForm.addView(barcodeRow, topMargin(8));

        codeHint = new TextView(getContext());
        codeHint.setTextSize(12f);
        codeHint.setTextColor(getContext().getColor(R.color.warn));
        codeHint.setVisibility(GONE);
        addForm.addView(codeHint, topMargin(6));

        addForm.addView(fName, topMargin(8));

        if (product) {
            fSize = field(R.string.inv_size, android.text.InputType.TYPE_CLASS_TEXT);
            fQty = field(R.string.inv_qty, android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
            LinearLayout row = row();
            row.addView(fSize, weight(1f, 0, 4));
            row.addView(fQty, weight(1f, 4, 0));
            addForm.addView(row, topMargin(8));
        } else {
            fType = field(R.string.inv_type, android.text.InputType.TYPE_CLASS_TEXT);
            fWeight = field(R.string.inv_weight, android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
            fMicron = field(R.string.inv_micron, android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
            fQty = field(R.string.inv_qty, android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
            addForm.addView(fType, topMargin(8));
            LinearLayout row = row();
            row.addView(fWeight, weight(1f, 0, 4));
            row.addView(fMicron, weight(1f, 4, 4));
            row.addView(fQty, weight(1f, 4, 0));
            addForm.addView(row, topMargin(8));
        }

        TextView save = button(R.string.inv_save, false);
        save.setBackgroundResource(R.drawable.bg_button);
        save.setTextColor(getContext().getColor(R.color.white));
        save.setGravity(Gravity.CENTER);
        save.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                save();
            }
        });
        addForm.addView(save, topMargin(10));
    }

    private void buildWithdrawForm() {
        LinearLayout picker = row();
        picker.setBackgroundResource(R.drawable.bg_field);
        picker.setPadding(dp(12), dp(10), dp(12), dp(10));
        picker.setClickable(true);
        picker.setFocusable(true);

        LinearLayout texts = new LinearLayout(getContext());
        texts.setOrientation(VERTICAL);
        TextView label = new TextView(getContext());
        label.setText(R.string.inv_pick_item);
        label.setTextColor(getContext().getColor(R.color.ink_soft));
        label.setTextSize(12f);
        texts.addView(label);

        pickValue = new TextView(getContext());
        pickValue.setText(R.string.inv_pick_hint);
        pickValue.setTextColor(getContext().getColor(R.color.ink));
        pickValue.setTextSize(16f);
        texts.addView(pickValue);

        pickMeta = new TextView(getContext());
        pickMeta.setTextColor(getContext().getColor(R.color.ink_faint));
        pickMeta.setTextSize(12f);
        pickMeta.setVisibility(GONE);
        texts.addView(pickMeta);

        picker.addView(texts, weight(1f, 0, 0));
        TextView arrow = new TextView(getContext());
        arrow.setText("▾");
        arrow.setTextColor(getContext().getColor(R.color.primary));
        arrow.setTextSize(20f);
        picker.addView(arrow, wrap(10, 0));
        picker.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                openPicker();
            }
        });
        withdrawForm.addView(picker, topMargin(8));

        codeSearch = field(R.string.inv_search_code, android.text.InputType.TYPE_CLASS_TEXT);
        TextView searchBtn = button(R.string.inv_search, true);
        searchBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                searchByCode();
            }
        });
        LinearLayout searchRow = row();
        searchRow.addView(codeSearch, weight(1f, 0, 0));
        searchRow.addView(searchBtn, wrap(8, 0));
        withdrawForm.addView(searchRow, topMargin(8));

        wQty = field(R.string.inv_withdraw_qty, android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        withdrawForm.addView(wQty, topMargin(8));

        TextView confirm = button(R.string.inv_withdraw_confirm, false);
        confirm.setBackgroundResource(R.drawable.bg_button);
        confirm.setTextColor(getContext().getColor(R.color.white));
        confirm.setGravity(Gravity.CENTER);
        confirm.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                doWithdraw();
            }
        });
        withdrawForm.addView(confirm, topMargin(10));
    }

    private void buildTableHeader() {
        LinearLayout header = findViewById(R.id.table_header);
        header.removeAllViews();
        if (product) {
            header.addView(headerCell(R.string.col_barcode, 1.5f));
            header.addView(headerCell(R.string.col_name, 1.6f));
            header.addView(headerCell(R.string.col_size, 1f));
            header.addView(headerCell(R.string.col_qty, 1f));
        } else {
            header.addView(headerCell(R.string.col_barcode, 1.4f));
            header.addView(headerCell(R.string.col_name, 1.5f));
            header.addView(headerCell(R.string.col_type, 1.0f));
            header.addView(headerCell(R.string.col_weight, 0.85f));
            header.addView(headerCell(R.string.col_micron, 0.85f));
            header.addView(headerCell(R.string.col_qty, 0.9f));
        }
    }

    // ---------------------------------------------------------------- actions

    private void setMode(boolean add) {
        addForm.setVisibility(add ? VISIBLE : GONE);
        withdrawForm.setVisibility(add ? GONE : VISIBLE);
        segAdd.setBackgroundResource(add ? R.drawable.bg_segment_on : android.R.color.transparent);
        segAdd.setTextColor(getContext().getColor(add ? R.color.white : R.color.primary));
        segWithdraw.setBackgroundResource(add ? android.R.color.transparent : R.drawable.bg_segment_on);
        segWithdraw.setTextColor(getContext().getColor(add ? R.color.primary : R.color.white));
    }

    private void save() {
        Repository repo = Repository.get();
        if (repo == null) {
            return;
        }
        String barcode = fBarcode.getText().toString().trim();
        String name = fName.getText().toString().trim();
        if (codeHint != null) {
            codeHint.setVisibility(GONE);
        }
        if (barcode.isEmpty()) {
            Toast.makeText(getContext(), R.string.toast_barcode_required, Toast.LENGTH_SHORT).show();
            fBarcode.requestFocus();
            return;
        }
        if (name.isEmpty()) {
            Toast.makeText(getContext(), R.string.toast_name_required, Toast.LENGTH_SHORT).show();
            fName.requestFocus();
            return;
        }

        Item item = new Item();
        item.kind = kind;
        item.barcode = barcode;
        item.name = name;
        item.qty = parse(fQty);
        if (product) {
            item.size = fSize.getText().toString().trim();
        } else {
            item.type = fType.getText().toString().trim();
            item.weight = fWeight.getText().toString().trim();
            item.micron = fMicron.getText().toString().trim();
        }

        long id = repo.addItem(item);
        if (id < 0) {
            Toast.makeText(getContext(), R.string.toast_duplicate, Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(getContext(), R.string.toast_saved, Toast.LENGTH_SHORT).show();
        fBarcode.setText("");
        fName.setText("");
        fQty.setText("");
        if (product) {
            fSize.setText("");
        } else {
            fType.setText("");
            fWeight.setText("");
            fMicron.setText("");
        }
        // The same code may exist in the other section; say so instead of refusing.
        Item other = repo.findByBarcodeOtherSection(barcode, kind);
        if (other != null && codeHint != null) {
            codeHint.setText(getContext().getString(R.string.inv_code_other,
                    getContext().getString(product ? R.string.stock_tab_raw : R.string.stock_tab_product)));
            codeHint.setVisibility(VISIBLE);
        }

        fBarcode.requestFocus();
        refresh();
    }

    private void openPicker() {
        Repository repo = Repository.get();
        if (repo == null) {
            return;
        }
        final List<Item> items = repo.items(kind);
        if (items.isEmpty()) {
            Toast.makeText(getContext(), R.string.tables_no_items, Toast.LENGTH_SHORT).show();
            return;
        }
        final String[] names = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            names[i] = items.get(i).name + " — " + items.get(i).barcode;
        }
        new AlertDialog.Builder(getContext())
                .setTitle(R.string.inv_pick_item)
                .setItems(names, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        select(items.get(which));
                    }
                })
                .show();
    }

    private void searchByCode() {
        Repository repo = Repository.get();
        if (repo == null) {
            return;
        }
        String code = codeSearch.getText().toString().trim();
        if (code.isEmpty()) {
            Toast.makeText(getContext(), R.string.toast_barcode_required, Toast.LENGTH_SHORT).show();
            return;
        }
        Item found = repo.findByBarcode(code, kind);
        if (found == null) {
            Toast.makeText(getContext(), R.string.inv_not_found, Toast.LENGTH_SHORT).show();
            return;
        }
        select(found);
    }

    private void select(Item item) {
        picked = item;
        pickValue.setText(item.name);
        String info = product
                ? (item.size == null || item.size.isEmpty() ? "" : getContext().getString(R.string.inv_size) + " " + item.size + " · ")
                : (item.type == null || item.type.isEmpty() ? "" : item.type + " · ");
        pickMeta.setText(info + getContext().getString(R.string.inv_current_qty, Repository.trimNumber(item.qty)));
        pickMeta.setVisibility(VISIBLE);
        pickValue.setTextColor(getContext().getColor(R.color.ink));
    }

    private void doWithdraw() {
        Repository repo = Repository.get();
        if (repo == null) {
            return;
        }
        if (picked == null) {
            Toast.makeText(getContext(), R.string.inv_pick_required, Toast.LENGTH_SHORT).show();
            return;
        }
        double amount = parse(wQty);
        if (amount <= 0) {
            Toast.makeText(getContext(), R.string.inv_withdraw_qty_required, Toast.LENGTH_SHORT).show();
            return;
        }
        repo.withdraw(picked.id, amount);
        Toast.makeText(getContext(), R.string.inv_withdraw_done, Toast.LENGTH_SHORT).show();
        wQty.setText("");
        codeSearch.setText("");
        Item updated = repo.findById(picked.id);
        if (updated != null) {
            select(updated);
        }
        refresh();
    }

    // ---------------------------------------------------------------- scanning

    public void beginScan() {
        Context ctx = getContext();
        if (!(ctx instanceof Activity)) {
            return;
        }
        if (ctx.checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ((Activity) ctx).requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA);
            return;
        }
        launchScan();
    }

    public void launchScan() {
        Context ctx = getContext();
        if (!(ctx instanceof Activity)) {
            return;
        }
        try {
            IntentIntegrator integrator = new IntentIntegrator((Activity) ctx);
            integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES);
            integrator.setPrompt(getContext().getString(R.string.scan_prompt));
            integrator.setBeepEnabled(false);
            integrator.setOrientationLocked(false);
            integrator.initiateScan();
        } catch (Exception e) {
            Toast.makeText(ctx, R.string.toast_scan_unavailable, Toast.LENGTH_SHORT).show();
        }
    }

    public void onScanResult(String contents) {
        if (contents == null || contents.trim().isEmpty()) {
            return;
        }
        if (scanTarget != null) {
            scanTarget.setText(contents.trim());
        }
    }

    // ---------------------------------------------------------------- helpers

    public void refresh() {
        Repository repo = Repository.get();
        if (repo == null) {
            return;
        }
        List<Item> items = repo.items(kind);
        adapter.setData(items);
        empty.setVisibility(items.isEmpty() ? VISIBLE : GONE);
    }

    private EditText field(int hint, int inputType) {
        EditText e = new EditText(getContext());
        e.setHint(hint);
        e.setTextSize(16f);
        e.setInputType(inputType);
        e.setSingleLine(true);
        e.setBackgroundResource(R.drawable.bg_field);
        e.setPadding(dp(12), dp(10), dp(12), dp(10));
        e.setMinHeight(dp(46));
        e.setTextColor(getContext().getColor(R.color.ink));
        e.setHintTextColor(getContext().getColor(R.color.ink_faint));
        return e;
    }

    private TextView button(int text, boolean ghost) {
        TextView b = new TextView(getContext());
        b.setText(text);
        b.setTextSize(15f);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(46));
        b.setMinWidth(dp(64));
        b.setPadding(dp(14), dp(10), dp(14), dp(10));
        b.setBackgroundResource(ghost ? R.drawable.bg_button_ghost : R.drawable.bg_button);
        b.setTextColor(getContext().getColor(ghost ? R.color.primary : R.color.white));
        return b;
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(getContext());
        r.setOrientation(HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        return r;
    }

    private TextView headerCell(int text, float weight) {
        TextView t = new TextView(getContext());
        t.setText(text);
        t.setTextSize(13f);
        t.setTextColor(getContext().getColor(R.color.ink_soft));
        t.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight));
        return t;
    }

    private LinearLayout.LayoutParams weight(float w, int startDp, int endDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, w);
        lp.setMarginStart(dp(startDp));
        lp.setMarginEnd(dp(endDp));
        return lp;
    }

    private LinearLayout.LayoutParams wrap(int startDp, int endDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginStart(dp(startDp));
        lp.setMarginEnd(dp(endDp));
        return lp;
    }

    private LinearLayout.LayoutParams topMargin(int dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(dp);
        return lp;
    }

    private double parse(EditText field) {
        if (field == null) {
            return 0d;
        }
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

    private int dp(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }
}
