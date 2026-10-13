package hu.edzesnaplo.model;

public class Gyakorlat {
    private int id;
    private String nev;
    private String izomcsoport;

    public Gyakorlat(int id, String nev, String izomcsoport) {
        this.id = id;
        this.nev = nev;
        this.izomcsoport = izomcsoport;
    }

    public Gyakorlat(String nev, String izomcsoport) {
        this(0, nev, izomcsoport);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNev() { return nev; }
    public void setNev(String nev) { this.nev = nev; }
    public String getIzomcsoport() { return izomcsoport; }
    public void setIzomcsoport(String izomcsoport) { this.izomcsoport = izomcsoport; }

    @Override
    public String toString() {
        return nev;
    }
}
