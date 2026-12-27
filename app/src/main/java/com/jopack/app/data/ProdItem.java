package com.jopack.app.data;

/** An item used in the business tables (production cards): name, density, thickness. */
public class ProdItem {
    public long id;
    public int slot;          // 1 = الصنف الأول, 2 = الصنف الثاني
    public String name = "";
    public double density;
    public double thickness;
    public long createdAt;
}
