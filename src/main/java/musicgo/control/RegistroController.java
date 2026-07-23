package musicgo.control;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.stage.StageStyle;
import musicgo.control.gestion.GestorCatalogo;
import musicgo.control.gestion.GestorUsuarios;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import musicgo.model.ArchivoJSON;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class RegistroController implements Initializable {

    @FXML private Button btnRegistrarUsuarios;
    @FXML private Button btnRegistrarCatalogo;
    @FXML private Button btnContinuar;

    // Instancias Singleton de los Gestores
    private GestorUsuarios gestorUsuarios = GestorUsuarios.getInstance();
    private GestorCatalogo gestorCatalogo = GestorCatalogo.getInstance();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        validarRequisitosContinuar();
    }

    /*Evalúa si hay al menos 1 usuario y 1 audio en catálogo.
    Si no se cumple, el botón CONTINUAR permanece deshabilitado.*/
    private void validarRequisitosContinuar() {
        boolean tieneUsuarios = gestorUsuarios.getListaUsuarios() != null && !gestorUsuarios.getListaUsuarios().isEmpty();
        boolean tieneAudios = gestorCatalogo.getListaAudios() != null && !gestorCatalogo.getListaAudios().isEmpty();

        // Habilita el botón SOLO si se cumplen ambas condiciones
        btnContinuar.setDisable(!(tieneUsuarios && tieneAudios));
    }

    @FXML
    protected void onRegistrarUsuariosClick(ActionEvent event) {
        navegarA(event, "/musicgo/view/registro-user-view.fxml");
    }

    @FXML
    protected void onRegistrarCatalogoClick(ActionEvent event) {
        navegarA(event, "/musicgo/view/vista-catalogo-view.fxml");
    }

    @FXML
    protected void onContinuarClick(ActionEvent event) {
        navegarA(event, "/musicgo/view/login-view.fxml");
    }

    @FXML
    protected void onCerrarClick(ActionEvent event) {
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

    private void navegarA(ActionEvent event, String rutaFXML) {
        try {
            Node fuente = (Node) event.getSource();
            Stage stage = (Stage) fuente.getScene().getWindow();

            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFXML));
            Parent root = loader.load();

            stage.getScene().setRoot(root);
        } catch (IOException e) {
            System.err.println("Error al cargar la vista " + rutaFXML + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}