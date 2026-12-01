import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class UiAblak extends JFrame {
    private final AdatbazisKezelo adatbazisKezelo = new AdatbazisKezelo();
    private final DefaultListModel<EdzesAdat> listaModell = new DefaultListModel<>();
    private final JList<EdzesAdat> edzesListaKomponens;

    private final JTextField tfDatum;
    private final JTextField tfHetiNap;
    private final JTextField tfFelosztas;
    private final JTextField tfGyakorlat;
    private final JTextField tfSzett;
    private final JTextField tfIsmetles;
    private final JTextField tfCardio;

    private final JTextField tfSzuroGyakorlat;
    private final JTextField tfSzuroDatum;

    public UiAblak() {
        setTitle("Edzés Naplózó - Féléves Projekt");
        setSize(600, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);

        int yKoord = 20;

        JLabel lblDatum = new JLabel("Dátum (ÉÉÉÉ-HH-NN):");
        lblDatum.setBounds(20, yKoord, 150, 25);
        panel.add(lblDatum);
        tfDatum = new JTextField();
        tfDatum.setBounds(180, yKoord, 380, 25);
        tfDatum.setToolTipText("Pl. 2026-06-06 (ha üres, a mai nap lesz)");
        panel.add(tfDatum);

        yKoord += 35;
        JLabel lblHetiNap = new JLabel("Heti napok száma:");
        lblHetiNap.setBounds(20, yKoord, 150, 25);
        panel.add(lblHetiNap);
        tfHetiNap = new JTextField();
        tfHetiNap.setBounds(180, yKoord, 380, 25);
        tfHetiNap.setToolTipText("Pl. 4");
        panel.add(tfHetiNap);

        yKoord += 35;
        JLabel lblFelosztas = new JLabel("Edzés felosztás:");
        lblFelosztas.setBounds(20, yKoord, 150, 25);
        panel.add(lblFelosztas);
        tfFelosztas = new JTextField();
        tfFelosztas.setBounds(180, yKoord, 380, 25);
        tfFelosztas.setToolTipText("Pl. upper/lower");
        panel.add(tfFelosztas);

        yKoord += 35;
        JLabel lblGyakorlat = new JLabel("Gyakorlat neve:");
        lblGyakorlat.setBounds(20, yKoord, 150, 25);
        panel.add(lblGyakorlat);
        tfGyakorlat = new JTextField();
        tfGyakorlat.setBounds(180, yKoord, 380, 25);
        tfGyakorlat.setToolTipText("Pl. fekvenyomas");
        panel.add(tfGyakorlat);

        yKoord += 35;
        JLabel lblSzett = new JLabel("Szett (pl. 2 bukasig):");
        lblSzett.setBounds(20, yKoord, 150, 25);
        panel.add(lblSzett);
        tfSzett = new JTextField();
        tfSzett.setBounds(180, yKoord, 380, 25);
        tfSzett.setToolTipText("Pl. 2 bukasig vagy 3 sorozat");
        panel.add(tfSzett);

        yKoord += 35;
        JLabel lblIsmetles = new JLabel("Ismétlés szám:");
        lblIsmetles.setBounds(20, yKoord, 150, 25);
        panel.add(lblIsmetles);
        tfIsmetles = new JTextField();
        tfIsmetles.setBounds(180, yKoord, 380, 25);
        tfIsmetles.setToolTipText("Pl. 10");
        panel.add(tfIsmetles);

        yKoord += 35;
        JLabel lblCardio = new JLabel("Kardió (lépések száma):");
        lblCardio.setBounds(20, yKoord, 150, 25);
        panel.add(lblCardio);
        tfCardio = new JTextField();
        tfCardio.setBounds(180, yKoord, 380, 25);
        tfCardio.setToolTipText("Pl. 10000");
        panel.add(tfCardio);

        // --- SZŰRÉS SZEKCIÓ ---
        yKoord += 40;
        JLabel lblSzuroGyakorlat = new JLabel("Szűrés gyakorlatra:");
        lblSzuroGyakorlat.setBounds(20, yKoord, 125, 25);
        panel.add(lblSzuroGyakorlat);
        tfSzuroGyakorlat = new JTextField();
        tfSzuroGyakorlat.setBounds(145, yKoord, 130, 25);
        tfSzuroGyakorlat.setToolTipText("Pl. fekvenyomas (részlet is jó)");
        panel.add(tfSzuroGyakorlat);

        JLabel lblSzuroDatum = new JLabel("Dátum:");
        lblSzuroDatum.setBounds(285, yKoord, 50, 25);
        panel.add(lblSzuroDatum);
        tfSzuroDatum = new JTextField();
        tfSzuroDatum.setBounds(335, yKoord, 105, 25);
        tfSzuroDatum.setToolTipText("ÉÉÉÉ-HH-NN");
        panel.add(tfSzuroDatum);

        JButton szuresGomb = new JButton("Szűrés");
        szuresGomb.setBounds(448, yKoord, 112, 25);
        panel.add(szuresGomb);

        // --- LISTÁZÓ DOBOZ ---
        yKoord += 40;
        JLabel lblListaCim = new JLabel("Rögzített edzések (kattints a kijelöléshez):");
        lblListaCim.setBounds(20, yKoord, 320, 25);
        panel.add(lblListaCim);

        JButton osszesGomb = new JButton("Összes mutatása");
        osszesGomb.setBounds(410, yKoord, 150, 25);
        panel.add(osszesGomb);

        yKoord += 40;
        edzesListaKomponens = new JList<>(listaModell);
        edzesListaKomponens.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(edzesListaKomponens);
        scrollPane.setBounds(20, yKoord, 540, 145);
        panel.add(scrollPane);

        // --- MŰVELETI GOMBOK ---
        yKoord += 160;
        JButton hozzaadGomb = new JButton("Mentés");
        hozzaadGomb.setBounds(20, yKoord, 170, 35);
        panel.add(hozzaadGomb);

        JButton torolGomb = new JButton("Kijelölt törlése");
        torolGomb.setBounds(205, yKoord, 170, 35);
        panel.add(torolGomb);

        JButton kilepesGomb = new JButton("Kilépés");
        kilepesGomb.setBounds(390, yKoord, 170, 35);
        panel.add(kilepesGomb);

        adatbazisbolBetoltEsFrissit();

        hozzaadGomb.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    if (tfHetiNap.getText().trim().isEmpty() || tfGyakorlat.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Kérlek töltsd ki legalább a kötelező mezőket (heti napok, gyakorlat)!", "Figyelem", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    String datumStr = tfDatum.getText().trim();
                    int hetiNap = Integer.parseInt(tfHetiNap.getText().trim());
                    String felosztas = tfFelosztas.getText().trim();
                    String gyakorlat = tfGyakorlat.getText().trim();
                    String szett = tfSzett.getText().trim();
                    String ismetles = tfIsmetles.getText().trim();
                    int cardio = tfCardio.getText().trim().isEmpty() ? 0 : Integer.parseInt(tfCardio.getText().trim());

                    EdzesAdat ujEdzes = new EdzesAdat(datumStr, hetiNap, felosztas, gyakorlat, szett, ismetles, cardio);

                    adatbazisKezelo.edzesMentese(ujEdzes);
                    adatbazisbolBetoltEsFrissit();

                    tfDatum.setText("");
                    tfHetiNap.setText("");
                    tfFelosztas.setText("");
                    tfGyakorlat.setText("");
                    tfSzett.setText("");
                    tfIsmetles.setText("");
                    tfCardio.setText("");

                    JOptionPane.showMessageDialog(null, "Sikeresen rögzítve az adatbázisba!");

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "A heti napok száma és a kardió lépés szám egész szám kell legyen!", "Hiba", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        szuresGomb.addActionListener(e -> {
            List<EdzesAdat> talalatok = adatbazisKezelo.edzesekSzurese(
                    tfSzuroGyakorlat.getText(),
                    tfSzuroDatum.getText()
            );
            listaFrissitElemekkel(talalatok);
        });

        osszesGomb.addActionListener(e -> {
            tfSzuroGyakorlat.setText("");
            tfSzuroDatum.setText("");
            adatbazisbolBetoltEsFrissit();
        });

        torolGomb.addActionListener(e -> {
            EdzesAdat kijelolt = edzesListaKomponens.getSelectedValue();
            if (kijelolt == null) {
                JOptionPane.showMessageDialog(null, "Előbb jelölj ki egy edzést a listában!", "Figyelem", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int valasz = JOptionPane.showConfirmDialog(
                    null,
                    "Biztosan törlöd ezt az edzést?\n" + kijelolt,
                    "Törlés megerősítése",
                    JOptionPane.YES_NO_OPTION
            );

            if (valasz == JOptionPane.YES_OPTION) {
                boolean sikerult = adatbazisKezelo.edzesTorleseIdAlapjan(kijelolt.getId());
                if (sikerult) {
                    List<EdzesAdat> frissLista = adatbazisKezelo.edzesekSzurese(
                            tfSzuroGyakorlat.getText(),
                            tfSzuroDatum.getText()
                    );
                    listaFrissitElemekkel(frissLista);
                    JOptionPane.showMessageDialog(null, "Az edzés törölve lett.");
                } else {
                    JOptionPane.showMessageDialog(null, "A törlés nem sikerült.", "Hiba", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        kilepesGomb.addActionListener(e -> System.exit(0));

        add(panel);
    }

    private void adatbazisbolBetoltEsFrissit() {
        listaFrissitElemekkel(adatbazisKezelo.osszesEdzesBetoltese());
    }

    private void listaFrissitElemekkel(List<EdzesAdat> elemek) {
        listaModell.clear();
        for (EdzesAdat edzes : elemek) {
            listaModell.addElement(edzes);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UiAblak().setVisible(true));
    }
}