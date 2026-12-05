package cl.eternaluz;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader fxmlLoader = new FXMLLoader(
                App.class.getResource("/view/menu-view.fxml")
        );

        Scene scene = new Scene(fxmlLoader.load());

        stage.setTitle("Eterna Luz - Sistema de Gestión Funeraria");
        stage.setScene(scene);
        stage.show();
    }
}