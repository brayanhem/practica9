package videojuego;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        VistaJuego vistaJuego = new VistaJuego();
        Scene escena = new Scene(vistaJuego);
        escena.setOnKeyPressed(event -> vistaJuego.manejarTecla(event.getCode()));

        stage.setTitle("Nave Espacial");
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}