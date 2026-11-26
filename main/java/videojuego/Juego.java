package videojuego;

import java.util.ArrayList;
import java.util.List;

public class Juego {
    private int columnas = 15;
    private int filas = 10;
    private int capacidadInventario = 7;

    private Nave nave;
    private Nivel nivel;
    private ArrayList<ItemEnMapa> itemsEnMapa;
    private CheckPoint ultimoCheckPoint;
    private String mensaje;
    private boolean juegoTerminado;
    private boolean victoria;

    private boolean hayRayo;
    private int rayoX;
    private int rayoY;

    private GestorPartida gestorPartida = new GestorPartida();

    public Juego() {
        cargarConfiguracion(gestorPartida.crearConfiguracionPorDefecto());
    }

    public Juego(String nombreArchivo) {
        if (gestorPartida.existePartida(nombreArchivo)) {
            cargarConfiguracion(gestorPartida.leerPartida(nombreArchivo));
            mensaje = "Partida cargada desde " + nombreArchivo;
        } else {
            gestorPartida.crearArchivoInicial(nombreArchivo);
            cargarConfiguracion(gestorPartida.crearConfiguracionPorDefecto());
            mensaje = "Se creó " + nombreArchivo + " con la configuración inicial.";
        }
    }

    private void cargarConfiguracion(List<String> lineas) {
        columnas = 15;
        filas = 10;
        capacidadInventario = 7;
        String nombreNivel = "Cinturon de Asteroides";
        int numeroNivel = 1;
        String dificultad = "Facil";

        for (String linea : lineas) {
            String[] d = gestorPartida.separarLinea(linea);
            if (d != null) {
                try {
                    if (d[0].equals("TABLERO")) {
                        columnas = Integer.parseInt(d[1]);
                        filas = Integer.parseInt(d[2]);
                    } else if (d[0].equals("INVENTARIO")) {
                        capacidadInventario = Integer.parseInt(d[1]);
                    } else if (d[0].equals("NIVEL")) {
                        nombreNivel = d[1];
                        numeroNivel = Integer.parseInt(d[2]);
                        dificultad = d[3];
                    }
                } catch (Exception e) {
                    System.out.println("Linea ignorada (formato incorrecto): " + linea);
                }
            }
        }

        nivel = new Nivel(nombreNivel, numeroNivel, dificultad);
        itemsEnMapa = new ArrayList<>();
        nave = null;
        ultimoCheckPoint = null;
        juegoTerminado = false;
        victoria = false;
        hayRayo = false;
        mensaje = "Usa las flechas para moverte. ¡Los asteroides se mueven solos!";

        for (String linea : lineas) {
            String[] d = gestorPartida.separarLinea(linea);
            if (d != null) {
                try {
                    agregarElemento(d);
                } catch (Exception e) {
                    System.out.println("Linea ignorada (formato incorrecto): " + linea);
                }
            }
        }

        if (nave == null) {
            cargarConfiguracion(gestorPartida.crearConfiguracionPorDefecto());
            return;
        }
        nivel.mostrarEstado();
    }

    private void agregarElemento(String[] d) {
        String tipo = d[0];

        if (tipo.equals("NAVE")) {
            nave = new Nave(d[1], Integer.parseInt(d[3]), Integer.parseInt(d[4]), Integer.parseInt(d[5]), capacidadInventario);
            nave.setTablero(columnas, filas);
            nave.setVida(Integer.parseInt(d[2]));

        } else if (tipo.equals("CHECKPOINT")) {
            CheckPoint checkPoint = new CheckPoint(d[1], Integer.parseInt(d[2]), Integer.parseInt(d[3]));
            if (d[4].equals("true")) {
                checkPoint.activar();
                ultimoCheckPoint = checkPoint;
            }
            nivel.agregarCheckPoint(checkPoint);

        } else if (tipo.equals("ASTEROIDE")) {
            Asteroide asteroide = new Asteroide(d[1], Integer.parseInt(d[2]), Integer.parseInt(d[3]), Integer.parseInt(d[4]), filas, d[5]);
            nivel.agregarObstaculo(asteroide);
            nivel.agregarElementoDinamico(asteroide);

        } else if (tipo.equals("SATELITE")) {
            Satelite satelite = new Satelite(d[1], d[2], Integer.parseInt(d[3]), Integer.parseInt(d[4]), columnas, filas);
            nivel.agregarElementoDinamico(satelite);

        } else if (tipo.equals("ARMA_MAPA")) {
            Laser laser = new Laser(d[1], Integer.parseInt(d[2]), Double.parseDouble(d[3]));
            itemsEnMapa.add(new ItemEnMapa(laser, Integer.parseInt(d[4]), Integer.parseInt(d[5])));

        } else if (tipo.equals("RECOMPENSA_MAPA")) {
            Cristal cristal = new Cristal(d[1], Integer.parseInt(d[2]));
            itemsEnMapa.add(new ItemEnMapa(cristal, Integer.parseInt(d[4]), Integer.parseInt(d[5])));

        } else if (tipo.equals("ARMA_INVENTARIO") && nave != null) {
            nave.recogerItem(new Laser(d[1], Integer.parseInt(d[2]), Double.parseDouble(d[3])));

        } else if (tipo.equals("RECOMPENSA_INVENTARIO") && nave != null) {
            nave.recogerItem(new Cristal(d[1], Integer.parseInt(d[2])));
        }
    }

