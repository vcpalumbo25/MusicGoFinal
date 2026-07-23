package musicgo.control;

import musicgo.control.gestion.GestorUsuarios;
import musicgo.model.Usuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class RegistroUserController {

    @FXML private TextField txtUsuario;
    @FXML private TextField txtAlias;
    @FXML private TextField txtCorreo;
    @FXML private PasswordField txtPassword;
    @FXML private PasswordField txtConfirmar;

    @FXML private Label lblErrorUsuario;
    @FXML private Label lblErrorCorreo;
    @FXML private Label lblErrorPassword;
    @FXML private Label lblErrorConfirmar;


    private GestorUsuarios gestor = GestorUsuarios.getInstance();

    @FXML
    protected void onGuardarClick(ActionEvent event) {
        limpiarErrores();
        boolean formularioValido = true;

        TextField[] campos = {txtUsuario, txtAlias, txtCorreo, txtPassword, txtConfirmar};
        for (TextField campo : campos) {
            if (campo.getText().trim().isEmpty()) {
                campo.getStyleClass().add("error-borde");
                formularioValido = false;
            }
        }

        if (!formularioValido) {
            return; // Detener si hay campos vacíos
        }

        // Obtener los textos limpios
        String user = txtUsuario.getText().trim();
        String alias = txtAlias.getText().trim();
        String correo = txtCorreo.getText().trim();
        String pass = txtPassword.getText();
        String confirm = txtConfirmar.getText();

        // Validar que el usuario no exista
        if (gestor.existeUsuario(user)) {
            mostrarError(txtUsuario,lblErrorUsuario, "Este nombre de usuario ya está en uso.");
            formularioValido = false;
        }


        if (!correo.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            mostrarError(txtCorreo, lblErrorCorreo, "Ingresa un correo válido");
            formularioValido = false;
        } else if (existeCorreo(correo)) {
            // Validar que el correo no esté registrado previamente
            mostrarError(txtCorreo, lblErrorCorreo, "Este correo ya se encuentra registrado.");
            formularioValido = false;
        }


        if (txtPassword.getText().length() < 6) {
            mostrarError(txtPassword, lblErrorPassword, "Min 6 caracteres.");
            formularioValido = false;
        }

        // Validar que las contraseñas coincidan
        if (!txtConfirmar.getText().equals(txtPassword.getText())) {
            mostrarError(txtConfirmar, lblErrorConfirmar, "No coinciden.");
            formularioValido = false;
        }

        //Si todo bien, se crea el usuario
        if (formularioValido) {
            gestor.crearUsuario(user, alias, correo, pass);
            System.out.println("Registro exitoso");

            // Navegar de vuelta al login
            volver(event);
        }
    }

    @FXML
    protected void onVolverClick(ActionEvent event) {
        volver(event);
    }


    private void mostrarError(TextField campo, Label labelError, String mensaje) {
        if (!campo.getStyleClass().contains("error-borde")) {
            campo.getStyleClass().add("error-borde");
        }
        labelError.setText(mensaje);
        labelError.setVisible(true);
        labelError.setManaged(true); // Permite que el Label ocupe espacio en el VBox
    }


    private void limpiarErrores() {
        // Quitamos los bordes rojos
        txtUsuario.getStyleClass().remove("error-borde");
        txtCorreo.getStyleClass().remove("error-borde");
        txtPassword.getStyleClass().remove("error-borde");
        txtConfirmar.getStyleClass().remove("error-borde");

        // Ocultamos las etiquetas de texto
        ocultarLabelError(lblErrorUsuario);
        ocultarLabelError(lblErrorCorreo);
        ocultarLabelError(lblErrorPassword);
        ocultarLabelError(lblErrorConfirmar);
    }

    private void ocultarLabelError(Label label) {
        label.setVisible(false);
        label.setManaged(false); // Hace que el Label deje de ocupar espacio
    }



    private boolean existeCorreo(String correoABuscar) {
        for (Usuario u : gestor.getListaUsuarios()) {
            if (u.getCorreo().equalsIgnoreCase(correoABuscar)) {
                return true;
            }
        }
        return false;
    }

    private void volver(ActionEvent event) {
        try {
            Node fuente = (Node) event.getSource();
            Stage stage = (Stage) fuente.getScene().getWindow();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/musicgo/view/registro-view.fxml"));
            Parent root = loader.load();

            stage.setScene(new Scene(root, 960, 540));
        } catch (IOException e) {
            System.err.println("Error al cargar la vista de Registro: " + e.getMessage());
        }
    }
}