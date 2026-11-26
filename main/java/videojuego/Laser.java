package videojuego;

public class Laser extends Arma {

    public Laser(String nombre, int daño, double alcance) {
        super(nombre, daño, alcance);
    }

    public Laser() {
        super("Laser", 50, 5.0);
    }
}
