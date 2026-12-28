package com.jopack.app.data;

public class Item {

    /** Inventory section: raw material or finished product. */
    public static final String KIND_RAW = "raw";
    public static final String KIND_PRODUCT = "product";

    public long id;
    public String kind = KIND_RAW;
    public String size = "";
    public String barcode = "";
    public String name = "";
    public String type = "";
    public String weight = "";
    public String micron = "";
    public double qty;
    public double minQty;
    public long createdAt;
    public long updatedAt;
}
