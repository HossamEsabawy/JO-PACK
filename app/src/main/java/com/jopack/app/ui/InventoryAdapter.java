package com.jopack.app.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.jopack.app.R;
import com.jopack.app.data.Item;
import com.jopack.app.data.Repository;

import java.util.ArrayList;
import java.util.List;

/** Table rows for one inventory section (raw materials or finished product). */
public class InventoryAdapter extends BaseAdapter {

    private final List<Item> data = new ArrayList<>();
    private final LayoutInflater inflater;
    private final boolean product;

    public InventoryAdapter(Context context, String kind) {
        this.inflater = LayoutInflater.from(context);
        this.product = Item.KIND_PRODUCT.equals(kind);
    }

    public void setData(List<Item> items) {
        data.clear();
        if (items != null) {
            data.addAll(items);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return data.size();
    }

    @Override
    public Item getItem(int position) {
        return data.get(position);
    }

    @Override
    public long getItemId(int position) {
        return data.get(position).id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = convertView;
        int layout = product ? R.layout.row_product : R.layout.row_item;
        if (v == null || v.getTag(R.id.c_name) == null || !sameLayout(v, layout)) {
            v = inflater.inflate(layout, parent, false);
            v.setTag(R.id.c_name, layout);
        }
        Item it = getItem(position);
        ((TextView) v.findViewById(R.id.c_barcode)).setText(it.barcode);
        ((TextView) v.findViewById(R.id.c_name)).setText(it.name);
        if (product) {
            ((TextView) v.findViewById(R.id.c_size)).setText(text(it.size));
            ((TextView) v.findViewById(R.id.c_qty)).setText(Repository.trimNumber(it.qty));
        } else {
            ((TextView) v.findViewById(R.id.c_type)).setText(text(it.type));
            ((TextView) v.findViewById(R.id.c_weight)).setText(text(it.weight));
            ((TextView) v.findViewById(R.id.c_micron)).setText(text(it.micron));
            ((TextView) v.findViewById(R.id.c_qty)).setText(Repository.trimNumber(it.qty));
        }
        return v;
    }

    private boolean sameLayout(View v, int layout) {
        Object tag = v.getTag(R.id.c_name);
        return tag instanceof Integer && (Integer) tag == layout;
    }

    private String text(String s) {
        return s == null || s.trim().isEmpty() ? "—" : s;
    }
}
