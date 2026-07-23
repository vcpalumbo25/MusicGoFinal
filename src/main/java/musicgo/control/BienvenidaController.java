package musicgo.control;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import musicgo.control.gestion.GestorCatalogo;
import musicgo.control.gestion.GestorUsuarios;
import musicgo.model.ArchivoJSON;

import java.io.IOException;
import java.util.Optional;

public class BienvenidaController {

    @FXML
    protected void onContinuarClick(ActionEvent event) {
        Node fuente = (Node) event.getSource();
        Stage stage = (Stage) fuente.getScene().getWindow();
        Parent rootActual = fuente.getScene().getRoot();

        // Transición
        FadeTransition fadeOut = new FadeTransition(Duration.millis(350), rootActual);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        fadeOut.setOnFinished(e -> {
            try {

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/musicgo/view/registro-view.fxml"));
                Parent nuevoRoot = loader.load();

                nuevoRoot.setOpacity(0.0);
                Scene nuevaEscena = new Scene(nuevoRoot);
                stage.setScene(nuevaEscena);

                // Transición de entrada (Fade In)
                FadeTransition fadeIn = new FadeTransition(Duration.millis(350), nuevoRoot);
                fadeIn.setFromValue(0.0);
                fadeIn.setToValue(1.0);
                fadeIn.play();

            } catch (IOException ex) {
                System.err.println("Error al cargar la vista de Login: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        fadeOut.play();
    }

    @FXML
    protected void onCerrarClick() {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setHeaderText("¿Deseas salir de MusicGO?");

        // Forzamos el modal sin barra nativa de ventanas
        Stage stage = (Stage) alerta.getDialogPane().getScene().getWindow();
        stage.initStyle(StageStyle.UNDECORATED);

        // Inyectamos nuestro CSS
        DialogPane dialogPane = alerta.getDialogPane();
        try {
            dialogPane.getStylesheets().add(getClass().getResource("/musicgo/view/style.css").toExternalForm());
            dialogPane.getStyleClass().add("mi-modal");
        } catch (Exception e) {
            System.out.println("Error al cargar CSS del modal: " + e.getMessage());
            e.printStackTrace();
        }

        Optional<ButtonType> resultado = alerta.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {

            // GUARDAMOS LOS DATOS
            ArchivoJSON archivo = new ArchivoJSON("src/main/resources/datos.json");
            GestorCatalogo catalogo = GestorCatalogo.getInstance();
            GestorUsuarios usuarios = GestorUsuarios.getInstance();

            archivo.guardarDatos(usuarios.getListaUsuarios(), catalogo.getListaAudios(), catalogo.getListaProductos());

            // Cerramos la aplicación
            Platform.exit();
            System.exit(0);
        }
    }
}