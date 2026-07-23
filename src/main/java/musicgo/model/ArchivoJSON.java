package musicgo.model;

import musicgo.control.gestion.GestorCatalogo;
import musicgo.model.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;
import java.io.*;
import java.util.List;

public class ArchivoJSON {
    private String ruta;

    // CONSTRUCTORES
    public ArchivoJSON(String ruta) {
        this.ruta = ruta;
    }

    // MÉTODOS
    public void guardarDatos(List<Usuario> usuarios, List<Audio> catalogoAudios, List<Producto> catalogoProductos) {
        JSONObject root = new JSONObject();

        // Agrupamos todas las canciones y podcasts en un solo JSONArray unificado
        JSONArray jsonCatalogoAudios = new JSONArray();
        for (Audio a : catalogoAudios) {
            JSONObject jsonAudio = new JSONObject();
            jsonAudio.put("id", a.getId());
            jsonAudio.put("titulo", a.getTitulo());
            jsonAudio.put("duracion", a.getDuracion());

            if (a instanceof Cancion) {
                Cancion c = (Cancion) a;
                jsonAudio.put("tipo", "Cancion"); // Agregamos explícitamente el tipo para la lectura
                jsonAudio.put("artista", c.getArtista());
                jsonAudio.put("album", c.getAlbum());
                jsonAudio.put("genero", c.getGenero());
            } else if (a instanceof Podcast) {
                Podcast p = (Podcast) a;
                jsonAudio.put("tipo", "Podcast"); // Agregamos el tipo exacto
                jsonAudio.put("anfitrion", p.getAnfitrion());
                jsonAudio.put("episodio", p.getEpisodio());
                jsonAudio.put("descripcion", p.getDescripcion());
                jsonAudio.put("tematica", p.getTematica());
            }
            jsonCatalogoAudios.put(jsonAudio);
        }

        JSONArray jsonProductos = new JSONArray();
        for (Producto p : catalogoProductos) {
            JSONObject jsonProd = new JSONObject();
            jsonProd.put("id", p.getId());
            jsonProd.put("nombre", p.getNombre());
            jsonProd.put("precio", p.getPrecio());
            jsonProd.put("descripcion", p.getDescripcion());
            jsonProductos.put(jsonProd);
        }

        JSONArray jsonUsuarios = new JSONArray();
        for (Usuario u : usuarios) {
            JSONObject jsonUser = new JSONObject();
            jsonUser.put("user", u.getUser());
            jsonUser.put("alias", u.getAlias());
            jsonUser.put("correo", u.getCorreo());
            jsonUser.put("contrasena", u.getContrasena());

            // 1. Guardar Estadísticas del usuario
            JSONObject jsonEst = new JSONObject();
            jsonEst.put("reproducciones", u.getEstadisticas().getTiempoEscucha());
            jsonEst.put("comprasRealizadas", u.getEstadisticas().getComprasRealizadas());
            jsonUser.put("estadisticas", jsonEst);

            // 2. Guardar Historial de Compras
            JSONArray jsonCompras = new JSONArray();
            for (Producto prod : u.getMisCompras()) {
                jsonCompras.put(prod.getId());
            }
            jsonUser.put("misCompras", jsonCompras);

            // 3. Guardar las Playlists del Usuario
            JSONArray jsonPlaylists = new JSONArray();
            for (Playlist playlist : u.getMisPlaylists()) {
                JSONObject jsonPL = new JSONObject();
                jsonPL.put("nombre", playlist.getNombre());

                JSONArray jsonAudiosPL = new JSONArray();
                for (Audio audio : playlist.getAudios()) {
                    jsonAudiosPL.put(audio.getId());
                }
                jsonPL.put("audios", jsonAudiosPL);
                jsonPlaylists.put(jsonPL);
            }
            jsonUser.put("misPlaylists", jsonPlaylists);

            jsonUsuarios.put(jsonUser);
        }

        // Asignamos las nuevas claves raíz idénticas a las del archivo JSON
        root.put("catalogoAudios", jsonCatalogoAudios);
        root.put("catalogoProductos", jsonProductos);
        root.put("usuarios", jsonUsuarios);

        try (FileWriter file = new FileWriter(ruta)) {
            file.write(root.toString(4));
            System.out.println();
            System.out.println("-> Datos guardados exitosamente.");
            System.out.println();
        } catch (IOException e) {
            System.out.println("! ERROR al guardar archivo JSON: " + e.getMessage());
        }
    }


