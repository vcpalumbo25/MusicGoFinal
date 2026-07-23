package musicgo.control;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import musicgo.control.gestion.GestorCatalogo;
import musicgo.model.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CatalogoController {

    @FXML private TextField txtBuscador;
    @FXML private Label lblInstruccion;
    @FXML private Label lblError;
    @FXML private FlowPane contenedorAudios;
    @FXML private Button btnGuardar;

    private Usuario usuarioActual;
    private Playlist playlistTemporal;

    // Listas para manejar la lógica
    private List<Audio> audiosAAgregar = new ArrayList<>();
    private int erroresSeleccionados = 0; // Cuenta cuántos audios "rojos" hay marcados

    public void initData(Usuario usuario, Playlist playlist) {
        this.usuarioActual = usuario;
        this.playlistTemporal = playlist;

        // Personalizamos el mensaje
        String nombreP = playlist.getNombre() == null || playlist.getNombre().isEmpty() ? "tu nueva playlist" : playlist.getNombre();
        lblInstruccion.setText("Selecciona las canciones que quieras guardar en " + nombreP);

        // Cargamos todos los audios inicialmente
        cargarCatalogo("");

        // Listener para la barra de búsqueda (filtra mientras escribes)
        txtBuscador.textProperty().addListener((observable, oldValue, newValue) -> {
            cargarCatalogo(newValue.toLowerCase());
        });
    }

    private void cargarCatalogo(String filtro) {
        contenedorAudios.getChildren().clear();

        List<Audio> catalogo = GestorCatalogo.getInstance().getListaAudios();
        for (Audio a : catalogo) {
            if (filtro.isEmpty() || a.getTitulo().toLowerCase().contains(filtro)) {
                crearTarjeta(a);
            }
        }
    }

    private void crearTarjeta(Audio a) {
        VBox tarjeta = new VBox(2);
        tarjeta.getStyleClass().add("tarjeta-catalogo");

        // Título que se ajusta si es muy largo
        Label lblNombre = new Label(a.getTitulo());
        lblNombre.getStyleClass().add("catalogo-titulo");
        lblNombre.setWrapText(true);
        lblNombre.setMaxWidth(140);

        // Determinar autor/anfitrión
        String textoAutor = "Desconocido";
        if (a instanceof Cancion) {
            textoAutor = ((Cancion) a).getArtista();
        } else if (a instanceof Podcast) {
            textoAutor = ((Podcast) a).getAnfitrion();
        }
        Label lblAutor = new Label(textoAutor);
        lblAutor.getStyleClass().add("catalogo-autor");

        Label lblDuracion = new Label("Duración: " + a.getDuracion() + " s");
        lblDuracion.getStyleClass().add("catalogo-duracion");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Botón Play
        Button btnPlay = new Button("Play");
        btnPlay.getStyleClass().add("btn-play");
        btnPlay.setOnAction(e -> {
            usuarioActual.getEstadisticas().incrementarTiempoEscucha(a.getDuracion());
            System.out.println("Reproduciendo (Catálogo): " + a.getTitulo());
            e.consume(); // Evita que al darle play se seleccione la tarjeta
        });

        tarjeta.getChildren().addAll(lblNombre, lblAutor, lblDuracion, spacer, btnPlay);

        // Mantener visualmente el estado si el usuario busca y vuelve a borrar
        if (audiosAAgregar.contains(a)) {
            tarjeta.getStyleClass().add("tarjeta-seleccionada");
        }

        // LÓGICA DE SELECCIÓN AL HACER CLIC EN LA TARJETA
        tarjeta.setOnMouseClicked(e -> {
            manejarSeleccion(a, tarjeta);
        });

        contenedorAudios.getChildren().add(tarjeta);
    }

    private void manejarSeleccion(Audio a, VBox tarjeta) {
        // ¿El audio YA ESTÁ en la playlist temporal?
        if (playlistTemporal.audioExiste(a.getId())) {
            if (tarjeta.getStyleClass().contains("tarjeta-error")) {
                // Deseleccionamos el error
                tarjeta.getStyleClass().remove("tarjeta-error");
                erroresSeleccionados--;
            } else {
                // Seleccionamos como error
                tarjeta.getStyleClass().add("tarjeta-error");
                erroresSeleccionados++;
            }
        }
        // Si no está, es un audio válido para agregar
        else {
            if (tarjeta.getStyleClass().contains("tarjeta-seleccionada")) {
                tarjeta.getStyleClass().remove("tarjeta-seleccionada");
                audiosAAgregar.remove(a);
            } else {
                tarjeta.getStyleClass().add("tarjeta-seleccionada");
                audiosAAgregar.add(a);
            }
        }

        actualizarEstadoBotonGuardar();
    }

    private void actualizarEstadoBotonGuardar() {
        if (erroresSeleccionados > 0) {
            lblError.setVisible(true);
            lblError.setManaged(true);
            btnGuardar.setDisable(true); // Bloquea el botón
        } else {
            lblError.setVisible(false);
            lblError.setManaged(false);
            btnGuardar.setDisable(false); // Desbloquea el botón
        }
    }

    @FXML
    private void guardarYVolver() {
        // Agregamos los audios seleccionados a la playlist temporal
        for (Audio a : audiosAAgregar) {
            playlistTemporal.agregarAudio(a);
        }

        // Volvemos a la ventana anterior
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/musicgo/view/datos-playlist-view.fxml"));
            Parent root = loader.load();

            // Le devolvemos el usuario y la playlist ACTUALIZADA al controlador
            DatosPlaylistController controller = loader.getController();
            controller.initData(usuarioActual, playlistTemporal);

            Stage stage = (Stage) btnGuardar.getScene().getWindow();
            Scene scene = new Scene(root, stage.getScene().getWidth(), stage.getScene().getHeight());
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}