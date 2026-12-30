package com.jopack.app.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class Db extends SQLiteOpenHelper {

    private static final String NAME = "jopack.db";
    private static final int VERSION = 4;

    public Db(Context context) {
        super(context, NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "barcode TEXT NOT NULL," +
                "kind TEXT NOT NULL DEFAULT 'raw'," +
                "size TEXT," +
                "name TEXT NOT NULL," +
                "type TEXT," +
                "weight TEXT," +
                "micron TEXT," +
                "qty REAL NOT NULL DEFAULT 0," +
                "min_qty REAL NOT NULL DEFAULT 0," +
                "created_at INTEGER NOT NULL," +
                "updated_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE ops (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "ts INTEGER NOT NULL," +
                "kind TEXT," +
                "title TEXT," +
                "detail TEXT)");
        db.execSQL("CREATE INDEX idx_ops_ts ON ops(ts DESC)");
        db.execSQL("CREATE UNIQUE INDEX idx_items_barcode_kind ON items(barcode, kind)");
        createProdItems(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            createProdItems(db);
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE items ADD COLUMN kind TEXT NOT NULL DEFAULT 'raw'");
            db.execSQL("ALTER TABLE items ADD COLUMN size TEXT");
        }
        if (oldVersion < 4) {
            // A raw material and a finished product may share a supplier barcode,
            // so uniqueness moves from barcode alone to (barcode, kind).
            db.execSQL("CREATE TABLE items_new (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "barcode TEXT NOT NULL," +
                    "kind TEXT NOT NULL DEFAULT 'raw'," +
                    "size TEXT," +
                    "name TEXT NOT NULL," +
                    "type TEXT," +
                    "weight TEXT," +
                    "micron TEXT," +
                    "qty REAL NOT NULL DEFAULT 0," +
                    "min_qty REAL NOT NULL DEFAULT 0," +
                    "created_at INTEGER NOT NULL," +
                    "updated_at INTEGER NOT NULL)");
            db.execSQL("INSERT INTO items_new (id, barcode, kind, size, name, type, weight, micron, qty, min_qty, created_at, updated_at) " +
                    "SELECT id, barcode, kind, size, name, type, weight, micron, qty, min_qty, created_at, updated_at FROM items");
            db.execSQL("DROP TABLE items");
            db.execSQL("ALTER TABLE items_new RENAME TO items");
            db.execSQL("CREATE UNIQUE INDEX idx_items_barcode_kind ON items(barcode, kind)");
        }
    }

    private void createProdItems(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS prod_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "slot INTEGER NOT NULL," +
                "name TEXT NOT NULL," +
                "density REAL NOT NULL DEFAULT 0," +
                "thickness REAL NOT NULL DEFAULT 0," +
                "created_at INTEGER NOT NULL)");
    }
}
