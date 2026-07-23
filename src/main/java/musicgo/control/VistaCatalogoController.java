package musicgo.control;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import musicgo.control.gestion.GestorCatalogo;
import musicgo.control.gestion.GestorUsuarios;
import musicgo.model.ArchivoJSON;
import musicgo.model.Audio;
import musicgo.model.Cancion;
import musicgo.model.Podcast;

import java.io.IOException;
import java.util.List;

public class VistaCatalogoController {

    @FXML private TextField txtBuscador;
    @FXML private FlowPane contenedorAudios;

    //variable que verifica si es la primera vez que se carga el json
    private static boolean primeraLectura = true;

    ArchivoJSON archivo = new ArchivoJSON("src/main/resources/datos.json");
    GestorCatalogo catalogo = GestorCatalogo.getInstance();
    GestorUsuarios usuarios = GestorUsuarios.getInstance();

    @FXML
    public void initialize() {
        // Solo cargamos el JSON si es la primera vez que entramos
        if (primeraLectura) {
            archivo.cargarDatos(usuarios.getListaUsuarios(), catalogo);
            primeraLectura = false; // Lo apagamos para las próximas visitas
        }

        // Cargamos las tarjetas visuales con lo que haya en el gestor (JSON + nuevos)
        cargarCatalogo("");

        // Configuramos el buscador
        txtBuscador.textProperty().addListener((observable, oldValue, newValue) -> {
            cargarCatalogo(newValue.toLowerCase());
        });
    }

    private void cargarCatalogo(String filtro) {
        contenedorAudios.getChildren().clear();
        List<Audio> lista = catalogo.getListaAudios();

        for (Audio a : lista) {
            if (filtro.isEmpty() || a.getTitulo().toLowerCase().contains(filtro)) {
                crearTarjeta(a);
            }
        }
    }

    private void crearTarjeta(Audio a) {
        VBox tarjeta = new VBox(2);
        tarjeta.getStyleClass().add("tarjeta-catalogo");

        Label lblNombre = new Label(a.getTitulo());
        lblNombre.getStyleClass().add("catalogo-titulo");
        lblNombre.setWrapText(true);
        lblNombre.setMaxWidth(140);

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

        Button btnPlay = new Button("Play");
        btnPlay.getStyleClass().add("btn-play");
        btnPlay.setOnAction(e -> {
            a.reproducir();
        });

        tarjeta.getChildren().addAll(lblNombre, lblAutor, lblDuracion, spacer, btnPlay);
        contenedorAudios.getChildren().add(tarjeta);
    }

    @FXML
    private void irARegistroCatalogo() {
        cambiarVentana("/musicgo/view/registro-cat-view.fxml");
    }

    @FXML
    private void volverAlRegistroGeneral() {
        cambiarVentana("/musicgo/view/registro-view.fxml");
    }

    private void cambiarVentana(String ruta) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(ruta));
            Stage stage = (Stage) txtBuscador.getScene().getWindow();
            stage.setScene(new Scene(root, stage.getScene().getWidth(), stage.getScene().getHeight()));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}