    public void cargarDatos(List<Usuario> usuariosDestino, GestorCatalogo gestorCatalogo) {
        File archivo = new File(ruta);
        if (!archivo.exists()) return;

        try (FileReader reader = new FileReader(ruta)) {
            JSONTokener tokener = new JSONTokener(reader);
            JSONObject root = new JSONObject(tokener);

            usuariosDestino.clear();
            gestorCatalogo.getListaAudios().clear();
            gestorCatalogo.getListaProductos().clear();

            // 1. Reconstruir el catálogo unificado (Canciones y Podcasts juntos)
            JSONArray jsonAudios = root.getJSONArray("catalogoAudios");
            for (int i = 0; i < jsonAudios.length(); i++) {
                JSONObject obj = jsonAudios.getJSONObject(i);
                String tipo = obj.getString("tipo");

                // Evaluamos el tipo para saber qué instancia derivar
                if (tipo.equalsIgnoreCase("Cancion")) {
                    gestorCatalogo.getListaAudios().add(new Cancion(
                            obj.getString("id"), obj.getString("titulo"), obj.getInt("duracion"),
                            obj.getString("artista"), obj.getString("album"), obj.getString("genero")
                    ));
                } else if (tipo.equalsIgnoreCase("Podcast")) {
                    gestorCatalogo.getListaAudios().add(new Podcast(
                            obj.getString("id"), obj.getString("titulo"), obj.getInt("duracion"),
                            obj.getInt("episodio"), obj.getString("anfitrion"), obj.getString("descripcion"), obj.getString("tematica")
                    ));
                }
            }

            // 2. Reconstruir Catálogo de Productos Especiales
            JSONArray jsonProductos = root.getJSONArray("catalogoProductos");
            for (int i = 0; i < jsonProductos.length(); i++) {
                JSONObject obj = jsonProductos.getJSONObject(i);
                gestorCatalogo.getListaProductos().add(new Producto(
                        obj.getString("id"), obj.getString("nombre"), obj.getDouble("precio"), obj.getString("descripcion")
                ));
            }

            // 3. Reconstruir Usuarios con Vinculación Relacional
            // Evaluamos de forma segura si la clave existe por si subes un JSON inicial sin usuarios
            if (root.has("usuarios")) {
                JSONArray jsonUsuarios = root.getJSONArray("usuarios");
                for (int i = 0; i < jsonUsuarios.length(); i++) {
                    JSONObject objUser = jsonUsuarios.getJSONObject(i);

                    Usuario u = new Usuario(
                            objUser.getString("user"), objUser.getString("alias"),
                            objUser.getString("correo"), objUser.getString("contrasena")
                    );

                    // Cargar Estadísticas
                    JSONObject objEst = objUser.getJSONObject("estadisticas");
                    u.getEstadisticas().setTiempoEscucha(objEst.getInt("reproducciones"));
                    u.getEstadisticas().setComprasRealizadas(objEst.getInt("comprasRealizadas"));

                    // Reconstruir Historial de Compras
                    JSONArray jsonCompras = objUser.getJSONArray("misCompras");
                    for (int j = 0; j < jsonCompras.length(); j++) {
                        String idProd = jsonCompras.getString(j);
                        Producto prodReal = gestorCatalogo.buscarProductoPorId(idProd);
                        if (prodReal != null) {
                            u.getMisCompras().add(prodReal);
                        }
                    }

                    // Reconstruir Playlists
                    JSONArray jsonPlaylists = objUser.getJSONArray("misPlaylists");
                    for (int j = 0; j < jsonPlaylists.length(); j++) {
                        JSONObject objPL = jsonPlaylists.getJSONObject(j);
                        Playlist playlist = new Playlist(objPL.getString("nombre"));

                        JSONArray jsonAudiosPL = objPL.getJSONArray("audios");
                        for (int k = 0; k < jsonAudiosPL.length(); k++) {
                            String idAudio = jsonAudiosPL.getString(k);
                            Audio audioReal = gestorCatalogo.buscarAudioPorId(idAudio);
                            if (audioReal != null) {
                                playlist.getAudios().add(audioReal);
                            }
                        }
                        u.getMisPlaylists().add(playlist);
                    }

                    usuariosDestino.add(u);
                }
            }

            System.out.println();
            System.out.println("-> Datos cargados exitosamente.");
            System.out.println();

        } catch (Exception e) {
            System.out.println("! ERROR al cargar el archivo JSON: " + e.getMessage());
        }
    }
}