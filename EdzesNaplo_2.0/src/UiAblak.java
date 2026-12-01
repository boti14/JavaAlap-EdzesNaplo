import javax.swing.*;
import java.awt.*;

public class UiAblak extends JFrame {
    private static final String KARTYA_MENU = "MENU";
    private static final String KARTYA_FELVITEL = "FELVITEL";
    private static final String KARTYA_LISTA = "LISTA";
    private static final String KARTYA_SZERKESZTES = "SZERKESZTES";
    private static final String KARTYA_STATISZTIKA = "STATISZTIKA";

    private final AdatbazisKezelo adatbazisKezelo = new AdatbazisKezelo();
    private final CardLayout kartyaElrendezes = new CardLayout();
    private final JPanel foPanel = new JPanel(kartyaElrendezes);

    private final ListazoPanel listazoPanel;
    private final ModositoTorloPanel modositoTorloPanel;
    private final StatisztikaPanel statisztikaPanel;

    public UiAblak() {
        setTitle("Edzés Naplózó - Féléves Projekt");
        setSize(640, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        AdatfelvitelPanel adatfelvitelPanel = new AdatfelvitelPanel(
                adatbazisKezelo,
                () -> kartyaMutatasa(KARTYA_MENU),
                () -> kartyaMutatasa(KARTYA_LISTA)
        );

        listazoPanel = new ListazoPanel(
                adatbazisKezelo,
                () -> kartyaMutatasa(KARTYA_MENU),
                () -> kartyaMutatasa(KARTYA_FELVITEL),
                () -> kartyaMutatasa(KARTYA_SZERKESZTES)
        );

        modositoTorloPanel = new ModositoTorloPanel(
                adatbazisKezelo,
                () -> kartyaMutatasa(KARTYA_MENU)
        );

        statisztikaPanel = new StatisztikaPanel(
                adatbazisKezelo,
                () -> kartyaMutatasa(KARTYA_MENU)
        );

        foPanel.add(nyitokepernyoPanel(), KARTYA_MENU);
        foPanel.add(adatfelvitelPanel, KARTYA_FELVITEL);
        foPanel.add(listazoPanel, KARTYA_LISTA);
        foPanel.add(modositoTorloPanel, KARTYA_SZERKESZTES);
        foPanel.add(statisztikaPanel, KARTYA_STATISZTIKA);

        add(foPanel);
        kartyaMutatasa(KARTYA_MENU);
    }

    private void kartyaMutatasa(String kartyaNev) {
        if (KARTYA_LISTA.equals(kartyaNev)) {
            listazoPanel.adatokFrissitese();
        } else if (KARTYA_SZERKESZTES.equals(kartyaNev)) {
            modositoTorloPanel.adatokFrissitese();
        } else if (KARTYA_STATISZTIKA.equals(kartyaNev)) {
            statisztikaPanel.adatokFrissitese();
        }
        kartyaElrendezes.show(foPanel, kartyaNev);
    }

    private JPanel nyitokepernyoPanel() {
        JPanel panel = new JPanel(null);

        JLabel lblCim = new JLabel("Edzés Naplózó", SwingConstants.CENTER);
        lblCim.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblCim.setBounds(70, 45, 500, 40);
        panel.add(lblCim);

        JLabel lblAlcim = new JLabel("Válassz a modulok közül:", SwingConstants.CENTER);
        lblAlcim.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lblAlcim.setBounds(70, 88, 500, 25);
        panel.add(lblAlcim);

        JButton btnFelvitel = new JButton("Adatfelvitel");
        btnFelvitel.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnFelvitel.setBounds(170, 145, 300, 46);
        btnFelvitel.addActionListener(e -> kartyaMutatasa(KARTYA_FELVITEL));
        panel.add(btnFelvitel);

        JButton btnListazo = new JButton("Listázó és szűrő");
        btnListazo.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnListazo.setBounds(170, 203, 300, 46);
        btnListazo.addActionListener(e -> kartyaMutatasa(KARTYA_LISTA));
        panel.add(btnListazo);

        JButton btnModositoTorlo = new JButton("Módosító / Törlő");
        btnModositoTorlo.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnModositoTorlo.setBounds(170, 261, 300, 46);
        btnModositoTorlo.addActionListener(e -> kartyaMutatasa(KARTYA_SZERKESZTES));
        panel.add(btnModositoTorlo);

        JButton btnStatisztika = new JButton("Statisztikák");
        btnStatisztika.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnStatisztika.setBounds(170, 319, 300, 46);
        btnStatisztika.addActionListener(e -> kartyaMutatasa(KARTYA_STATISZTIKA));
        panel.add(btnStatisztika);

        JButton btnKilepes = new JButton("Kilépés");
        btnKilepes.setBounds(170, 415, 300, 38);
        btnKilepes.addActionListener(e -> System.exit(0));
        panel.add(btnKilepes);

        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UiAblak().setVisible(true));
    }
}