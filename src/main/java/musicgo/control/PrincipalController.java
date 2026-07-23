package musicgo.control;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import musicgo.model.Usuario;
import musicgo.model.Playlist;
import musicgo.model.ArchivoJSON;
import musicgo.control.gestion.GestorCatalogo;
import musicgo.control.gestion.GestorUsuarios;

import java.io.IOException;
import java.util.Optional;

public class PrincipalController {

    @FXML private Label lblSaludo;
    @FXML private Label lblStats;
    @FXML private FlowPane contenedorPlaylists;

    private Usuario usuarioActual;

    public void initData(Usuario usuario) {
        this.usuarioActual = usuario;

        // Cargamos los datos reales del usuario
        lblSaludo.setText("Hola, " + usuarioActual.getAlias());
        lblStats.setText("Has escuchado " + usuarioActual.getEstadisticas().getTiempoEscucha() + " segundos de música!");

        // Renderizamos las playlists en la pantalla
        cargarPlaylists();
    }


    // Limpia el contenedor y vuelve a dibujar las playlists que existan.
    private void cargarPlaylists() {
        contenedorPlaylists.getChildren().clear();

        // Si el usuario tiene listas, creamos una tarjeta para cada una
        if (usuarioActual.getMisPlaylists() != null && !usuarioActual.getMisPlaylists().isEmpty()) {
            for (Playlist p : usuarioActual.getMisPlaylists()) {
                VBox tarjeta = crearTarjetaPlaylist(p);
                contenedorPlaylists.getChildren().add(tarjeta);
            }
        }

        // Independientemente de si hay playlists o no, el botón "+" siempre va de último
        Button btnMas = new Button("+");
        btnMas.getStyleClass().add("boton-mas");

        // Para centrar el "+" si está solo
        VBox contBtnMas = new VBox(btnMas);
        contBtnMas.setAlignment(Pos.CENTER);
        contBtnMas.setPrefHeight(160); // Misma altura que las tarjetas

        // Lógica para CREAR una nueva playlist (se envía una Playlist vacía)
        btnMas.setOnAction(e -> {
            Playlist nuevaPlaylist = new Playlist("");
            irADatosPlaylist(nuevaPlaylist);
        });

        contenedorPlaylists.getChildren().add(contBtnMas);
    }

    // Diseño tarjetas
    private VBox crearTarjetaPlaylist(Playlist p) {
        VBox tarjeta = new VBox();
        tarjeta.getStyleClass().add("tarjeta-playlist");
        tarjeta.setSpacing(5);

        Label lblNombre = new Label(p.getNombre());
        lblNombre.getStyleClass().add("nombre-playlist");

        Label lblGenero = new Label(p.getAudios().size() + " audios");
        lblGenero.getStyleClass().add("genero-playlist");

        // Esta region invisible empuja los botones hacia el borde inferior de la tarjeta
        Region separador = new Region();
        VBox.setVgrow(separador, Priority.ALWAYS);

        // Fila inferior con los botones
        HBox botones = new HBox();
        botones.setSpacing(20);

        Button btnBorrar = new Button("Borrar");
        btnBorrar.getStyleClass().add("btn-accion-playlist");
        btnBorrar.setOnAction(e -> borrarPlaylist(p));

        // Lógica para EDITAR la playlist existente (se envía la Playlist original)
        Button btnEditar = new Button("Editar");
        btnEditar.getStyleClass().add("btn-accion-playlist");
        btnEditar.setOnAction(e -> irADatosPlaylist(p));

        botones.getChildren().addAll(btnBorrar, btnEditar);

        // Empaquetamos todo dentro de la tarjeta
        tarjeta.getChildren().addAll(lblNombre, lblGenero, separador, botones);
        return tarjeta;
    }

    // Navegación hacia la vista de Datos de Playlist
    private void irADatosPlaylist(Playlist playlist) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/musicgo/view/datos-playlist-view.fxml"));
            Parent root = loader.load();

            // Pasamos el usuario y la playlist correspondiente al controlador
            DatosPlaylistController controller = loader.getController();
            controller.initData(usuarioActual, playlist);

            // Cambiamos la escena
            Stage stage = (Stage) lblSaludo.getScene().getWindow();
            Scene scene = new Scene(root, stage.getScene().getWidth(), stage.getScene().getHeight());
            stage.setScene(scene);

        } catch (IOException ex) {
            System.out.println("Error al cargar la vista de datos de playlist.");
            ex.printStackTrace();
        }
    }

    private void borrarPlaylist(Playlist p) {
        usuarioActual.borrarPlaylist(p.getNombre());
        cargarPlaylists(); // Al borrar, redibujamos la pantalla
    }

    @FXML
    protected void onSalirClick() {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Cerrar Sesión");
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