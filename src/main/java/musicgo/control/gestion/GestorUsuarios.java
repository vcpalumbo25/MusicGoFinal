package musicgo.control.gestion;

import musicgo.model.Usuario;

import java.util.ArrayList;
import java.util.List;

public class GestorUsuarios {
    private List<Usuario> listaUsuarios;
    private static GestorUsuarios instance;

    // CONSTRUCTORES
    private GestorUsuarios() {
        this.listaUsuarios = new ArrayList<>();
    }

    public static GestorUsuarios getInstance() {
        if (instance == null) {
            instance = new GestorUsuarios();
        }
        return instance;
    }

    // GETTERS Y SETTERS
    public List<Usuario> getListaUsuarios() {
        return listaUsuarios;
    }


    public void setListaUsuarios(List<Usuario> listaUsuarios) {
        this.listaUsuarios = listaUsuarios;
    }


    // METODOS
    public void crearUsuario(String user, String alias, String correo, String contrasena) {
        if (existeUsuario(user)) {
            System.out.println("! ERROR: El nombre de usuario ya se encuentra registrado.");
            System.out.println();
            return;
        }
        Usuario nuevoUsuario = new Usuario(user, alias, correo, contrasena);
        this.listaUsuarios.add(nuevoUsuario);
        System.out.println("-> Usuario @" + user + " creado exitosamente!");
        System.out.println();
    }


    public void eliminarUsuario(String user) {
        if (!existeUsuario(user)) {
            System.out.println("! ERROR: No se encontró ningún usuario con ese user.");
            System.out.println();
            return;
        }
        Usuario usuarioEncontrado = buscarUsuarioPorUser(user);
        this.listaUsuarios.remove(usuarioEncontrado);
        System.out.println("-> Usuario @" + user + " eliminado");
        System.out.println();
    }

    public void actualizarUsuario(String user, String nuevoAlias, String nuevoCorreo, String nuevaContrasena) {
        if (!existeUsuario(user)) {
            System.out.println("! ERROR: No se encontró ningún usuario con ese username.");
            System.out.println();
            return;
        }
        Usuario usuarioAEditar = buscarUsuarioPorUser(user);
        usuarioAEditar.setAlias(nuevoAlias);
        usuarioAEditar.setCorreo(nuevoCorreo);
        usuarioAEditar.setContrasena(nuevaContrasena);
        System.out.println("-> Los datos del usuario @" + user + " fueron actualizados con éxito");
        System.out.println();
    }

    public boolean existeUsuario(String user) {
        for (Usuario u : this.listaUsuarios) {
            if (u.getUser().equals(user)) {
                return true;
            }
        }
        return false;
    }

    public void mostrarUsuarios() {
        System.out.println("\n=== LISTA DE USUARIOS REGISTRADOS ===");
        if (this.listaUsuarios.isEmpty()) {
            System.out.println("[No hay usuarios registrados en el sistema]");
            System.out.println();
            return;
        }
        for (Usuario u : this.listaUsuarios) {
            System.out.println("- @" + u.getUser() + " | Nombre: " + u.getAlias() + " | Correo: " + u.getCorreo());
        }
        System.out.println();
    }

    public Usuario buscarUsuarioPorUser(String user) {
        for (Usuario u : this.listaUsuarios) {
            if (u.getUser().equals(user)) {
                return u;
            }
        }
        return null;
    }

}
