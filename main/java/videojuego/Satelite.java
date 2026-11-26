package videojuego;

public class Satelite extends Utileria {

    private int puntosCuracion;

    public Satelite(String nombre, String descripcion, int posicionX, int posicionY, int columnas, int filas) {
        this(nombre, descripcion, posicionX, posicionY, columnas, filas, 25);
    }

    public Satelite(String nombre, String descripcion, int posicionX, int posicionY, int columnas, int filas, int puntosCuracion) {
        super(nombre, descripcion, posicionX, posicionY);
        setTablero(columnas, filas);
        this.puntosCuracion = puntosCuracion;
    }

    public int getPuntosCuracion() {
        return puntosCuracion;
    }

    public void reparar(Nave nave) {
        if (!isUsada()) {
            usar();
            nave.curar(puntosCuracion);
        }
    }
}