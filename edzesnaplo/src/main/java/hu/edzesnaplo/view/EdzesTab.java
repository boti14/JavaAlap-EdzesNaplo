package hu.edzesnaplo.view;

import hu.edzesnaplo.dao.EdzesDao;
import hu.edzesnaplo.model.Edzes;
import hu.edzesnaplo.service.CsvExporter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.time.LocalDate;

public class EdzesTab extends BorderPane {

    private final EdzesDao dao = new EdzesDao();
    private final ObservableList<Edzes> adatok = FXCollections.observableArrayList();
    private final TableView<Edzes> tabla = new TableView<>(adatok);

    private final DatePicker datumPicker = new DatePicker(LocalDate.now());
    private final Spinner<Integer> idoSpinner = new Spinner<>(0, 600, 60, 5);
    private final TextField megjegyzesField = new TextField();

    public EdzesTab() {
        setPadding(new Insets(10));

        TableColumn<Edzes, String> datumCol = new TableColumn<>("Dátum");
        datumCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDatum().toString()));

        TableColumn<Edzes, String> idoCol = new TableColumn<>("Időtartam (perc)");
        idoCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getIdotartamPerc())));

        TableColumn<Edzes, String> megjCol = new TableColumn<>("Megjegyzés");
        megjCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMegjegyzes()));
        megjCol.setPrefWidth(400);

        tabla.getColumns().addAll(datumCol, idoCol, megjCol);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        setCenter(tabla);

        idoSpinner.setEditable(true);
        megjegyzesField.setPromptText("Megjegyzés");
        HBox.setHgrow(megjegyzesField, javafx.scene.layout.Priority.ALWAYS);

        Button hozzaad = new Button("Hozzáadás");
        hozzaad.setOnAction(e -> hozzaadas());

        Button torles = new Button("Kijelölt törlése");
        torles.setOnAction(e -> torles());

        Button export = new Button("Export CSV...");
        export.setOnAction(e -> exportCsv());

        HBox urlap = new HBox(8,
                new Label("Dátum:"), datumPicker,
                new Label("Perc:"), idoSpinner,
                megjegyzesField, hozzaad);
        urlap.setPadding(new Insets(10, 0, 0, 0));

        HBox gombok = new HBox(8, torles, export);
        gombok.setPadding(new Insets(8, 0, 0, 0));

        javafx.scene.layout.VBox also = new javafx.scene.layout.VBox(urlap, gombok);
        setBottom(also);

        frissit();
    }

    private void frissit() {
        adatok.setAll(dao.findAll());
    }

    private void hozzaadas() {
        LocalDate datum = datumPicker.getValue();
        if (datum == null) {
            hiba("Válassz dátumot!");
            return;
        }
        try {
            dao.insert(new Edzes(datum, idoSpinner.getValue(), megjegyzesField.getText().trim()));
            megjegyzesField.clear();
            frissit();
        } catch (RuntimeException ex) {
            hiba(ex.getMessage());
        }
    }

    private void torles() {
        Edzes kijelolt = tabla.getSelectionModel().getSelectedItem();
        if (kijelolt == null) {
            hiba("Előbb jelölj ki egy edzést!");
            return;
        }
        try {
            dao.delete(kijelolt.getId());
            frissit();
        } catch (RuntimeException ex) {
            hiba(ex.getMessage());
        }
    }

    private void exportCsv() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Edzések exportálása");
        fc.setInitialFileName("edzesek.csv");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV fájl", "*.csv"));
        File fajl = fc.showSaveDialog(getScene().getWindow());
        if (fajl == null) {
            return;
        }
        try {
            CsvExporter.exportEdzesek(adatok, fajl.toPath());
            new Alert(Alert.AlertType.INFORMATION, "Sikeres export:\n" + fajl.getAbsolutePath()).showAndWait();
        } catch (Exception ex) {
            hiba("Az export nem sikerült: " + ex.getMessage());
        }
    }

    private void hiba(String uzenet) {
        new Alert(Alert.AlertType.ERROR, uzenet).showAndWait();
    }
}
