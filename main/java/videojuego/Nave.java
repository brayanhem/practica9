package videojuego;

public class Nave extends Personaje {

    private Inventario inventario;

    public Nave(String nombre, int vida, int posicionX, int posicionY, int capacidadInventario) {
        super(nombre, vida, posicionX, posicionY);
        this.inventario = new Inventario(capacidadInventario);
    }

    public Inventario getInventario() {
        return inventario;
    }

    // Movimientos propios de la nave (delegan a mover() de Personaje)
    public void moverArriba() {
        mover("ARRIBA", 1);
    }

    public void moverAbajo() {
        mover("ABAJO", 1);
    }

    public void moverIzquierda() {
        mover("IZQUIERDA", 1);
    }

    public void moverDerecha() {
        mover("DERECHA", 1);
    }

    // Gestión de ítems propios de la nave
    public boolean recogerItem(Inventariable item) {
        return inventario.agregarItem(item);
    }

    public Arma buscarArma() {
        for (Inventariable item : inventario.getItems()) {
            if (item instanceof Arma) {
                return (Arma) item;
            }
        }
        return null;
    }

    public int calcularPuntos() {
        int puntos = 0;
        for (Inventariable item : inventario.getItems()) {
            if (item instanceof Recompensa) {
                puntos += ((Recompensa) item).getValor();
            }
        }
        return puntos;
    }

    public void reaparecer(CheckPoint checkPoint) {
        setPosicion(checkPoint.getPosicionX(), checkPoint.getPosicionY());
        curar(20);
    }

    @Override
    public void recibirDaño(int daño) {
        super.recibirDaño(daño);
    }
}
