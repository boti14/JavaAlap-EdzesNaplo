package hu.edzesnaplo.model;

/** Egy edzésen belüli gyakorlat: hány sorozat, hány ismétlés, mekkora súllyal. */
public class EdzesTetel {
    private int id;
    private int edzesId;
    private int gyakorlatId;
    private int sorozat;
    private int ismetles;
    private double suly;

    public EdzesTetel(int id, int edzesId, int gyakorlatId, int sorozat, int ismetles, double suly) {
        this.id = id;
        this.edzesId = edzesId;
        this.gyakorlatId = gyakorlatId;
        this.sorozat = sorozat;
        this.ismetles = ismetles;
        this.suly = suly;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getEdzesId() { return edzesId; }
    public int getGyakorlatId() { return gyakorlatId; }
    public int getSorozat() { return sorozat; }
    public int getIsmetles() { return ismetles; }
    public double getSuly() { return suly; }
}
