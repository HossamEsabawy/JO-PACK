package com.jopack.app.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.jopack.app.R;
import com.jopack.app.data.Item;

/**
 * Inventory screen: two sections, raw materials and finished product, each with its
 * own add/withdraw card and its own table.
 */
public class InventoryPage extends LinearLayout {

    private final StockPage rawPage;
    private final StockPage productPage;
    private final TextView tabRaw;
    private final TextView tabProduct;

    private boolean showingProduct = false;

    public InventoryPage(Context context) {
        super(context);
        setOrientation(VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.page_inventory, this, true);

        tabRaw = findViewById(R.id.tab_raw);
        tabProduct = findViewById(R.id.tab_product);
        FrameLayout container = findViewById(R.id.stock_container);

        rawPage = new StockPage(context, Item.KIND_RAW);
        productPage = new StockPage(context, Item.KIND_PRODUCT);
        container.addView(rawPage);
        container.addView(productPage);

        tabRaw.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                select(false);
            }
        });
        tabProduct.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                select(true);
            }
        });

        select(false);
    }

    private void select(boolean product) {
        showingProduct = product;
        rawPage.setVisibility(product ? GONE : VISIBLE);
        productPage.setVisibility(product ? VISIBLE : GONE);

        tabRaw.setBackgroundResource(product ? android.R.color.transparent : R.drawable.bg_segment_on);
        tabRaw.setTextColor(getContext().getColor(product ? R.color.primary : R.color.white));
        tabProduct.setBackgroundResource(product ? R.drawable.bg_segment_on : android.R.color.transparent);
        tabProduct.setTextColor(getContext().getColor(product ? R.color.white : R.color.primary));

        current().refresh();
    }

    public StockPage current() {
        return showingProduct ? productPage : rawPage;
    }

    public void refresh() {
        rawPage.refresh();
        productPage.refresh();
    }

    public void onScanResult(String contents) {
        current().onScanResult(contents);
    }

    public void launchScan() {
        current().launchScan();
    }
}
