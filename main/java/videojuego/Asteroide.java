package videojuego;

public class Asteroide extends Obstaculo {

    public Asteroide(String nombre, int daño, int posicionX, int posicionY, int filas, String direccionInicial) {
        super(nombre, daño, posicionX, posicionY);
        setFilas(filas);
        if (direccionInicial != null && !direccionInicial.isEmpty()) {
            setDireccionActual(direccionInicial);
        }
    }

    public void impactar(Nave nave) {
        if (!isDestruido()) {
            nave.recibirDaño(getDaño());
            destruye();
        }
    }
}