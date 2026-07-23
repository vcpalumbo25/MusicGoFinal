package musicgo.control;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.util.Optional;

// Importaciones necesarias para interactuar con los datos del usuario
import musicgo.control.gestion.GestorUsuarios;
import musicgo.model.Usuario;

public class LoginController {

    @FXML
    private TextField txtUsuario;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblError;

    @FXML
    protected void onHelloButtonClick() {
        lblError.setText("");

        txtUsuario.getStyleClass().remove("campo-error");
        txtPassword.getStyleClass().remove("campo-error");

        boolean hayError = false;
        String user = txtUsuario.getText().trim();
        String password = txtPassword.getText().trim();

        if (user.isEmpty()) {
            txtUsuario.getStyleClass().add("campo-error");
            hayError = true;
        }

        if (password.isEmpty()) {
            txtPassword.getStyleClass().add("campo-error");
            hayError = true;
        }

        if (hayError) {
            return;
        }

        // Accedemos a la instancia del gestor de usuarios
        GestorUsuarios gestorUsuarios = GestorUsuarios.getInstance();

        // Buscamos el usuario introducido en la lista
        Usuario usuarioEncontrado = gestorUsuarios.buscarUsuarioPorUser(user);

        // Verificamos si existe y si su contraseña coincide (asumiendo que Usuario tiene getContrasena())
        if (usuarioEncontrado != null && usuarioEncontrado.getContrasena().equals(password)) {
            System.out.println("Validacion exitosa - Iniciando sesión para: " + user);
            irAVentanaPrincipal(usuarioEncontrado);
        } else {
            // Mostrar alerta de credenciales incorrectas
            mostrarErrorLogin();
        }
    }

    private void irAVentanaPrincipal(Usuario usuarioLogueado) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/musicgo/view/principal-view.fxml"));
            Parent root = loader.load();

            PrincipalController controladorPrincipal = loader.getController();
            controladorPrincipal.initData(usuarioLogueado);

            Stage stage = (Stage) txtUsuario.getScene().getWindow();

            double anchoFijo = stage.getScene().getWidth();
            double altoFijo = stage.getScene().getHeight();


            Scene scene = new Scene(root, anchoFijo, altoFijo);
            stage.setResizable(false);

            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();


        } catch (IOException e) {
            System.out.println("Error al cargar la ventana principal: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void mostrarErrorLogin() {
        lblError.setText("Usuario o contraseña incorrectos. Inténtalo de nuevo.");
    }

    @FXML
    protected void onVolverClick() {
        try {
            // Ajusta la ruta exacta de tu archivo FXML según tu estructura
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/musicgo/view/registro-view.fxml"));
            Parent root = loader.load();

            // Usamos setRoot para mantener el tamaño perfecto de 960x540 sin cortes
            Stage stage = (Stage) txtUsuario.getScene().getWindow();
            stage.getScene().setRoot(root);

        } catch (IOException e) {
            System.err.println("Error al cargar la vista de registro: " + e.getMessage());
            e.printStackTrace();
        }
    }
}