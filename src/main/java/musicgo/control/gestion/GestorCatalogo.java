package musicgo.control.gestion;

import java.util.ArrayList;
import java.util.List;
import musicgo.model.Audio;
import musicgo.model.Producto;
import musicgo.model.Podcast;
import musicgo.model.Cancion;

public class GestorCatalogo {

    private List<Audio> listaAudios;
    private List<Producto> listaProductos;
    private static GestorCatalogo instance;

    // CONSTRUCTORES
    private GestorCatalogo() {
        this.listaAudios = new ArrayList<>();
        this.listaProductos = new ArrayList<>();
    }

    public static GestorCatalogo getInstance() {
        if (instance == null) {
            instance = new GestorCatalogo();
        }
        return instance;
    }


    // GETTERS Y SETTERS
    public List<Audio> getListaAudios() {
        return listaAudios;
    }

    public void setListaAudios(List<Audio> listaAudios) {
        this.listaAudios = listaAudios;
    }

    public List<Producto> getListaProductos() {
        return listaProductos;
    }

    public void setListaProductos(List<Producto> listaProductos) {
        this.listaProductos = listaProductos;
    }


    // METODOS
    //GESTION AUDIO
    public void agregarAudio(Audio nuevoAudio) {
        if (existeAudio(nuevoAudio.getId())) {
            System.out.println("! ERROR: Ya existe un audio registrado con el ID '" + nuevoAudio.getId() + "'.");
            System.out.println();
            return;
        }
        this.listaAudios.add(nuevoAudio);
        System.out.println("-> El audio '" + nuevoAudio.getTitulo() + "' agregado al catálogo con éxito!");
        System.out.println();
    }


    public void actualizarAudio(String id, String nuevoTitulo, int nuevaDuracion) {
        if (!existeAudio(id)) {
            System.out.println("! ERROR: No se encontró ningún audio con el ID '" + id + "'.");
            System.out.println();
            return;
        }
        Audio audio = buscarAudioPorId(id);
        audio.setTitulo(nuevoTitulo);
        audio.setDuracion(nuevaDuracion);
        System.out.println("-> El audio con ID '" + id + "' fue actualizado con éxito");
        System.out.println();
    }

    public void eliminarAudio(String id) {
        if (!existeAudio(id)) {
            System.out.println("! ERROR: No se encontró ningún audio con el ID '" + id + "'.");
            System.out.println();
            return;
        }
        Audio audio = buscarAudioPorId(id);
        this.listaAudios.remove(audio);
        System.out.println("-> El audio '" + audio.getTitulo() + "' fue eliminado del catálogo");
        System.out.println();
    }

    public boolean existeAudio(String id) {
        for (Audio a : this.listaAudios) {
            if (a.getId().equals(id)) {
                return true;
            }
        }
        return false;
    }


    public Audio buscarAudioPorId(String id) {
        for (Audio a : this.listaAudios) {
            if (a.getId().equals(id)) {
                return a;
            }
        }
        return null;
    }


    // GESTIÓN DE PRODUCTOS
    public void agregarProducto(Producto nuevoProducto) {
        if (existeProducto(nuevoProducto.getId())) {
            System.out.println("! ERROR: Ya existe un producto registrado con el ID '" + nuevoProducto.getId() + "'.");
            System.out.println();
            return;
        }
        this.listaProductos.add(nuevoProducto);
        System.out.println("-> El producto " + nuevoProducto.getNombre() + "' fue agregado al catálogo con éxito!");
        System.out.println();
    }

    public void actualizarProducto(String id, String nuevoNombre, double nuevoPrecio) {
        if (!existeProducto(id)) {
            System.out.println("! ERROR: No se encontró ningún producto con el ID '" + id + "'.");
            System.out.println();
            return;
        }
        Producto producto = buscarProductoPorId(id);
        producto.setNombre(nuevoNombre);
        producto.setPrecio(nuevoPrecio);
        System.out.println("-> El producto con ID '" + id + "' fue actualizado con éxito");
        System.out.println();
    }

    public void eliminarProducto(String id) {
        if (!existeProducto(id)) {
            System.out.println("! ERROR: No se encontró ningún producto con el ID '" + id + "'.");
            System.out.println();
            return;
        }
        Producto producto = buscarProductoPorId(id);
        this.listaProductos.remove(producto);
        System.out.println("-> El producto '" + producto.getNombre() + "' fue eliminado del catálogo");
        System.out.println();
    }

    public boolean existeProducto(String id) {
        for (Producto p : this.listaProductos) {
            if (p.getId().equals(id)) {
                return true;
            }
        }
        return false;
    }

    public Producto buscarProductoPorId(String id) {
        for (Producto p : this.listaProductos) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }


    //VISUALIZACION
    public void mostrarCatalogoAudios() {
        System.out.println("\n=== CANCIONES ===");
        boolean hayCanciones = false;
        for (Audio a : this.listaAudios) {
            if (a instanceof Cancion) {
                System.out.println("- [" + a.getId() + "] " + a.getTitulo() + " | Duración: " + a.getDuracion() + " min");
                hayCanciones = true;
            }
        }
        if (!hayCanciones) {
            System.out.println("[ No hay canciones disponibles en el catálogo ]");
        }
        System.out.println();
        System.out.println("\n=== PODCASTS ===");
        boolean hayPodcasts = false;
        for (Audio a : this.listaAudios) {
            if (a instanceof Podcast) {
                System.out.println("- [" + a.getId() + "] " + a.getTitulo() + " | Duración: " + a.getDuracion() + " min");
                hayPodcasts = true;
            }
        }
        if (!hayPodcasts) {
            System.out.println("[ No hay podcasts disponibles en el catálogo ]");
        }
    }

    public void mostrarCatalogoProductos() {
        System.out.println("\n=== PRODUCTOS ESPECIALES ===");
        if (this.listaProductos.isEmpty()) {
            System.out.println("[ No hay productos disponibles en la tienda ]");
        } else {
            for (Producto p : this.listaProductos) {
                System.out.println("- [" + p.getId() + "] " + p.getNombre() + " | Precio: $" + p.getPrecio());
            }
        }
        System.out.println();
    }

}
