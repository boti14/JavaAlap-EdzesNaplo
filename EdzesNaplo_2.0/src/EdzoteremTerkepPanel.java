import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.util.List;

public class EdzoteremTerkepPanel extends JPanel {
    private final EdzoteremKereso kereső = new EdzoteremKereso();
    private final DefaultListModel<EdzoteremKereso.EdzoteremTalalat> talalatModell = new DefaultListModel<>();
    private final JList<EdzoteremKereso.EdzoteremTalalat> talalatLista = new JList<>(talalatModell);

    private final JTextField tfVaros = new JTextField();
    private final JComboBox<Integer> cbSugarKm = new JComboBox<>(new Integer[]{2, 5, 10, 20});
    private final JButton btnKereses = new JButton("Keresés");
    private final JButton btnMegnyit = new JButton("Megnyitás OpenStreetMap-en");
    private final JLabel lblAllapot = new JLabel("Adj meg egy települést és kattints a Keresés gombra.");

    private SwingWorker<List<EdzoteremKereso.EdzoteremTalalat>, Void> aktivWorker;

    public EdzoteremTerkepPanel(Runnable visszaMenuCallback) {
        setLayout(null);

        JLabel lblFejlec = new JLabel("Edzőtermek keresése");
        lblFejlec.setFont(new Font("SansSerif", Font.BOLD, 19));
        lblFejlec.setBounds(20, 15, 360, 30);
        add(lblFejlec);

        JButton btnVissza = new JButton("Vissza a nyitóképernyőre");
        btnVissza.setBounds(390, 18, 210, 28);
        btnVissza.addActionListener(e -> visszaMenuCallback.run());
        add(btnVissza);

        JLabel lblVaros = new JLabel("Település:");
        lblVaros.setBounds(20, 62, 75, 25);
        add(lblVaros);

        tfVaros.setBounds(95, 62, 235, 25);
        tfVaros.setToolTipText("Pl. Sárospatak vagy Budapest");
        add(tfVaros);

        JLabel lblSugar = new JLabel("Sugár (km):");
        lblSugar.setBounds(340, 62, 75, 25);
        add(lblSugar);

        cbSugarKm.setSelectedItem(5);
        cbSugarKm.setBounds(415, 62, 70, 25);
        add(cbSugarKm);

        btnKereses.setBounds(495, 62, 105, 25);
        btnKereses.addActionListener(e -> inditsKeresest());
        add(btnKereses);

        lblAllapot.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblAllapot.setBounds(20, 94, 580, 22);
        add(lblAllapot);

        talalatLista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(talalatLista);
        scrollPane.setBounds(20, 122, 580, 415);
        add(scrollPane);

        btnMegnyit.setBounds(20, 552, 580, 38);
        btnMegnyit.addActionListener(e -> nyisdMegKijeloltet());
        add(btnMegnyit);
    }

    private void inditsKeresest() {
        String varos = tfVaros.getText().trim();
        Integer sugarKm = (Integer) cbSugarKm.getSelectedItem();
        int sugarMeter = (sugarKm == null ? 5 : sugarKm) * 1000;

        if (varos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kérlek add meg a település nevét!", "Hiányzó adat", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (aktivWorker != null && !aktivWorker.isDone()) {
            aktivWorker.cancel(true);
        }

        btnKereses.setEnabled(false);
        lblAllapot.setText("Lekérdezés folyamatban (" + varos + ", " + (sugarMeter / 1000) + " km)...");
        talalatModell.clear();

        aktivWorker = new SwingWorker<>() {
            @Override
            protected List<EdzoteremKereso.EdzoteremTalalat> doInBackground() throws Exception {
                return kereső.keresesVarosAlapjan(varos, sugarMeter);
            }

            @Override
            protected void done() {
                btnKereses.setEnabled(true);
                if (isCancelled()) {
                    lblAllapot.setText("Keresés megszakítva.");
                    return;
                }
                try {
                    List<EdzoteremKereso.EdzoteremTalalat> eredmeny = get();
                    for (EdzoteremKereso.EdzoteremTalalat t : eredmeny) {
                        talalatModell.addElement(t);
                    }
                    lblAllapot.setText("Találatok száma: " + eredmeny.size());
                    if (!eredmeny.isEmpty()) {
                        talalatLista.setSelectedIndex(0);
                    }
                } catch (Exception ex) {
                    Throwable oka = (ex.getCause() != null) ? ex.getCause() : ex;
                    lblAllapot.setText("Hiba történt a lekérdezés során.");
                    JOptionPane.showMessageDialog(
                            EdzoteremTerkepPanel.this,
                            oka.getMessage(),
                            "Lekérdezési hiba",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        aktivWorker.execute();
    }

    private void nyisdMegKijeloltet() {
        EdzoteremKereso.EdzoteremTalalat kijelolt = talalatLista.getSelectedValue();
        if (kijelolt == null) {
            JOptionPane.showMessageDialog(this, "Előbb válassz ki egy edzőtermet a listából!", "Figyelem", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(kijelolt.osmUrl()));
            } else {
                JOptionPane.showMessageDialog(this, "Link:\n" + kijelolt.osmUrl());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Nem sikerült megnyitni a böngészőt: " + ex.getMessage(), "Hiba", JOptionPane.ERROR_MESSAGE);
        }
    }
}