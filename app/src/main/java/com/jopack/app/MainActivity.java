package com.jopack.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.jopack.app.data.Repository;
import com.jopack.app.ui.HomePage;
import com.jopack.app.ui.InventoryPage;
import com.jopack.app.ui.TablesPage;

public class MainActivity extends BaseActivity {

    private HomePage homePage;
    private InventoryPage inventoryPage;
    private TablesPage tablesPage;

    private View[] indicators;
    private TextView[] labels;
    private View[] tabs;
    private int current = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Repository.init(getApplicationContext());
        setContentView(R.layout.activity_main);

        FrameLayout content = findViewById(R.id.content);
        homePage = new HomePage(this);
        inventoryPage = new InventoryPage(this);
        tablesPage = new TablesPage(this);
        content.addView(homePage);
        content.addView(inventoryPage);
        content.addView(tablesPage);

        indicators = new View[]{findViewById(R.id.ind_home), findViewById(R.id.ind_inventory), findViewById(R.id.ind_tables)};
        labels = new TextView[]{findViewById(R.id.lbl_home), findViewById(R.id.lbl_inventory), findViewById(R.id.lbl_tables)};
        tabs = new View[]{findViewById(R.id.tab_home), findViewById(R.id.tab_inventory), findViewById(R.id.tab_tables)};

        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            tabs[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    select(index);
                }
            });
        }

        select(0);
    }

    private void select(int index) {
        if (index == current) {
            return;
        }
        current = index;
        homePage.setVisibility(index == 0 ? View.VISIBLE : View.GONE);
        inventoryPage.setVisibility(index == 1 ? View.VISIBLE : View.GONE);
        tablesPage.setVisibility(index == 2 ? View.VISIBLE : View.GONE);

        for (int i = 0; i < tabs.length; i++) {
            boolean active = i == index;
            indicators[i].setVisibility(active ? View.VISIBLE : View.INVISIBLE);
            labels[i].setTextColor(getColor(active ? R.color.primary : R.color.ink_soft));
            labels[i].getPaint().setFakeBoldText(active);
            labels[i].invalidate();
        }

        if (index == 0) {
            homePage.refresh();
        } else if (index == 1) {
            inventoryPage.refresh();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (homePage != null && current == 0) {
            homePage.refresh();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == com.jopack.app.ui.StockPage.REQUEST_CAMERA && grantResults.length > 0
                && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            inventoryPage.launchScan();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (inventoryPage != null) {
                inventoryPage.onScanResult(result.getContents());
            }
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }
}
