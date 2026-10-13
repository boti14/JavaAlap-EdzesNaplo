package hu.edzesnaplo;

import hu.edzesnaplo.db.Database;
import hu.edzesnaplo.view.EdzesTab;
import hu.edzesnaplo.view.GyakorlatTab;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void init() {
        // Adatbázis létrehozása / táblák inicializálása induláskor
        Database.init();
    }

    @Override
    public void start(Stage stage) {
        Tab edzesek = new Tab("Edzések", new EdzesTab());
        Tab gyakorlatok = new Tab("Gyakorlatok", new GyakorlatTab());
        edzesek.setClosable(false);
        gyakorlatok.setClosable(false);

        TabPane tabPane = new TabPane(edzesek, gyakorlatok);

        stage.setTitle("Edzésnapló");
        stage.setScene(new Scene(tabPane, 900, 600));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
