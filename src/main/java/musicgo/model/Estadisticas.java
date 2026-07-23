package musicgo.model;


public class Estadisticas {
    private double tiempoEscucha;
    private int cancionesGuardadas;
    private int comprasRealizadas;

    //CONSTRUCTORES
    public Estadisticas() {
        this.tiempoEscucha = 0.0;
        this.cancionesGuardadas = 0;
        this.comprasRealizadas = 0;
    }

    //GETTERS Y SETTERS
    public double getTiempoEscucha() {
        return tiempoEscucha;
    }

    public void setTiempoEscucha(double tiempoEscucha) {
        this.tiempoEscucha = tiempoEscucha;
    }

    public int getCancionesGuardadas() {
        return cancionesGuardadas;
    }

    public void setCancionesGuardadas(int cancionesGuardadas) {
        this.cancionesGuardadas = cancionesGuardadas;
    }

    public int getComprasRealizadas() {
        return comprasRealizadas;
    }

    public void setComprasRealizadas(int comprasRealizadas) {
        this.comprasRealizadas = comprasRealizadas;
    }


    // METODOS
    public void incrementarTiempoEscucha(double tiempo) {
        this.tiempoEscucha += tiempo;
    }

    public void incrementarCancionesGuardadas() {
        this.cancionesGuardadas++;
    }

    public void incrementarComprasRealizadas() {
        this.comprasRealizadas++;
    }
}
