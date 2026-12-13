package org.example.proyecto_arriendo_de_equipo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/principal-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Arriendo de equipos audiovisuales");
        stage.setScene(scene);
        stage.show();
    }

    public static String hojaEstilos() {
        return Objects.requireNonNull(App.class.getResource("css/estilos.css")).toExternalForm();
    }
}

