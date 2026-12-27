package com.jopack.app.ui;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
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

public class InventoryPage extends LinearLayout {

    private final EditText fBarcode;
    private final EditText fName;
    private final EditText fType;
    private final EditText fWeight;
    private final EditText fMicron;
    private final EditText fQty;
    private final EditText fMinQty;
    private final LinearLayout form;
    private final TextView cardToggle;
    private final TextView empty;
    private final ListView list;
    private final InventoryAdapter adapter;

    private boolean expanded = true;

    public InventoryPage(Context context) {
        super(context);
        setOrientation(VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.page_inventory, this, true);

        fBarcode = findViewById(R.id.f_barcode);
        fName = findViewById(R.id.f_name);
        fType = findViewById(R.id.f_type);
        fWeight = findViewById(R.id.f_weight);
        fMicron = findViewById(R.id.f_micron);
        fQty = findViewById(R.id.f_qty);
        fMinQty = findViewById(R.id.f_min_qty);
        form = findViewById(R.id.form);
        cardToggle = findViewById(R.id.card_toggle);
        empty = findViewById(R.id.empty);
        list = findViewById(R.id.list);

        adapter = new InventoryAdapter(context);
        list.setAdapter(adapter);

        cardToggle.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                setExpanded(!expanded);
            }
        });

        findViewById(R.id.btn_scan).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                startScan();
            }
        });

        findViewById(R.id.btn_save).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                save();
            }
        });

        refresh();
    }

    private void setExpanded(boolean value) {
        expanded = value;
        form.setVisibility(value ? VISIBLE : GONE);
        cardToggle.setText(value ? R.string.inv_close : R.string.inv_open);
    }

    public static final int REQUEST_CAMERA = 77;

    /** Asks for the camera permission when needed, then opens the scanner. */
    public void startScan() {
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

    /** Opens the barcode scanner. Call only when the camera permission is granted. */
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

    /** Called by the host activity when the scanner returns. */
    public void onScanResult(String contents) {
        if (contents == null || contents.trim().isEmpty()) {
            return;
        }
        setExpanded(true);
        fBarcode.setText(contents.trim());
        fName.requestFocus();
    }

    private void save() {
        Repository repo = Repository.get();
        if (repo == null) {
            return;
        }
        String barcode = fBarcode.getText().toString().trim();
        String name = fName.getText().toString().trim();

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
        item.barcode = barcode;
        item.name = name;
        item.type = fType.getText().toString().trim();
        item.weight = fWeight.getText().toString().trim();
        item.micron = fMicron.getText().toString().trim();
        item.qty = parse(fQty);
        item.minQty = parse(fMinQty);

        long id = repo.addItem(item);
        if (id < 0) {
            Toast.makeText(getContext(), R.string.toast_duplicate, Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(getContext(), R.string.toast_saved, Toast.LENGTH_SHORT).show();
        fBarcode.setText("");
        fName.setText("");
        fType.setText("");
        fWeight.setText("");
        fMicron.setText("");
        fQty.setText("");
        fMinQty.setText("");
        fBarcode.requestFocus();

        InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(getWindowToken(), 0);
        }
        refresh();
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

    public void refresh() {
        Repository repo = Repository.get();
        if (repo == null) {
            return;
        }
        List<Item> items = repo.items();
        adapter.setData(items);
        empty.setVisibility(items.isEmpty() ? VISIBLE : GONE);
        if (items.isEmpty()) {
            setExpanded(true);
        }
    }
}
