package com.jopack.app.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.jopack.app.R;
import com.jopack.app.data.Item;

import java.util.ArrayList;
import java.util.List;

public class InventoryAdapter extends BaseAdapter {

    private final List<Item> data = new ArrayList<>();
    private final LayoutInflater inflater;

    public InventoryAdapter(Context context) {
        this.inflater = LayoutInflater.from(context);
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
        if (v == null) {
            v = inflater.inflate(R.layout.row_item, parent, false);
        }
        Item it = getItem(position);
        ((TextView) v.findViewById(R.id.c_barcode)).setText(it.barcode);
        ((TextView) v.findViewById(R.id.c_name)).setText(it.name);
        ((TextView) v.findViewById(R.id.c_type)).setText(text(it.type));
        ((TextView) v.findViewById(R.id.c_weight)).setText(text(it.weight));
        ((TextView) v.findViewById(R.id.c_micron)).setText(text(it.micron));
        return v;
    }

    private String text(String s) {
        return s == null || s.trim().isEmpty() ? "—" : s;
    }
}
