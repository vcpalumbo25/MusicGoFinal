package musicgo.model;

import java.util.ArrayList;
import java.util.List;

public class Playlist {
    private String nombre;
    private List<Audio> audios;

    // CONSTRUCTORES
    public Playlist() {
        this.audios = new ArrayList<>();
    }

    public Playlist(String nombre) {
        this.nombre = nombre;
        this.audios = new ArrayList<>();
    }



    // GETTERS Y SETTERS
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {

        this.nombre = nombre;
    }

    public List<Audio> getAudios() {

        return audios;
    }

    public void setAudios(List<Audio> audios) {

        this.audios = audios;
    }



    // METODOS
    public boolean audioExiste(String idAudio) {
        for (Audio a : this.audios) {
            if (a.getId().equals(idAudio)) {
                return true;
            }
        }
        return false;
    }


    public void agregarAudio(Audio audio) {
        if (audio == null) {
            return;
        }

        if (audioExiste(audio.getId())) {
            System.out.println("! ERROR: El audio ya está en esta playlist.");
            System.out.println();
            return;
        }

        this.audios.add(audio);
        System.out.println("-> '" + audio.getTitulo() + "' agregado con éxito a la playlist.");
        System.out.println();
    }


    public void eliminarAudio(String idAudio) {
        // Validación de existencia antes de remover
        if (!audioExiste(idAudio)) {
            System.out.println("! ERROR: El ID de audio no se encuentra en esta playlist.");
            System.out.println();
            return;
        }

        this.audios.removeIf(a -> a.getId().equals(idAudio));
        System.out.println("-> El audio fue removido de la playlist con éxito.");
        System.out.println();
    }


    public int calcularDuracion() {
        int total = 0;
        for (Audio a : audios) {
            total += a.getDuracion();
        }
        return total;
    }

    public void mostrarContenidoPlaylist() {
        System.out.println("\n=== CONTENIDO DE LA PLAYLIST: " + this.nombre.toUpperCase() + " ===");

        if (this.audios.isEmpty()) {
            System.out.println("[Esta playlist no tiene audios agregados aún]");
            System.out.println();
            return;
        }

        for (Audio audio : this.audios) {
            System.out.println("- [" + audio.getId() + "] " + audio.getTitulo() + " | Duración: " + audio.getDuracion() + " min");
        }
        System.out.println();
    }
}