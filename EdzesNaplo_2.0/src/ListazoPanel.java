import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ListazoPanel extends JPanel {
    private final AdatbazisKezelo adatbazisKezelo;
    private final DefaultListModel<AlkalomSor> alkalomListaModell = new DefaultListModel<>();
    private final JList<AlkalomSor> alkalomListaKomponens = new JList<>(alkalomListaModell);
    private final JTextArea reszletekArea = new JTextArea();

    private final JTextField tfSzuroGyakorlat = new JTextField();
    private final JTextField tfSzuroDatum = new JTextField();

    public ListazoPanel(AdatbazisKezelo adatbazisKezelo, Runnable visszaMenuCallback, Runnable ugrasFelvitelCallback, Runnable ugrasSzerkesztesCallback) {
        this.adatbazisKezelo = adatbazisKezelo;
        setLayout(null);

        JLabel lblFejlec = new JLabel("Rögzített edzésalkalmak");
        lblFejlec.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblFejlec.setBounds(20, 15, 320, 30);
        add(lblFejlec);

        JButton btnVissza = new JButton("Vissza a nyitóképernyőre");
        btnVissza.setBounds(390, 18, 210, 28);
        btnVissza.addActionListener(e -> visszaMenuCallback.run());
        add(btnVissza);

        // --- Szűrés ---
        JLabel lblGy = new JLabel("Gyakorlat:");
        lblGy.setBounds(20, 62, 75, 25);
        add(lblGy);
        tfSzuroGyakorlat.setBounds(95, 62, 150, 25);
        tfSzuroGyakorlat.setToolTipText("Pl. tbar vagy mellbol nyomas");
        add(tfSzuroGyakorlat);

        JLabel lblD = new JLabel("Dátum:");
        lblD.setBounds(255, 62, 50, 25);
        add(lblD);
        tfSzuroDatum.setBounds(305, 62, 110, 25);
        tfSzuroDatum.setToolTipText("ÉÉÉÉ-HH-NN vagy ÉÉÉÉ.HH.NN");
        add(tfSzuroDatum);

        JButton btnSzures = new JButton("Szűrés");
        btnSzures.setBounds(423, 62, 82, 25);
        btnSzures.addActionListener(e -> frissitElemekkel(
                this.adatbazisKezelo.alkalmakSzurese(tfSzuroGyakorlat.getText(), tfSzuroDatum.getText())
        ));
        add(btnSzures);

        JButton btnOsszes = new JButton("Mind");
        btnOsszes.setBounds(512, 62, 88, 25);
        btnOsszes.addActionListener(e -> {
            tfSzuroGyakorlat.setText("");
            tfSzuroDatum.setText("");
            adatokFrissitese();
        });
        add(btnOsszes);

        // --- Alkalmak listája ---
        alkalomListaKomponens.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        alkalomListaKomponens.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                AlkalomSor kijelolt = alkalomListaKomponens.getSelectedValue();
                mutasdAlkalomReszleteit(kijelolt == null ? null : kijelolt.alkalom);
            }
        });
        JScrollPane alkalomScroll = new JScrollPane(alkalomListaKomponens);
        alkalomScroll.setBounds(20, 98, 580, 175);
        add(alkalomScroll);

        // --- Kijelölt alkalom gyakorlatsora ---
        JLabel lblReszletek = new JLabel("Kijelölt alkalom gyakorlatai:");
        lblReszletek.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblReszletek.setBounds(20, 282, 300, 22);
        add(lblReszletek);

        reszletekArea.setEditable(false);
        reszletekArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane reszletekScroll = new JScrollPane(reszletekArea);
        reszletekScroll.setBounds(20, 306, 580, 235);
        add(reszletekScroll);

        // --- Alsó navigációs gombok ---
        JButton btnUjFelvitel = new JButton("Új alkalom felvétele");
        btnUjFelvitel.setBounds(20, 560, 280, 38);
        btnUjFelvitel.addActionListener(e -> ugrasFelvitelCallback.run());
        add(btnUjFelvitel);

        JButton btnKezeles = new JButton("Módosítás / Törlés nézet");
        btnKezeles.setBounds(320, 560, 280, 38);
        btnKezeles.addActionListener(e -> ugrasSzerkesztesCallback.run());
        add(btnKezeles);
    }

    public void adatokFrissitese() {
        frissitElemekkel(adatbazisKezelo.alkalmakSzurese(tfSzuroGyakorlat.getText(), tfSzuroDatum.getText()));
    }

    private void frissitElemekkel(List<EdzesAlkalom> alkalmak) {
        alkalomListaModell.clear();
        for (EdzesAlkalom alkalom : alkalmak) {
            alkalomListaModell.addElement(new AlkalomSor(alkalom));
        }
        if (!alkalomListaModell.isEmpty()) {
            alkalomListaKomponens.setSelectedIndex(0);
            mutasdAlkalomReszleteit(alkalomListaModell.getElementAt(0).alkalom);
        } else {
            reszletekArea.setText("Nincs megjeleníthető edzésalkalom.");
        }
    }

    private void mutasdAlkalomReszleteit(EdzesAlkalom alkalom) {
        if (alkalom == null) {
            reszletekArea.setText("");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(alkalom.getDatum()).append(" - ");
        sb.append(alkalom.getFelosztas().isEmpty() ? "(nincs felosztás)" : alkalom.getFelosztas());
        sb.append("\n--------------------------------------------------\n");

        List<GyakorlatTetel> gyakorlatok = alkalom.getGyakorlatok();
        if (gyakorlatok.isEmpty()) {
            sb.append("(Nincs rögzített gyakorlat ehhez az alkalomhoz.)");
        } else {
            for (int i = 0; i < gyakorlatok.size(); i++) {
                sb.append(i + 1).append(". ").append(gyakorlatok.get(i)).append("\n");
            }
        }
        reszletekArea.setText(sb.toString());
        reszletekArea.setCaretPosition(0);
    }

    private record AlkalomSor(EdzesAlkalom alkalom) {
        @Override
        public String toString() {
            String felosztas = alkalom.getFelosztas().isEmpty() ? "nincs felosztás" : alkalom.getFelosztas();
            return alkalom.getDatum() + " - " + felosztas + " (" + alkalom.getGyakorlatok().size() + " gyakorlat)";
        }
    }
}