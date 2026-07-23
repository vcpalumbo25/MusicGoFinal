package musicgo.control;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import musicgo.control.gestion.GestorCatalogo;
import musicgo.model.Cancion;
import musicgo.model.Podcast;

import java.io.IOException;

public class RegistroCatController {

    @FXML private ComboBox<String> cbTipoAudio;

    // Campos Comunes
    @FXML private TextField txtId;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtDuracion;

    // Contenedores dinámicos
    @FXML private VBox vboxCancion;
    @FXML private VBox vboxPodcast;

    // Campos Canción
    @FXML private TextField txtArtista;
    @FXML private TextField txtGenero;
    @FXML private TextField txtAlbum;

    // Campos Podcast
    @FXML private TextField txtAnfitrion;
    @FXML private TextField txtEpisodio;
    @FXML private TextField txtTematica;
    @FXML private TextField txtDescripcion;

    @FXML private Label lblError;

    @FXML
    public void initialize() {
        cbTipoAudio.setValue("Canción");

        // Listener para cambiar el formulario dinámicamente
        cbTipoAudio.valueProperty().addListener((obs, oldVal, newVal) -> {
            if ("Canción".equals(newVal)) {
                vboxCancion.setVisible(true);
                vboxCancion.setManaged(true);
                vboxPodcast.setVisible(false);
                vboxPodcast.setManaged(false);
            } else {
                vboxCancion.setVisible(false);
                vboxCancion.setManaged(false);
                vboxPodcast.setVisible(true);
                vboxPodcast.setManaged(true);
            }
        });
    }

    @FXML
    private void onGuardarClick() {
        try {
            String id = txtId.getText().trim();
            String titulo = txtTitulo.getText().trim();
            String tipo = cbTipoAudio.getValue();

            if (id.isEmpty() || titulo.isEmpty() || txtDuracion.getText().isEmpty()) {
                mostrarError("Los campos básicos (ID, Título, Duración) son obligatorios.");
                return;
            }

            int duracion = Integer.parseInt(txtDuracion.getText().trim());
            GestorCatalogo gestor = GestorCatalogo.getInstance();

            if (gestor.existeAudio(id)) {
                mostrarError("El ID ya está registrado en el catálogo.");
                return;
            }

            if ("Canción".equals(tipo)) {
                // Instanciar Cancion
                String artista = txtArtista.getText().trim();
                String album = txtAlbum.getText().trim();
                String genero = txtGenero.getText().trim();

                Cancion nuevaCancion = new Cancion(id, titulo, duracion, artista, album, genero);
                gestor.agregarAudio(nuevaCancion);

            } else {
                // Instanciar Podcast
                String anfitrion = txtAnfitrion.getText().trim();
                int episodio = Integer.parseInt(txtEpisodio.getText().trim());
                String tematica = txtTematica.getText().trim();
                String descripcion = txtDescripcion.getText().trim();

                Podcast nuevoPodcast = new Podcast(id, titulo, duracion, episodio, anfitrion, descripcion, tematica);
                gestor.agregarAudio(nuevoPodcast);
            }

            // Si guarda exitosamente, vuelve al catálogo
            onVolverClick();

        } catch (NumberFormatException ex) {
            mostrarError("La duración y/o el episodio deben ser números enteros.");
        } catch (Exception ex) {
            mostrarError("Ocurrió un error inesperado. Verifica los datos.");
        }
    }

    @FXML
    private void onVolverClick() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/musicgo/view/vista-catalogo-view.fxml"));
            Stage stage = (Stage) cbTipoAudio.getScene().getWindow();
            stage.setScene(new Scene(root, stage.getScene().getWidth(), stage.getScene().getHeight()));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }
}