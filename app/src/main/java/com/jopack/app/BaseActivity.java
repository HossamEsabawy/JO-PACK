package com.jopack.app;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;

import java.util.Locale;

/** Keeps the whole app in Arabic with a right-to-left layout, whatever the device language. */
public abstract class BaseActivity extends Activity {

    @Override
    protected void attachBaseContext(Context base) {
        Locale ar = new Locale("ar", "EG");
        Locale.setDefault(ar);
        Configuration cfg = new Configuration(base.getResources().getConfiguration());
        cfg.setLocale(ar);
        cfg.setLayoutDirection(ar);
        super.attachBaseContext(base.createConfigurationContext(cfg));
    }
}
