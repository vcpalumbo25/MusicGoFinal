package musicgo.model;


public class Cancion extends Audio {
    private String artista;
    private String album;
    private String genero;


    // CONSTRUCTORES

    public Cancion() {
        super(); // Llama al constructor vacío de Audio
    }

    public Cancion(String id, String titulo, int duracion, String artista, String album, String genero) {
        super(id, titulo, duracion);
        this.artista = artista;
        this.album = album;
        this.genero = genero;
    }

    // GETTERS Y SETTERS


    public String getArtista() {
        return artista;
    }

    public void setArtista(String artista) {
        this.artista = artista;
    }

    public String getAlbum() {
        return album;
    }

    public void setAlbum(String album) {
        this.album = album;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }


    // METODOS
    @Override
    public void reproducir() {
        //reproduciendo puntos suspensivos
        System.out.println("\n▲============================================▲");
        System.out.println("            "+ getTitulo().toUpperCase());
        System.out.println("▼============================================▼");
        System.out.println("  (*) Artista:  " + artista);
        System.out.println("  [~] Duración: " + getDuracion() + " s");
        System.out.println("  [#] Álbum:    " + album + " | Género: " + genero);
        System.out.println("----------------------------------------------");
        System.out.println("      ⏮ Atrás   |   ▶ Play   |   ⏭ Siguiente  ");
        System.out.println("▲============================================▲");
        System.out.println();
    }
}
