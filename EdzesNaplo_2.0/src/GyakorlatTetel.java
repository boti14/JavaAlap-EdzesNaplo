public class GyakorlatTetel {
    private int id;
    private String gyakorlatNev;
    private double sulyKg;
    private int ismetles;

    public GyakorlatTetel(String gyakorlatNev, double sulyKg, int ismetles) {
        this(-1, gyakorlatNev, sulyKg, ismetles);
    }

    public GyakorlatTetel(int id, String gyakorlatNev, double sulyKg, int ismetles) {
        this.id = id;
        this.gyakorlatNev = gyakorlatNev;
        this.sulyKg = sulyKg;
        this.ismetles = ismetles;
    }

    public int getId() {
        return id;
    }

    public String getGyakorlatNev() {
        return gyakorlatNev;
    }

    public double getSulyKg() {
        return sulyKg;
    }

    public int getIsmetles() {
        return ismetles;
    }

    private String formatSuly() {
        if (sulyKg == (long) sulyKg) {
            return (long) sulyKg + "kg";
        }
        return sulyKg + "kg";
    }

    @Override
    public String toString() {
        return gyakorlatNev + " - suly:" + formatSuly() + " - ism: " + ismetles;
    }
}