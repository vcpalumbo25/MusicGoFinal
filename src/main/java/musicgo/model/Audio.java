package musicgo.model;

public abstract class Audio {
    protected String id;
    protected String titulo;
    protected int duracion; // en segundos

    // CONSTRUCTORES
    public Audio() {
    }

    public Audio(String id, String titulo, int duracion) {
        this.id = id;
        this.titulo = titulo;
        this.duracion = duracion;
    }


    //GETTERS Y SETTERS
    public String getId() {
        return id;
    }


    public void setId(String id) {
        this.id = id;
    }


    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }


    public int getDuracion() {
        return duracion;
    }

    public void setDuracion(int duracion) {
        this.duracion = duracion;
    }


    //METODOS
    public abstract void reproducir();

}

