package hu.edzesnaplo.model;

import java.time.LocalDate;

public class Edzes {
    private int id;
    private LocalDate datum;
    private int idotartamPerc;
    private String megjegyzes;

    public Edzes(int id, LocalDate datum, int idotartamPerc, String megjegyzes) {
        this.id = id;
        this.datum = datum;
        this.idotartamPerc = idotartamPerc;
        this.megjegyzes = megjegyzes;
    }

    public Edzes(LocalDate datum, int idotartamPerc, String megjegyzes) {
        this(0, datum, idotartamPerc, megjegyzes);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDate getDatum() { return datum; }
    public void setDatum(LocalDate datum) { this.datum = datum; }
    public int getIdotartamPerc() { return idotartamPerc; }
    public void setIdotartamPerc(int idotartamPerc) { this.idotartamPerc = idotartamPerc; }
    public String getMegjegyzes() { return megjegyzes; }
    public void setMegjegyzes(String megjegyzes) { this.megjegyzes = megjegyzes; }
}
