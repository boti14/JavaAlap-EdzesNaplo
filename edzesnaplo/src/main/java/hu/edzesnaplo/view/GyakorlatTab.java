package hu.edzesnaplo.view;

import hu.edzesnaplo.dao.GyakorlatDao;
import hu.edzesnaplo.model.Gyakorlat;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class GyakorlatTab extends BorderPane {

    private final GyakorlatDao dao = new GyakorlatDao();
    private final ObservableList<Gyakorlat> adatok = FXCollections.observableArrayList();
    private final TableView<Gyakorlat> tabla = new TableView<>(adatok);

    private final TextField nevField = new TextField();
    private final TextField izomField = new TextField();

    public GyakorlatTab() {
        setPadding(new Insets(10));

        TableColumn<Gyakorlat, String> nevCol = new TableColumn<>("Név");
        nevCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNev()));

        TableColumn<Gyakorlat, String> izomCol = new TableColumn<>("Izomcsoport");
        izomCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIzomcsoport()));

        tabla.getColumns().addAll(nevCol, izomCol);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        setCenter(tabla);

        nevField.setPromptText("Gyakorlat neve (pl. Fekvenyomás)");
        izomField.setPromptText("Izomcsoport (pl. Mell)");
        HBox.setHgrow(nevField, Priority.ALWAYS);
        HBox.setHgrow(izomField, Priority.ALWAYS);

        Button hozzaad = new Button("Hozzáadás");
        hozzaad.setOnAction(e -> hozzaadas());

        Button torles = new Button("Kijelölt törlése");
        torles.setOnAction(e -> torles());

        HBox urlap = new HBox(8, nevField, izomField, hozzaad);
        urlap.setPadding(new Insets(10, 0, 0, 0));
        HBox gombok = new HBox(8, torles);
        gombok.setPadding(new Insets(8, 0, 0, 0));
        setBottom(new VBox(urlap, gombok));

        frissit();
    }

    private void frissit() {
        adatok.setAll(dao.findAll());
    }

    private void hozzaadas() {
        String nev = nevField.getText().trim();
        if (nev.isEmpty()) {
            hiba("A név megadása kötelező!");
            return;
        }
        try {
            dao.insert(new Gyakorlat(nev, izomField.getText().trim()));
            nevField.clear();
            izomField.clear();
            frissit();
        } catch (RuntimeException ex) {
            hiba(ex.getMessage());
        }
    }

    private void torles() {
        Gyakorlat kijelolt = tabla.getSelectionModel().getSelectedItem();
        if (kijelolt == null) {
            hiba("Előbb jelölj ki egy gyakorlatot!");
            return;
        }
        try {
            dao.delete(kijelolt.getId());
            frissit();
        } catch (RuntimeException ex) {
            hiba(ex.getMessage());
        }
    }

    private void hiba(String uzenet) {
        new Alert(Alert.AlertType.ERROR, uzenet).showAndWait();
    }
}
