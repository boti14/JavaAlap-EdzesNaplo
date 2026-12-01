import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class StatisztikaPanel extends JPanel {
    private final AdatbazisKezelo adatbazisKezelo;
    private final JTextArea statArea = new JTextArea();

    public StatisztikaPanel(AdatbazisKezelo adatbazisKezelo, Runnable visszaMenuCallback) {
        this.adatbazisKezelo = adatbazisKezelo;
        setLayout(null);

        JLabel lblFejlec = new JLabel("Edzésstatisztikák");
        lblFejlec.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblFejlec.setBounds(20, 15, 320, 30);
        add(lblFejlec);

        JButton btnVissza = new JButton("Vissza a nyitóképernyőre");
        btnVissza.setBounds(390, 18, 210, 28);
        btnVissza.addActionListener(e -> visszaMenuCallback.run());
        add(btnVissza);

        statArea.setEditable(false);
        statArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(statArea);
        scrollPane.setBounds(20, 62, 580, 480);
        add(scrollPane);

        JButton btnFrissit = new JButton("Statisztika frissítése");
        btnFrissit.setBounds(20, 558, 580, 38);
        btnFrissit.addActionListener(e -> adatokFrissitese());
        add(btnFrissit);
    }

    public void adatokFrissitese() {
        List<EdzesAlkalom> alkalmak = adatbazisKezelo.osszesAlkalomBetoltese();

        if (alkalmak.isEmpty()) {
            statArea.setText("Még nincs rögzített edzésalkalom az adatbázisban.");
            return;
        }

        int alkalmakSzama = alkalmak.size();
        int osszesGyakorlat = 0;
        double osszVolumen = 0.0;
        boolean vanSuly = false;
        double maxSuly = 0.0;

        Map<String, FelosztasStat> felosztasMap = new LinkedHashMap<>();
        Map<String, Double> gyakorlatMaxSuly = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        for (EdzesAlkalom alkalom : alkalmak) {
            String felosztasKulcs = alkalom.getFelosztas().isEmpty()
                    ? "(nincs felosztás)"
                    : alkalom.getFelosztas().trim();

            FelosztasStat fStat = felosztasMap.computeIfAbsent(felosztasKulcs, k -> new FelosztasStat());
            fStat.alkalmak++;

            for (GyakorlatTetel gy : alkalom.getGyakorlatok()) {
                osszesGyakorlat++;
                fStat.gyakorlatok++;

                double volumen = gy.getSulyKg() * gy.getIsmetles();
                osszVolumen += volumen;
                fStat.volumen += volumen;

                if (!vanSuly || gy.getSulyKg() > maxSuly) {
                    maxSuly = gy.getSulyKg();
                    vanSuly = true;
                }

                String gyKulcs = gy.getGyakorlatNev().trim();
                Double jelenlegiMax = gyakorlatMaxSuly.get(gyKulcs);
                if (jelenlegiMax == null || gy.getSulyKg() > jelenlegiMax) {
                    gyakorlatMaxSuly.put(gyKulcs, gy.getSulyKg());
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== ÖSSZESÍTÉS ===\n");
        sb.append("Rögzített alkalmak : ").append(alkalmakSzama).append("\n");
        sb.append("Összes gyakorlatsor: ").append(osszesGyakorlat).append("\n");
        sb.append("Összvolumen        : ").append(formazSzam(osszVolumen)).append(" kg\n");
        sb.append("Legnagyobb súly    : ").append(vanSuly ? formazSzam(maxSuly) + " kg" : "0 kg").append("\n\n");

        sb.append("=== FELOSZTÁSONKÉNT ===\n");
        for (Map.Entry<String, FelosztasStat> entry : felosztasMap.entrySet()) {
            FelosztasStat s = entry.getValue();
            sb.append(String.format("- %-18s | %2d alkalom | %2d gyakorlat | %s kg%n",
                    entry.getKey(),
                    s.alkalmak,
                    s.gyakorlatok,
                    formazSzam(s.volumen)));
        }

        sb.append("\n=== GYAKORLATONKÉNTI MAX SÚLY ===\n");
        if (gyakorlatMaxSuly.isEmpty()) {
            sb.append("(Nincs gyakorlatadat)\n");
        } else {
            for (Map.Entry<String, Double> entry : gyakorlatMaxSuly.entrySet()) {
                sb.append(String.format("- %-25s : %s kg%n",
                        entry.getKey(),
                        formazSzam(entry.getValue())));
            }
        }

        statArea.setText(sb.toString());
        statArea.setCaretPosition(0);
    }

    private String formazSzam(double ertek) {
        if (ertek == (long) ertek) {
            return String.valueOf((long) ertek);
        }
        return String.format(Locale.US, "%.1f", ertek);
    }

    private static class FelosztasStat {
        int alkalmak = 0;
        int gyakorlatok = 0;
        double volumen = 0.0;
    }
}