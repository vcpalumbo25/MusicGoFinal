package musicgo.model;

public class Podcast extends Audio {
    private String anfitrion;
    private int episodio;
    private String descripcion;
    private String tematica;


    // CONSTRUCTORES
    public Podcast() {
        super(); // Llama al constructor vacío de Audio
    }

    public Podcast(String id, String titulo, int duracion, int episodio, String anfitrion, String descripcion, String tematica) {
        super(id, titulo, duracion);
        this.episodio = episodio;
        this.anfitrion = anfitrion;
        this.descripcion = descripcion;
        this.tematica = tematica;
    }


    // GETTERS Y SETTERS
    public String getAnfitrion() {
        return anfitrion;
    }

    public void setAnfitrion(String anfitrion) {
        this.anfitrion = anfitrion;
    }

    public int getEpisodio() {
        return episodio;
    }

    public void setEpisodio(int episodio) {
        this.episodio = episodio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTematica() {
        return tematica;
    }

    public void setTematica(String tematica) {
        this.tematica = tematica;
    }

    // METODOS
    @Override
    public void reproducir() {
        //reproducir puntos suspensivos
        System.out.println("▲============================================▲");
        System.out.println("            "+ getTitulo().toUpperCase());
        System.out.println("▼============================================▼");
        System.out.println("  (*) Anfitrión: " + anfitrion);
        System.out.println("  [~] Duración:  " + getDuracion() + " s");
        System.out.println("  [#] Episodio:  #" + episodio + " | Temática: " + tematica);
        System.out.println("----------------------------------------------");
        System.out.println("      ⏮ Atrás   |   ▶ Play   |   ⏭ Siguiente  ");
        System.out.println("▲============================================▲");
        System.out.println();
    }
}
