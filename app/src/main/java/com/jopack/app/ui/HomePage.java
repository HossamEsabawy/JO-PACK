package com.jopack.app.ui;

import android.content.Context;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.jopack.app.R;
import com.jopack.app.data.Item;
import com.jopack.app.data.Operation;
import com.jopack.app.data.Repository;

import java.util.List;

public class HomePage extends FrameLayout {

    private final LinearLayout recentContainer;
    private final LinearLayout lowContainer;
    private final TextView recentEmpty;
    private final TextView lowEmpty;
    private final LayoutInflater inflater;

    public HomePage(Context context) {
        super(context);
        inflater = LayoutInflater.from(context);
        addView(inflater.inflate(R.layout.page_home, this, false));
        recentContainer = findViewById(R.id.recent_container);
        lowContainer = findViewById(R.id.low_container);
        recentEmpty = findViewById(R.id.recent_empty);
        lowEmpty = findViewById(R.id.low_empty);
        refresh();
    }

    public void refresh() {
        Repository repo = Repository.get();
        if (repo == null) {
            return;
        }

        List<Operation> ops = repo.recentOps(8);
        recentContainer.removeAllViews();
        recentEmpty.setVisibility(ops.isEmpty() ? VISIBLE : GONE);
        for (Operation op : ops) {
            recentContainer.addView(opCard(op));
        }

        List<Item> low = repo.lowStock();
        lowContainer.removeAllViews();
        lowEmpty.setVisibility(low.isEmpty() ? VISIBLE : GONE);
        for (Item it : low) {
            lowContainer.addView(lowCard(it));
        }
    }

    private View opCard(Operation op) {
        LinearLayout card = card();
        LinearLayout top = new LinearLayout(getContext());
        top.setOrientation(LinearLayout.HORIZONTAL);

        TextView title = new TextView(getContext());
        title.setText(op.title);
        title.setTextColor(getContext().getColor(R.color.ink));
        title.setTextSize(15f);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        title.setLayoutParams(tp);
        top.addView(title);

        TextView time = new TextView(getContext());
        time.setText(DateUtils.getRelativeTimeSpanString(op.ts, System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE));
        time.setTextColor(getContext().getColor(R.color.ink_faint));
        time.setTextSize(12f);
        top.addView(time);
        card.addView(top);

        if (op.detail != null && !op.detail.trim().isEmpty()) {
            TextView detail = new TextView(getContext());
            detail.setText(op.detail);
            detail.setTextColor(getContext().getColor(R.color.ink_soft));
            detail.setTextSize(13f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(4);
            detail.setLayoutParams(lp);
            card.addView(detail);
        }
        return card;
    }

    private View lowCard(Item it) {
        LinearLayout card = card();

        LinearLayout top = new LinearLayout(getContext());
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(android.view.Gravity.CENTER_VERTICAL);

        TextView name = new TextView(getContext());
        name.setText(it.name);
        name.setTextColor(getContext().getColor(R.color.ink));
        name.setTextSize(15f);
        name.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(name);

        TextView qty = new TextView(getContext());
        qty.setText("الكمية " + Repository.trimNumber(it.qty));
        qty.setTextColor(getContext().getColor(R.color.warn));
        qty.setTextSize(13f);
        qty.setBackgroundResource(R.drawable.bg_pill_warn);
        qty.setPadding(dp(10), dp(5), dp(10), dp(5));
        top.addView(qty);
        card.addView(top);

        String sub = it.barcode;
        if (it.type != null && !it.type.trim().isEmpty()) {
            sub = sub + " · " + it.type;
        }
        double level = it.minQty > 0 ? it.minQty : Repository.DEFAULT_MIN_QTY;
        sub = sub + " · " + getContext().getString(R.string.home_low_hint, Repository.trimNumber(level));

        TextView subView = new TextView(getContext());
        subView.setText(sub);
        subView.setTextColor(getContext().getColor(R.color.ink_soft));
        subView.setTextSize(13f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(4);
        subView.setLayoutParams(lp);
        card.addView(subView);
        return card;
    }

    private LinearLayout card() {
        LinearLayout card = new LinearLayout(getContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        card.setLayoutParams(lp);
        return card;
    }

    private int dp(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }
}