    //guardado de la partida
    public void guardarPartida(String nombreArchivo) {
        if (juegoTerminado) {
            mensaje = "No se puede guardar: la partida ya terminó.";
            return;
        }
        boolean exito = gestorPartida.guardarPartida(nombreArchivo, columnas, filas, nave, nivel, itemsEnMapa);
        mensaje = exito ? "Partida guardada en " + nombreArchivo : "Error: no se pudo guardar la partida.";
    }
    //Recibe los movimientos de la nave para no modificarlos directamente en nuestra clase nave
    public void moverNave(String direccion) {
        if (juegoTerminado) return;
        mensaje = "";
        switch (direccion) {
            case "ARRIBA":    nave.moverArriba(); break;
            case "ABAJO":     nave.moverAbajo(); break;
            case "IZQUIERDA": nave.moverIzquierda(); break;
            case "DERECHA":   nave.moverDerecha(); break;
        }
        revisarObstaculos();
        if (nave.getVida() > 0) {
            revisarItems();
            revisarCheckPoints();
            revisarSatelites();
        }
        revisarEstadoNave();
    }

    //Disparo de la nave una verz que se tiene el laser
    public void disparar() {
        if (juegoTerminado) return;
        mensaje = "";
        hayRayo = false;
        Arma arma = nave.buscarArma();
        if (arma == null) {
            mensaje = "No tienes arma. Busca el Laser";
            return;
        }

        int alcance = (int) arma.getAlcance();
        boolean impacto = false;
        rayoX = nave.getPosicionX();
        rayoY = nave.getPosicionY();

        for (int distancia = 1; distancia <= alcance && !impacto; distancia++) {
            int x = nave.getPosicionX() + distancia;
            if (x >= columnas) break;
            rayoX = x;
            for (Obstaculo o : nivel.getObstaculos()) {
                if (!o.isDestruido() && o.getPosicionX() == x && o.getPosicionY() == nave.getPosicionY()) {
                    o.destruye();
                    impacto = true;
                    mensaje = "¡" + arma.getNombre() + " destruyo un " + o.getNombre() + "!";
                    break;
                }
            }
        }
        hayRayo = true;
        if (!impacto) {
            mensaje = "El disparo no golpeo nada.";
        }
    }

    //Avance del tiempo del juego el entorno avanzara solo cada ciertos milisegundos
    public void avanzarTiempo() {
        if (juegoTerminado) return;
        nivel.moverElementosDinamicos("ABAJO", 1);
        revisarSatelites();
        revisarObstaculos();
        revisarEstadoNave();
    }

    private void revisarObstaculos() {
        for (Obstaculo o : nivel.getObstaculos()) {
            if (!o.isDestruido() && o.getPosicionX() == nave.getPosicionX() && o.getPosicionY() == nave.getPosicionY()) {
                if (o instanceof Asteroide) {
                    ((Asteroide) o).impactar(nave);
                } else {
                    nave.recibirDaño(o.getDaño());
                    o.destruye();
                }
                mensaje = "¡Chocaste con un " + o.getNombre() + "! -" + o.getDaño() + " de vida.";
                break;
            }
        }
    }

    private void revisarItems() {
        for (ItemEnMapa e : itemsEnMapa) {
            if (e.getPosicionX() == nave.getPosicionX() && e.getPosicionY() == nave.getPosicionY()) {
                if (nave.recogerItem(e.getItem())) {
                    itemsEnMapa.remove(e);
                    mensaje = "Recogiste: " + e.getItem();
                } else {
                    mensaje = "Inventario lleno, no puedes recoger: " + e.getItem();
                }
                break;
            }
        }
    }

    private void revisarCheckPoints() {
        for (CheckPoint c : nivel.getCheckPoints()) {
            if (!c.isActivado() && c.getPosicionX() == nave.getPosicionX() && c.getPosicionY() == nave.getPosicionY()) {
                c.activar();
                ultimoCheckPoint = c;
                mensaje = "CheckPoint activado: " + c.getNombre();
            }
        }
    }

    private void revisarSatelites() {
        for (ElementoDinamico e : nivel.getElementosDinamicos()) {
            if (e instanceof Satelite) {
                Satelite s = (Satelite) e;
                if (!s.isUsada() && s.getPosicionX() == nave.getPosicionX() && s.getPosicionY() == nave.getPosicionY()) {
                    s.reparar(nave);
                    mensaje = s.getNombre() + ": " + s.getDescripcion();
                }
            }
        }
    }

    private void revisarEstadoNave() {
        if (nave.getVida() <= 0) {
            if (ultimoCheckPoint != null) {
                nave.reaparecer(ultimoCheckPoint);
                mensaje = mensaje + " Nave destruida: reapareces en " + ultimoCheckPoint.getNombre() + ".";
            } else {
                juegoTerminado = true;
                victoria = false;
                mensaje = "GAME OVER: tu nave fue destruida.";
                nivel.mostrarEstado();
            }
            return;
        }

        if (nave.getPosicionX() == columnas - 1) {
            juegoTerminado = true;
            victoria = true;
            mensaje = "¡LLEGASTE A LA META! Puntos: " + nave.calcularPuntos();
            nivel.mostrarEstado();
        }
    }

    public int getColumnas() { return columnas; }
    public int getFilas() { return filas; }
    public int getPuntos() { return nave.calcularPuntos(); }
    public Nave getNave() { return nave; }
    public Nivel getNivel() { return nivel; }
    public List<ItemEnMapa> getItemsEnMapa() { return itemsEnMapa; }
    public String getMensaje() { return mensaje; }
    public boolean isJuegoTerminado() { return juegoTerminado; }
    public boolean isVictoria() { return victoria; }
    public boolean isHayRayo() { return hayRayo; }
    public int getRayoX() { return rayoX; }
    public int getRayoY() { return rayoY; }
}