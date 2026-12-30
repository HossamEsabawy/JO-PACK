package com.jopack.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

/**
 * Single entry point for reading and writing app data.
 * Storage is local SQLite on the device; everything goes through here so a
 * later sync layer can be added without touching the screens.
 */
public class Repository {

    public static final double DEFAULT_MIN_QTY = 5d;

    private static Repository instance;
    private final Db helper;

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new Repository(context.getApplicationContext());
        }
    }

    public static Repository get() {
        return instance;
    }

    private Repository(Context context) {
        helper = new Db(context);
    }

    /** True when this barcode is already used inside that same section. */
    public boolean barcodeExists(String barcode, String kind) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT 1 FROM items WHERE barcode = ? AND kind = ? LIMIT 1",
                new String[]{barcode, kind});
        try {
            return c.moveToFirst();
        } finally {
            c.close();
        }
    }

    /** Returns the new row id, or -1 when the barcode is already registered. */
    public long addItem(Item item) {
        if (barcodeExists(item.barcode, item.kind)) {
            return -1;
        }
        SQLiteDatabase db = helper.getWritableDatabase();
        long now = System.currentTimeMillis();
        ContentValues v = new ContentValues();
        v.put("barcode", item.barcode);
        v.put("kind", item.kind);
        v.put("size", item.size);
        v.put("name", item.name);
        v.put("type", item.type);
        v.put("weight", item.weight);
        v.put("micron", item.micron);
        v.put("qty", item.qty);
        v.put("min_qty", item.minQty);
        v.put("created_at", now);
        v.put("updated_at", now);
        long id = db.insert("items", null, v);
        if (id > 0) {
            String section = Item.KIND_PRODUCT.equals(item.kind) ? "المنتج النهائي" : "المواد الخام";
            String detail = item.barcode + " · " + section;
            if (item.qty > 0) {
                detail = detail + " · " + trimNumber(item.qty);
            }
            log("add", "إضافة صنف: " + item.name, detail);
        }
        return id;
    }

    public List<Item> items(String kind) {
        List<Item> out = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM items WHERE kind = ? ORDER BY id DESC", new String[]{kind});
        try {
            while (c.moveToNext()) {
                out.add(read(c));
            }
        } finally {
            c.close();
        }
        return out;
    }

    /** The same code in the other section, if it is there; used for a soft hint. */
    public Item findByBarcodeOtherSection(String barcode, String kind) {
        String other = Item.KIND_PRODUCT.equals(kind) ? Item.KIND_RAW : Item.KIND_PRODUCT;
        return findByBarcode(barcode, other);
    }

    public Item findByBarcode(String barcode, String kind) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM items WHERE barcode = ? AND kind = ? LIMIT 1",
                new String[]{barcode, kind});
        try {
            return c.moveToFirst() ? read(c) : null;
        } finally {
            c.close();
        }
    }

    /**
     * Takes an amount out of stock. Returns false when the item is missing or the
     * amount is not positive.
     */
    public boolean withdraw(long itemId, double amount) {
        if (amount <= 0) {
            return false;
        }
        SQLiteDatabase db = helper.getWritableDatabase();
        Item item = findById(itemId);
        if (item == null) {
            return false;
        }
        double left = item.qty - amount;
        if (left < 0) {
            left = 0;
        }
        ContentValues v = new ContentValues();
        v.put("qty", left);
        v.put("updated_at", System.currentTimeMillis());
        db.update("items", v, "id = ?", new String[]{String.valueOf(itemId)});
        log("withdraw", "سحب: " + item.name, trimNumber(amount) + " · المتبقي " + trimNumber(left));
        return true;
    }

    public Item findById(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM items WHERE id = ? LIMIT 1", new String[]{String.valueOf(id)});
        try {
            return c.moveToFirst() ? read(c) : null;
        } finally {
            c.close();
        }
    }

    /** Items at or below their alert level (default level when none was set). */
    public List<Item> lowStock() {
        List<Item> out = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM items WHERE qty <= (CASE WHEN min_qty > 0 THEN min_qty ELSE ? END) " +
                        "ORDER BY qty ASC LIMIT 20", new String[]{String.valueOf(DEFAULT_MIN_QTY)});
        try {
            while (c.moveToNext()) {
                out.add(read(c));
            }
        } finally {
            c.close();
        }
        return out;
    }

    public long addProdItem(int slot, String name, double density, double thickness) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("slot", slot);
        v.put("name", name);
        v.put("density", density);
        v.put("thickness", thickness);
        v.put("created_at", System.currentTimeMillis());
        long id = db.insert("prod_items", null, v);
        if (id > 0) {
            log("prod", "إضافة صنف إنتاج: " + name,
                    (slot == 1 ? "الصنف الأول" : "الصنف الثاني") + " · كثافة " + trimNumber(density)
                            + " · سمك " + trimNumber(thickness));
        }
        return id;
    }

    public List<ProdItem> prodItems(int slot) {
        List<ProdItem> out = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM prod_items WHERE slot = ? ORDER BY id ASC",
                new String[]{String.valueOf(slot)});
        try {
            while (c.moveToNext()) {
                ProdItem p = new ProdItem();
                p.id = c.getLong(c.getColumnIndexOrThrow("id"));
                p.slot = c.getInt(c.getColumnIndexOrThrow("slot"));
                p.name = c.getString(c.getColumnIndexOrThrow("name"));
                p.density = c.getDouble(c.getColumnIndexOrThrow("density"));
                p.thickness = c.getDouble(c.getColumnIndexOrThrow("thickness"));
                p.createdAt = c.getLong(c.getColumnIndexOrThrow("created_at"));
                out.add(p);
            }
        } finally {
            c.close();
        }
        return out;
    }

    public void log(String kind, String title, String detail) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("ts", System.currentTimeMillis());
        v.put("kind", kind);
        v.put("title", title);
        v.put("detail", detail);
        db.insert("ops", null, v);
    }

    public List<Operation> recentOps(int limit) {
        List<Operation> out = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM ops ORDER BY ts DESC, id DESC LIMIT " + limit, null);
        try {
            while (c.moveToNext()) {
                Operation o = new Operation();
                o.id = c.getLong(c.getColumnIndexOrThrow("id"));
                o.ts = c.getLong(c.getColumnIndexOrThrow("ts"));
                o.kind = c.getString(c.getColumnIndexOrThrow("kind"));
                o.title = c.getString(c.getColumnIndexOrThrow("title"));
                o.detail = c.getString(c.getColumnIndexOrThrow("detail"));
                out.add(o);
            }
        } finally {
            c.close();
        }
        return out;
    }

    private Item read(Cursor c) {
        Item it = new Item();
        it.id = c.getLong(c.getColumnIndexOrThrow("id"));
        it.barcode = c.getString(c.getColumnIndexOrThrow("barcode"));
        it.kind = c.getString(c.getColumnIndexOrThrow("kind"));
        if (it.kind == null) {
            it.kind = Item.KIND_RAW;
        }
        it.size = c.getString(c.getColumnIndexOrThrow("size"));
        it.name = c.getString(c.getColumnIndexOrThrow("name"));
        it.type = c.getString(c.getColumnIndexOrThrow("type"));
        it.weight = c.getString(c.getColumnIndexOrThrow("weight"));
        it.micron = c.getString(c.getColumnIndexOrThrow("micron"));
        it.qty = c.getDouble(c.getColumnIndexOrThrow("qty"));
        it.minQty = c.getDouble(c.getColumnIndexOrThrow("min_qty"));
        it.createdAt = c.getLong(c.getColumnIndexOrThrow("created_at"));
        it.updatedAt = c.getLong(c.getColumnIndexOrThrow("updated_at"));
        return it;
    }

    public static String trimNumber(double d) {
        if (d == Math.rint(d)) {
            return String.valueOf((long) d);
        }
        return String.valueOf(Math.round(d * 1000d) / 1000d);
    }
}
