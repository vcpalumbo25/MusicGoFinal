package musicgo.control;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import musicgo.model.*;

import java.io.IOException;
import java.util.Optional;

public class DatosPlaylistController {

    @FXML private TextField txtNombrePlaylist;
    @FXML private FlowPane contenedorAudios;
    @FXML private Label lblError;

    private Usuario usuarioActual;
    private Playlist playlistTemporal;
    private String nombreOriginal; // Para validar si se le cambió el nombre al editar

    // Inicializa la ventana recibiendo el usuario y la playlist (nueva o existente)
    public void initData(Usuario usuario, Playlist playlist) {
        this.usuarioActual = usuario;
        this.playlistTemporal = playlist;
        this.nombreOriginal = playlist.getNombre();

        if (nombreOriginal != null && !nombreOriginal.isEmpty()) {
            txtNombrePlaylist.setText(nombreOriginal);
        }

        cargarTarjetas();
    }

    private void cargarTarjetas() {
        contenedorAudios.getChildren().clear();

        for (Audio a : playlistTemporal.getAudios()) {
            VBox tarjeta = new VBox(5);
            tarjeta.getStyleClass().add("tarjeta-audio");

            Label lblNombre = new Label(a.getTitulo());
            lblNombre.getStyleClass().add("nombre-playlist");

            // Validar de dónde sacar el autor
            String textoAutor = "Desconocido";
            if (a instanceof Cancion) {
                textoAutor = ((Cancion) a).getArtista();
            } else if (a instanceof Podcast) {
                textoAutor = ((Podcast) a).getAnfitrion();
            }
            Label lblAutor = new Label(textoAutor);
            lblAutor.getStyleClass().add("texto-autor");

            Label lblDuracion = new Label("Duración: " + a.getDuracion() + " s");
            lblDuracion.getStyleClass().add("texto-duracion");

            Region spacer = new Region();
            VBox.setVgrow(spacer, Priority.ALWAYS);

            HBox cajaBotones = new HBox(20);
            Button btnQuitar = new Button("Quitar");
            btnQuitar.getStyleClass().add("btn-quitar");
            btnQuitar.setOnAction(e -> quitarAudioConModal(a));

            Button btnPlay = new Button("Play");
            btnPlay.getStyleClass().add("btn-play");
            btnPlay.setOnAction(e -> reproducir(a));

            cajaBotones.getChildren().addAll(btnQuitar, spacer, btnPlay);
            tarjeta.getChildren().addAll(lblNombre, lblAutor, lblDuracion, spacer, cajaBotones);

            contenedorAudios.getChildren().add(tarjeta);
        }
    }

    private void reproducir(Audio a) {
        // Sumamos la duracion a las estadisticas del usuario
        usuarioActual.getEstadisticas().incrementarTiempoEscucha(a.getDuracion());
        System.out.println("Reproduciendo: " + a.getTitulo() + ". Estadísticas actualizadas.");
    }

    private void quitarAudioConModal(Audio a) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Quitar Audio");
        alert.setHeaderText("¿Seguro que deseas quitar '" + a.getTitulo() + "'?");
        alert.initStyle(StageStyle.UNDECORATED);

        try {
            alert.getDialogPane().getStylesheets().add(getClass().getResource("/musicgo/view/style.css").toExternalForm());
            alert.getDialogPane().getStyleClass().add("mi-modal");
        } catch (Exception ignored) {}

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            playlistTemporal.eliminarAudio(a.getId());
            cargarTarjetas(); // Recargamos para que desaparezca
        }
    }

    @FXML
    private void guardarYVolver() {
        String nuevoNombre = txtNombrePlaylist.getText().trim();

        if (nuevoNombre.isEmpty()) {
            mostrarError("El nombre no puede estar vacío");
            return;
        }

        // Valida si el nombre ya existe en OTRA playlist del usuario
        if (!nuevoNombre.equalsIgnoreCase(nombreOriginal) && usuarioActual.existePlaylist(nuevoNombre)) {
            mostrarError("Ya tienes una playlist con este nombre");
            return;
        }

        // Verificamos si es una playlist nueva ANTES de cambiarle el nombre
        boolean esNueva = (nombreOriginal == null || nombreOriginal.isEmpty());

        // Actualizamos el nombre en el objeto
        playlistTemporal.setNombre(nuevoNombre);

        // Guardamos o Actualizamos según corresponda
        if (esNueva) {
            // Es nueva: la agregamos a la lista
            usuarioActual.getMisPlaylists().add(playlistTemporal);
        }

        // Volvemos al menú principal
        cambiarVentana("/musicgo/view/principal-view.fxml");
    }

    @FXML
    private void irACatalogo() {
        // Guardamos el nombre ingresado temporalmente para no perderlo al ir y venir
        playlistTemporal.setNombre(txtNombrePlaylist.getText().trim());
        cambiarVentana("/musicgo/view/catalogo-view.fxml");
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    // Método generalizado para transiciones fijas
    private void cambiarVentana(String rutaFXML) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFXML));
            Parent root = loader.load();

            // Pasamos los datos dependiendo a qué controlador vayamos
            Object controller = loader.getController();
            if (controller instanceof PrincipalController) {
                ((PrincipalController) controller).initData(usuarioActual);
            }

            else if (controller instanceof CatalogoController) {
                ((CatalogoController) controller).initData(usuarioActual, playlistTemporal);
            }

            Stage stage = (Stage) txtNombrePlaylist.getScene().getWindow();

            // Forzar mismas dimensiones
            Scene scene = new Scene(root, stage.getScene().getWidth(), stage.getScene().getHeight());
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}