package musicgo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import musicgo.control.gestion.GestorCatalogo;
import musicgo.control.gestion.GestorUsuarios;
import musicgo.model.ArchivoJSON;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // Carga la primera pantalla: Welcome View
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/musicgo/view/bienvenida-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 960, 540);

        // Sin barra superior del sistema operativo (Undecorated)
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setTitle("MusicGo");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {

        launch(args);
    }
}