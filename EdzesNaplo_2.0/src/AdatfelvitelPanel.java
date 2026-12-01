import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AdatfelvitelPanel extends JPanel {
    private final AdatbazisKezelo adatbazisKezelo;
    private final DefaultListModel<GyakorlatTetel> gyakorlatListaModell = new DefaultListModel<>();
    private final JList<GyakorlatTetel> gyakorlatListaKomponens = new JList<>(gyakorlatListaModell);

    private final JTextField tfDatum;
    private final JTextField tfFelosztas;
    private final JTextField tfGyakorlatNev;
    private final JTextField tfSulyKg;
    private final JTextField tfIsmetles;

    public AdatfelvitelPanel(AdatbazisKezelo adatbazisKezelo, Runnable visszaMenuCallback, Runnable ugrasListaCallback) {
        this.adatbazisKezelo = adatbazisKezelo;
        setLayout(null);

        JLabel lblFejlec = new JLabel("Új edzésalkalom rögzítése");
        lblFejlec.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblFejlec.setBounds(20, 15, 320, 30);
        add(lblFejlec);

        JButton btnVissza = new JButton("Vissza a nyitóképernyőre");
        btnVissza.setBounds(390, 18, 210, 28);
        btnVissza.addActionListener(e -> visszaMenuCallback.run());
        add(btnVissza);

        // --- Alkalom adatai (dátum + felosztás) ---
        int y = 62;
        tfDatum = addMezo("Dátum (ÉÉÉÉ-HH-NN):", "Pl. 2026-12-01 vagy 2026.12.01 (üresen: ma)", y);
        y += 38;
        tfFelosztas = addMezo("Edzés felosztás:", "Pl. upper", y);

        // --- Gyakorlat hozzáadása az aktuális alkalomhoz ---
        y += 48;
        JLabel lblGyakorlatCim = new JLabel("Gyakorlatok az alkalomhoz:");
        lblGyakorlatCim.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblGyakorlatCim.setBounds(20, y, 250, 22);
        add(lblGyakorlatCim);

        y += 28;
        addKisMezo("Gyakorlat neve:", tfGyakorlatNev = new JTextField(), 20, y, 250, "Pl. tbar");
        addKisMezo("Súly (kg):", tfSulyKg = new JTextField(), 285, y, 145, "Pl. 50 vagy 52.5");
        addKisMezo("Ismétlés:", tfIsmetles = new JTextField(), 445, y, 155, "Pl. 12");

        y += 52;
        JButton btnGyakorlatHozzaad = new JButton("Gyakorlat hozzáadása a listához");
        btnGyakorlatHozzaad.setBounds(20, y, 360, 32);
        btnGyakorlatHozzaad.addActionListener(e -> gyakorlatHozzaadasaListahoz());
        add(btnGyakorlatHozzaad);

        JButton btnGyakorlatTorol = new JButton("Kijelölt gyakorlat törlése");
        btnGyakorlatTorol.setBounds(395, y, 205, 32);
        btnGyakorlatTorol.addActionListener(e -> kijeloltGyakorlatTorleseListabol());
        add(btnGyakorlatTorol);

        // --- Összegyűjtött gyakorlatok listája ---
        y += 42;
        gyakorlatListaKomponens.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(gyakorlatListaKomponens);
        scrollPane.setBounds(20, y, 580, 155);
        add(scrollPane);

        // --- Alkalom mentése egyben + navigáció ---
        y += 170;
        JButton btnAlkalomMentes = new JButton("Alkalom mentése");
        btnAlkalomMentes.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnAlkalomMentes.setBounds(20, y, 280, 40);
        btnAlkalomMentes.addActionListener(e -> alkalomMentese());
        add(btnAlkalomMentes);

        JButton btnUgrasLista = new JButton("Ugrás a listázóra");
        btnUgrasLista.setBounds(320, y, 280, 40);
        btnUgrasLista.addActionListener(e -> ugrasListaCallback.run());
        add(btnUgrasLista);
    }

    private void gyakorlatHozzaadasaListahoz() {
        String nev = tfGyakorlatNev.getText().trim();
        String sulyStr = tfSulyKg.getText().trim().replace(',', '.');
        String ismStr = tfIsmetles.getText().trim();

        if (nev.isEmpty() || sulyStr.isEmpty() || ismStr.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Add meg a gyakorlat nevét, a súlyt (kg) és az ismétlésszámot!",
                    "Hiányzó adat",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            double suly = Double.parseDouble(sulyStr);
            int ismetles = Integer.parseInt(ismStr);

            if (suly < 0 || ismetles <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "A súly nem lehet negatív, az ismétlésszámnak pedig pozitív egésznek kell lennie!",
                        "Érvénytelen érték",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            gyakorlatListaModell.addElement(new GyakorlatTetel(nev, suly, ismetles));

            tfGyakorlatNev.setText("");
            tfSulyKg.setText("");
            tfIsmetles.setText("");
            tfGyakorlatNev.requestFocusInWindow();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "A súlyt számmal (pl. 50 vagy 52.5), az ismétlésszámot egész számmal (pl. 12) add meg!",
                    "Hibás formátum",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void kijeloltGyakorlatTorleseListabol() {
        int index = gyakorlatListaKomponens.getSelectedIndex();
        if (index == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Előbb jelölj ki egy gyakorlatot a listában!",
                    "Figyelem",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        gyakorlatListaModell.remove(index);
    }

    private void alkalomMentese() {
        if (gyakorlatListaModell.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Adj hozzá legalább egy gyakorlatot az alkalomhoz a mentés előtt!",
                    "Üres gyakorlatlista",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        List<GyakorlatTetel> gyakorlatok = new ArrayList<>();
        for (int i = 0; i < gyakorlatListaModell.size(); i++) {
            gyakorlatok.add(gyakorlatListaModell.getElementAt(i));
        }

        EdzesAlkalom ujAlkalom = new EdzesAlkalom(
                tfDatum.getText().trim(),
                tfFelosztas.getText().trim(),
                gyakorlatok
        );

        if (adatbazisKezelo.alkalomMentese(ujAlkalom)) {
            gyakorlatListaModell.clear();
            tfDatum.setText("");
            tfFelosztas.setText("");
            tfGyakorlatNev.setText("");
            tfSulyKg.setText("");
            tfIsmetles.setText("");
            JOptionPane.showMessageDialog(this, "Az edzésalkalom és a gyakorlatok sikeresen mentve!");
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Hiba történt az alkalom adatbázisba mentésekor.",
                    "Hiba",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private JTextField addMezo(String cimke, String tooltip, int y) {
        JLabel lbl = new JLabel(cimke);
        lbl.setBounds(20, y, 175, 25);
        add(lbl);

        JTextField tf = new JTextField();
        tf.setBounds(200, y, 400, 25);
        tf.setToolTipText(tooltip);
        add(tf);
        return tf;
    }

    private void addKisMezo(String cimke, JTextField tf, int x, int y, int szelesseg, String tooltip) {
        JLabel lbl = new JLabel(cimke);
        lbl.setBounds(x, y, szelesseg, 18);
        add(lbl);

        tf.setBounds(x, y + 18, szelesseg, 25);
        tf.setToolTipText(tooltip);
        add(tf);
    }
}