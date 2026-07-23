package musicgo.model;

import java.util.ArrayList;
import java.util.List;

public class Usuario {

    private String user;
    private String alias;
    private String correo;
    private String contrasena;
    private Estadisticas estadisticas;
    private List<Playlist> misPlaylists;
    private List<Producto> misCompras;
    private double saldo;

    public Usuario(String user, String alias, String correo, String contrasena) {
        this.user = user;
        this.alias = alias;
        this.correo = correo;
        this.contrasena = contrasena;
        this.estadisticas = new Estadisticas(); // Nace con sus contadores en cero
        this.misPlaylists = new ArrayList<>();
        this.misCompras = new ArrayList<>();
        this.saldo=100.00; //prueba
    }

    //GETTERS Y SETTERS
    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public Estadisticas getEstadisticas() {
        return estadisticas;
    }

    public void setEstadisticas(Estadisticas estadisticas) {
        this.estadisticas = estadisticas;
    }

    public List<Playlist> getMisPlaylists() {
        return misPlaylists;
    }

    public void setMisPlaylists(List<Playlist> misPlaylists) {
        this.misPlaylists = misPlaylists;
    }

    public List<Producto> getMisCompras() {
        return misCompras;
    }

    public void setMisCompras(List<Producto> misCompras) {
        this.misCompras = misCompras;
    }


    //METODOS
    public boolean existePlaylist(String nombrePlaylist) {
        for (Playlist p : this.misPlaylists) {
            if (p.getNombre().equals(nombrePlaylist)) {
                return true;
            }
        }
        return false;
    }

    public void crearPlaylist(String nombrePlaylist) {
        if (existePlaylist(nombrePlaylist)) {
            System.out.println("! ERROR: Ya tienes una playlist llamada '" + nombrePlaylist + "'.");
            System.out.println();
            return;
        }
        Playlist nueva = new Playlist(nombrePlaylist);
        this.misPlaylists.add(nueva);
        System.out.println("-> Tu playlist '" + nombrePlaylist + "' fue creada con exito");
        System.out.println();
    }


    public void borrarPlaylist(String nombrePlaylist) {
        if (!existePlaylist(nombrePlaylist)) {
            System.out.println("! ERROR: No tienes ninguna playlist llamada '" + nombrePlaylist + "'.");
            System.out.println();
            return;
        }
        Playlist encontrada = buscarPlaylistPorNombre(nombrePlaylist);
        this.misPlaylists.remove(encontrada);
        System.out.println("-> Tu playlist '" + nombrePlaylist + "' fue eliminada con exito");
        System.out.println();
    }


    public void mostrarPlaylist(String nombrePlaylist) {
        if (!existePlaylist(nombrePlaylist)) {
            System.out.println("! ERROR: No tienes ninguna playlist llamada '" + nombrePlaylist + "'.");
            System.out.println();
            return;
        }
        Playlist encontrada = buscarPlaylistPorNombre(nombrePlaylist);

        System.out.println("\n==============================================");
        System.out.println(">> " + encontrada.getNombre().toUpperCase());
        System.out.println(" Duración total: " + encontrada.calcularDuracion() + " s");
        System.out.println("==============================================");
        System.out.println();
        encontrada.mostrarContenidoPlaylist();
    }

    public void mostrarMisPlaylists() {
        System.out.println("\n=== MIS PLAYLISTS ===");
        if (this.misPlaylists.isEmpty()) {
            System.out.println("[ No tienes playlists creadas ]");
            System.out.println();
            return;
        }


        for (Playlist p : this.misPlaylists) {
            System.out.print("[" + p.getNombre() + "] ");
        }

        System.out.println();
        System.out.println();
    }


    public Playlist buscarPlaylistPorNombre(String nombrePlaylist) {
        for (Playlist p : this.misPlaylists) {
            if (p.getNombre().equals(nombrePlaylist)) {
                return p;
            }
        }
        return null;
    }

}