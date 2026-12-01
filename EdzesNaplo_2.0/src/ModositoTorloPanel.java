import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ModositoTorloPanel extends JPanel {
    private final AdatbazisKezelo adatbazisKezelo;

    private final DefaultListModel<AlkalomElem> alkalomModell = new DefaultListModel<>();
    private final JList<AlkalomElem> alkalomLista = new JList<>(alkalomModell);

    private final DefaultListModel<GyakorlatTetel> gyakorlatModell = new DefaultListModel<>();
    private final JList<GyakorlatTetel> gyakorlatLista = new JList<>(gyakorlatModell);

    // Alkalom szerkesztő mezői
    private final JTextField tfAlkalomDatum = new JTextField();
    private final JTextField tfAlkalomFelosztas = new JTextField();

    // Gyakorlat szerkesztő mezői
    private final JTextField tfGyNev = new JTextField();
    private final JTextField tfGySuly = new JTextField();
    private final JTextField tfGyIsm = new JTextField();

    private int aktivAlkalomId = -1;
    private int aktivGyakorlatId = -1;

    public ModositoTorloPanel(AdatbazisKezelo adatbazisKezelo, Runnable visszaMenuCallback) {
        this.adatbazisKezelo = adatbazisKezelo;
        setLayout(null);

        JLabel lblFejlec = new JLabel("Alkalmak és gyakorlatok módosítása / törlése");
        lblFejlec.setFont(new Font("SansSerif", Font.BOLD, 19));
        lblFejlec.setBounds(20, 15, 380, 30);
        add(lblFejlec);

        JButton btnVissza = new JButton("Vissza a nyitóképernyőre");
        btnVissza.setBounds(400, 18, 200, 28);
        btnVissza.addActionListener(e -> visszaMenuCallback.run());
        add(btnVissza);

        // --- Bal oldal: Alkalmak ---
        JLabel lblAlkalmak = new JLabel("1. Edzésalkalmak:");
        lblAlkalmak.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblAlkalmak.setBounds(20, 55, 200, 20);
        add(lblAlkalmak);

        alkalomLista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        alkalomLista.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                AlkalomElem kijelolt = alkalomLista.getSelectedValue();
                betoltAlkalmat(kijelolt == null ? null : kijelolt.alkalom);
            }
        });
        JScrollPane alkalomScroll = new JScrollPane(alkalomLista);
        alkalomScroll.setBounds(20, 78, 580, 115);
        add(alkalomScroll);

        addKisMezo("Dátum:", tfAlkalomDatum, 20, 200, 175, "ÉÉÉÉ-HH-NN vagy ÉÉÉÉ.HH.NN");
        addKisMezo("Felosztás:", tfAlkalomFelosztas, 205, 200, 165, "Pl. upper");

        JButton btnAlkModosit = new JButton("Alkalom mentése");
        btnAlkModosit.setBounds(380, 218, 105, 25);
        btnAlkModosit.addActionListener(e -> alkalomModositasa());
        add(btnAlkModosit);

        JButton btnAlkTorol = new JButton("Alkalom törlése");
        btnAlkTorol.setBounds(490, 218, 110, 25);
        btnAlkTorol.addActionListener(e -> alkalomTorlese());
        add(btnAlkTorol);

        // --- Alsó rész: Kijelölt alkalom gyakorlatai ---
        JLabel lblGyakorlatok = new JLabel("2. Kijelölt alkalom gyakorlatai:");
        lblGyakorlatok.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblGyakorlatok.setBounds(20, 258, 260, 20);
        add(lblGyakorlatok);

        gyakorlatLista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        gyakorlatLista.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                betoltGyakorlatot(gyakorlatLista.getSelectedValue());
            }
        });
        JScrollPane gyScroll = new JScrollPane(gyakorlatLista);
        gyScroll.setBounds(20, 280, 580, 130);
        add(gyScroll);

        addKisMezo("Gyakorlat neve:", tfGyNev, 20, 418, 255, "Pl. tbar");
        addKisMezo("Súly (kg):", tfGySuly, 285, 418, 150, "Pl. 50 vagy 52.5");
        addKisMezo("Ismétlés:", tfGyIsm, 445, 418, 155, "Pl. 12");

        JButton btnGyUj = new JButton("Új gyakorlat az alkalomhoz");
        btnGyUj.setBounds(20, 472, 195, 34);
        btnGyUj.addActionListener(e -> ujGyakorlatHozzaadasa());
        add(btnGyUj);

        JButton btnGyModosit = new JButton("Gyakorlat módosítása");
        btnGyModosit.setBounds(225, 472, 185, 34);
        btnGyModosit.addActionListener(e -> gyakorlatModositasa());
        add(btnGyModosit);

        JButton btnGyTorol = new JButton("Gyakorlat törlése");
        btnGyTorol.setBounds(420, 472, 180, 34);
        btnGyTorol.addActionListener(e -> gyakorlatTorlese());
        add(btnGyTorol);
    }

    public void adatokFrissitese() {
        int elozoAlkalomId = aktivAlkalomId;
        alkalomModell.clear();
        List<EdzesAlkalom> alkalmak = adatbazisKezelo.osszesAlkalomBetoltese();
        int kivalasztandoIndex = -1;

        for (int i = 0; i < alkalmak.size(); i++) {
            EdzesAlkalom a = alkalmak.get(i);
            alkalomModell.addElement(new AlkalomElem(a));
            if (a.getId() == elozoAlkalomId) {
                kivalasztandoIndex = i;
            }
        }

        if (kivalasztandoIndex != -1) {
            alkalomLista.setSelectedIndex(kivalasztandoIndex);
            betoltAlkalmat(alkalomModell.getElementAt(kivalasztandoIndex).alkalom);
        } else if (!alkalomModell.isEmpty()) {
            alkalomLista.setSelectedIndex(0);
            betoltAlkalmat(alkalomModell.getElementAt(0).alkalom);
        } else {
            aktivAlkalomId = -1;
            tfAlkalomDatum.setText("");
            tfAlkalomFelosztas.setText("");
            gyakorlatModell.clear();
            uritsGyakorlatMezoket();
        }
    }

    private void betoltAlkalmat(EdzesAlkalom alkalom) {
        gyakorlatModell.clear();
        uritsGyakorlatMezoket();

        if (alkalom == null) {
            aktivAlkalomId = -1;
            tfAlkalomDatum.setText("");
            tfAlkalomFelosztas.setText("");
            return;
        }

        aktivAlkalomId = alkalom.getId();
        tfAlkalomDatum.setText(alkalom.getDatum().toString());
        tfAlkalomFelosztas.setText(alkalom.getFelosztas());

        for (GyakorlatTetel gy : alkalom.getGyakorlatok()) {
            gyakorlatModell.addElement(gy);
        }
    }

    private void betoltGyakorlatot(GyakorlatTetel gy) {
        if (gy == null) {
            aktivGyakorlatId = -1;
            return;
        }
        aktivGyakorlatId = gy.getId();
        tfGyNev.setText(gy.getGyakorlatNev());
        tfGySuly.setText(String.valueOf(gy.getSulyKg()));
        tfGyIsm.setText(String.valueOf(gy.getIsmetles()));
    }

    private void alkalomModositasa() {
        if (aktivAlkalomId == -1) {
            JOptionPane.showMessageDialog(this, "Előbb válassz ki egy alkalmat!", "Figyelem", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (adatbazisKezelo.alkalomModositasa(aktivAlkalomId, tfAlkalomDatum.getText(), tfAlkalomFelosztas.getText())) {
            adatokFrissitese();
            JOptionPane.showMessageDialog(this, "Az alkalom adatai frissítve!");
        } else {
            JOptionPane.showMessageDialog(this, "Hiba az alkalom módosításakor.", "Hiba", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alkalomTorlese() {
        if (aktivAlkalomId == -1) {
            JOptionPane.showMessageDialog(this, "Előbb válassz ki egy alkalmat!", "Figyelem", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int valasz = JOptionPane.showConfirmDialog(
                this,
                "Biztosan törlöd a kijelölt alkalmat és a hozzá tartozó összes gyakorlatot?",
                "Alkalom törlése",
                JOptionPane.YES_NO_OPTION
        );
        if (valasz == JOptionPane.YES_OPTION) {
            if (adatbazisKezelo.alkalomTorlese(aktivAlkalomId)) {
                aktivAlkalomId = -1;
                adatokFrissitese();
                JOptionPane.showMessageDialog(this, "Az alkalom törölve lett.");
            } else {
                JOptionPane.showMessageDialog(this, "Hiba az alkalom törlésekor.", "Hiba", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void ujGyakorlatHozzaadasa() {
        if (aktivAlkalomId == -1) {
            JOptionPane.showMessageDialog(this, "Előbb válassz ki egy alkalmat!", "Figyelem", JOptionPane.WARNING_MESSAGE);
            return;
        }
        GyakorlatTetel uj = beolvasGyakorlatMezokbol(-1);
        if (uj == null) {
            return;
        }
        if (adatbazisKezelo.gyakorlatHozzaadasaAlkalomhoz(aktivAlkalomId, uj)) {
            adatokFrissitese();
            JOptionPane.showMessageDialog(this, "Új gyakorlat hozzáadva az alkalomhoz!");
        } else {
            JOptionPane.showMessageDialog(this, "Hiba a gyakorlat hozzáadásakor.", "Hiba", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void gyakorlatModositasa() {
        if (aktivGyakorlatId == -1) {
            JOptionPane.showMessageDialog(this, "Előbb válassz ki egy gyakorlatot az alkalom listájából!", "Figyelem", JOptionPane.WARNING_MESSAGE);
            return;
        }
        GyakorlatTetel modositott = beolvasGyakorlatMezokbol(aktivGyakorlatId);
        if (modositott == null) {
            return;
        }
        if (adatbazisKezelo.gyakorlatModositasa(modositott)) {
            adatokFrissitese();
            JOptionPane.showMessageDialog(this, "A gyakorlat módosítva lett!");
        } else {
            JOptionPane.showMessageDialog(this, "Hiba a gyakorlat módosításakor.", "Hiba", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void gyakorlatTorlese() {
        GyakorlatTetel kijelolt = gyakorlatLista.getSelectedValue();
        if (kijelolt == null) {
            JOptionPane.showMessageDialog(this, "Előbb válassz ki egy gyakorlatot az alkalom listájából!", "Figyelem", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int valasz = JOptionPane.showConfirmDialog(
                this,
                "Biztosan törlöd ezt a gyakorlatot?\n" + kijelolt,
                "Gyakorlat törlése",
                JOptionPane.YES_NO_OPTION
        );
        if (valasz == JOptionPane.YES_OPTION) {
            if (adatbazisKezelo.gyakorlatTorlese(kijelolt.getId())) {
                aktivGyakorlatId = -1;
                adatokFrissitese();
                JOptionPane.showMessageDialog(this, "A gyakorlat törölve lett.");
            } else {
                JOptionPane.showMessageDialog(this, "Hiba a gyakorlat törlésekor.", "Hiba", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private GyakorlatTetel beolvasGyakorlatMezokbol(int id) {
        String nev = tfGyNev.getText().trim();
        String sulyStr = tfGySuly.getText().trim().replace(',', '.');
        String ismStr = tfGyIsm.getText().trim();

        if (nev.isEmpty() || sulyStr.isEmpty() || ismStr.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Töltsd ki a gyakorlat nevét, a súlyt (kg) és az ismétlésszámot!",
                    "Hiányzó adat",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        try {
            double suly = Double.parseDouble(sulyStr);
            int ism = Integer.parseInt(ismStr);
            if (suly < 0 || ism <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "A súly nem lehet negatív, az ismétlésszámnak pedig pozitív egésznek kell lennie!",
                        "Érvénytelen érték",
                        JOptionPane.WARNING_MESSAGE
                );
                return null;
            }
            return new GyakorlatTetel(id, nev, suly, ism);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "A súlyt számmal, az ismétlésszámot egész számmal add meg!",
                    "Hibás formátum",
                    JOptionPane.ERROR_MESSAGE
            );
            return null;
        }
    }

    private void uritsGyakorlatMezoket() {
        aktivGyakorlatId = -1;
        tfGyNev.setText("");
        tfGySuly.setText("");
        tfGyIsm.setText("");
    }

    private void addKisMezo(String cimke, JTextField tf, int x, int y, int szelesseg, String tooltip) {
        JLabel lbl = new JLabel(cimke);
        lbl.setBounds(x, y, szelesseg, 18);
        add(lbl);

        tf.setBounds(x, y + 18, szelesseg, 25);
        tf.setToolTipText(tooltip);
        add(tf);
    }

    private record AlkalomElem(EdzesAlkalom alkalom) {
        @Override
        public String toString() {
            String felosztas = alkalom.getFelosztas().isEmpty() ? "nincs felosztás" : alkalom.getFelosztas();
            return alkalom.getDatum() + " - " + felosztas + " (" + alkalom.getGyakorlatok().size() + " gyakorlat)";
        }
    }
}