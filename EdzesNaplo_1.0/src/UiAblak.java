import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class UiAblak extends JFrame {
    private List<EdzesAdat> edzesLista = new ArrayList<>();
    private final String fajlNev = "edzesnaplo.txt";
    private JTextArea kiiratArea;

    private JTextField tfDatum;
    private JTextField tfHetiNap;
    private JTextField tfFelosztas;
    private JTextField tfGyakorlat;
    private JTextField tfSzett;
    private JTextField tfIsmetles;
    private JTextField tfCardio;

    public UiAblak() {
        setTitle("Edzés Naplózó - Féléves Projekt");
        setSize(600, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);

        // --- BEVITELI MEZŐK ÉS CÍMKÉK (TOOLTIP-PEL) ---
        int yKoord = 20;

        // 0. Dátum mező
        JLabel lblDatum = new JLabel("Dátum (ÉÉÉÉ-HH-NN):");
        lblDatum.setBounds(20, yKoord, 150, 25);
        panel.add(lblDatum);
        tfDatum = new JTextField();
        tfDatum.setBounds(180, yKoord, 380, 25);
        tfDatum.setToolTipText("Pl. 2026-06-06 (ha üres, a mai nap lesz)");
        panel.add(tfDatum);

        yKoord += 35;
        // 1. Heti napok száma
        JLabel lblHetiNap = new JLabel("Heti napok száma:");
        lblHetiNap.setBounds(20, yKoord, 150, 25);
        panel.add(lblHetiNap);
        tfHetiNap = new JTextField();
        tfHetiNap.setBounds(180, yKoord, 380, 25);
        tfHetiNap.setToolTipText("Pl. 4");
        panel.add(tfHetiNap);

        yKoord += 35;
        // 2. Edzés felosztás
        JLabel lblFelosztas = new JLabel("Edzés felosztás:");
        lblFelosztas.setBounds(20, yKoord, 150, 25);
        panel.add(lblFelosztas);
        tfFelosztas = new JTextField();
        tfFelosztas.setBounds(180, yKoord, 380, 25);
        tfFelosztas.setToolTipText("Pl. upper/lower");
        panel.add(tfFelosztas);

        yKoord += 35;
        // 3. Gyakorlat
        JLabel lblGyakorlat = new JLabel("Gyakorlat neve:");
        lblGyakorlat.setBounds(20, yKoord, 150, 25);
        panel.add(lblGyakorlat);
        tfGyakorlat = new JTextField();
        tfGyakorlat.setBounds(180, yKoord, 380, 25);
        tfGyakorlat.setToolTipText("Pl. fekvenyomas");
        panel.add(tfGyakorlat);

        yKoord += 35;
        // 4. Szett
        JLabel lblSzett = new JLabel("Szett (pl. 2 bukasig):");
        lblSzett.setBounds(20, yKoord, 150, 25);
        panel.add(lblSzett);
        tfSzett = new JTextField();
        tfSzett.setBounds(180, yKoord, 380, 25);
        tfSzett.setToolTipText("Pl. 2 bukasig vagy 3 sorozat");
        panel.add(tfSzett);

        yKoord += 35;
        // 5. Ismétlés szám
        JLabel lblIsmetles = new JLabel("Ismétlés szám:");
        lblIsmetles.setBounds(20, yKoord, 150, 25);
        panel.add(lblIsmetles);
        tfIsmetles = new JTextField();
        tfIsmetles.setBounds(180, yKoord, 380, 25);
        tfIsmetles.setToolTipText("Pl. 10");
        panel.add(tfIsmetles);

        yKoord += 35;
        // 6. Kardió lépések
        JLabel lblCardio = new JLabel("Kardió (lépések száma):");
        lblCardio.setBounds(20, yKoord, 150, 25);
        panel.add(lblCardio);
        tfCardio = new JTextField();
        tfCardio.setBounds(180, yKoord, 380, 25);
        tfCardio.setToolTipText("Pl. 10000");
        panel.add(tfCardio);

        // --- LISTÁZÓ DOBOZ ---
        yKoord += 45;
        JLabel lblListaCim = new JLabel("Rögzített edzések:");
        lblListaCim.setBounds(20, yKoord, 200, 25);
        panel.add(lblListaCim);

        yKoord += 25;
        kiiratArea = new JTextArea();
        kiiratArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(kiiratArea);
        scrollPane.setBounds(20, yKoord, 540, 150);
        panel.add(scrollPane);

        // --- GOMBOK ---
        yKoord += 165;
        JButton hozzaadGomb = new JButton("Edzés rögzítése és mentése");
        hozzaadGomb.setBounds(20, yKoord, 260, 35);
        panel.add(hozzaadGomb);

        JButton kilepesGomb = new JButton("Kilépés");
        kilepesGomb.setBounds(300, yKoord, 260, 35);
        panel.add(kilepesGomb);

        // Adatok betöltése induláskor
        fajlbolBetoltEsFrissit();

        // Gomb eseménykezelése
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

                    // Létrehozás az új, dátumot is fogadó konstruktorral
                    EdzesAdat ujEdzes = new EdzesAdat(datumStr, hetiNap, felosztas, gyakorlat, szett, ismetles, cardio);

                    edzesLista.add(ujEdzes);
                    fajlbaMentEgyet(ujEdzes);
                    frissitUILista();

                    // Mezők kitakarítása mentés után
                    tfDatum.setText("");
                    tfHetiNap.setText("");
                    tfFelosztas.setText("");
                    tfGyakorlat.setText("");
                    tfSzett.setText("");
                    tfIsmetles.setText("");
                    tfCardio.setText("");

                    JOptionPane.showMessageDialog(null, "Sikeresen rögzítve!");

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "A heti napok száma és a kardió lépés szám egész szám kell legyen!", "Hiba", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        kilepesGomb.addActionListener(e -> System.exit(0));

        add(panel);
    }

    private void fajlbolBetoltEsFrissit() {
        File file = new File(fajlNev);
        if (!file.exists()) return;

        edzesLista.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String sor;
            while ((sor = reader.readLine()) != null) {
                String[] adatok = sor.split(";");
                if (adatok.length >= 7) {
                    String datumStr = adatok[0];
                    int hetiNap = Integer.parseInt(adatok[1]);
                    String felosztas = adatok[2];
                    String gyakorlat = adatok[3];
                    String szett = adatok[4];
                    String ismetles = adatok[5];
                    int lepes = Integer.parseInt(adatok[6]);

                    edzesLista.add(new EdzesAdat(datumStr, hetiNap, felosztas, gyakorlat, szett, ismetles, lepes));
                }
            }
        } catch (IOException e) {
            System.out.println("Hiba olvasáskor: " + e.getMessage());
        }
        frissitUILista();
    }

    private void fajlbaMentEgyet(EdzesAdat edzes) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fajlNev, true))) {
            writer.println(edzes.toCsvString());
        } catch (IOException e) {
            System.out.println("Hiba mentéskor: " + e.getMessage());
        }
    }

    private void frissitUILista() {
        StringBuilder sb = new StringBuilder();
        for (EdzesAdat edzes : edzesLista) {
            sb.append(edzes.toString()).append("\n");
        }
        kiiratArea.setText(sb.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UiAblak().setVisible(true));
    }
}