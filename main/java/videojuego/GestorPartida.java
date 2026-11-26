package videojuego;

import java.util.ArrayList;
import java.util.List;

public class GestorPartida {

    private GestorArchivo gestorArchivo;

    public GestorPartida() {
        this.gestorArchivo = new GestorArchivo();
    }

    public boolean existePartida(String nombreArchivo) {
        return gestorArchivo.existeArchivo(nombreArchivo);
    }

    public List<String> leerPartida(String nombreArchivo) {
        return gestorArchivo.leerConfiguracion(nombreArchivo);
    }

    public boolean crearArchivoInicial(String nombreArchivo) {
        return gestorArchivo.escribirConfiguracion(nombreArchivo, crearConfiguracionPorDefecto());
    }
    //List para la Configuracion de los Objetos
    public List<String> crearConfiguracionPorDefecto() {
        int columnas = 15;
        int filas = 10;
        int capacidadInventario = 7;
        int vidaInicial = 100;

        List<String> lineas = crearEncabezado();
        lineas.add("TABLERO," + columnas + "," + filas);
        lineas.add("INVENTARIO," + capacidadInventario);
        lineas.add("NIVEL,Cinturon de Asteroides,1,Facil");
        lineas.add("NAVE,Halcon," + vidaInicial + "," + vidaInicial + ",0,4");
        lineas.add("CHECKPOINT,Estacion,6,5,false");

        int[][] asteroides = {
                {3, 2}, {3, 7}, {5, 0}, {5, 5}, {7, 3}, {7, 8},
                {9, 1}, {9, 6}, {11, 4}, {11, 9}, {13, 2}, {13, 7}
        };
        for (int i = 0; i < asteroides.length; i++) {
            String direccion = (i % 2 == 0) ? "ABAJO" : "ARRIBA";
            //Aqui esta el daño del objeto asteroide
            lineas.add("ASTEROIDE,Asteroide,80," + asteroides[i][0] + "," + asteroides[i][1] + "," + direccion);
        }

        lineas.add("SATELITE,Satelite 1,Repara 25 de vida,2,1");
        lineas.add("SATELITE,Satelite 2,Repara 25 de vida,12,6");

        lineas.add("ARMA_MAPA,Laser,50,5.0,2,5");
        int[][] cristales = {
                {4, 2}, {6, 6}, {7, 5}, {8, 9}, {9, 4}, {10, 2}, {11, 7}, {12, 5}
        };
        for (int[] pos : cristales) {
            lineas.add("RECOMPENSA_MAPA,Cristal,10,Cristal," + pos[0] + "," + pos[1]);
        }
        return lineas;
    }

    public boolean guardarPartida(String nombreArchivo, int columnas, int filas, Nave nave,
                                  Nivel nivel, List<ItemEnMapa> itemsEnMapa) {
        List<String> lineas = crearEncabezado();
        lineas.add("TABLERO," + columnas + "," + filas);
        lineas.add("INVENTARIO," + nave.getInventario().getCapacidadMaxima());
        lineas.add("NIVEL," + nivel.getNombre() + "," + nivel.getNumero() + "," + nivel.getDificultad());
        lineas.add("NAVE," + nave.getNombre() + "," + nave.getVida() + "," + nave.getVidaMaxima()
                + "," + nave.getPosicionX() + "," + nave.getPosicionY());

        for (CheckPoint c : nivel.getCheckPoints()) {
            lineas.add("CHECKPOINT," + c.getNombre() + "," + c.getPosicionX() + "," + c.getPosicionY()
                    + "," + c.isActivado());
        }

        for (Obstaculo o : nivel.getObstaculos()) {
            if (!o.isDestruido()) {
                lineas.add("ASTEROIDE," + o.getNombre() + "," + o.getDaño() + "," + o.getPosicionX()
                        + "," + o.getPosicionY() + "," + o.getDireccionActual());
            }
        }

        for (ElementoDinamico e : nivel.getElementosDinamicos()) {
            if (e instanceof Satelite) {
                Satelite s = (Satelite) e;
                if (!s.isUsada()) {
                    lineas.add("SATELITE," + s.getNombre() + "," + s.getDescripcion() + ","
                            + s.getPosicionX() + "," + s.getPosicionY());
                }
            }
        }

        for (ItemEnMapa i : itemsEnMapa) {
            if (i.getItem() instanceof Arma) {
                Arma a = (Arma) i.getItem();
                lineas.add("ARMA_MAPA," + a.getNombre() + "," + a.getDaño() + "," + a.getAlcance()
                        + "," + i.getPosicionX() + "," + i.getPosicionY());
            } else if (i.getItem() instanceof Recompensa) {
                Recompensa r = (Recompensa) i.getItem();
                lineas.add("RECOMPENSA_MAPA," + r.getNombre() + "," + r.getValor() + "," + r.getTipo()
                        + "," + i.getPosicionX() + "," + i.getPosicionY());
            }
        }

        for (Inventariable item : nave.getInventario().getItems()) {
            if (item instanceof Arma) {
                Arma a = (Arma) item;
                lineas.add("ARMA_INVENTARIO," + a.getNombre() + "," + a.getDaño() + "," + a.getAlcance());
            } else if (item instanceof Recompensa) {
                Recompensa r = (Recompensa) item;
                lineas.add("RECOMPENSA_INVENTARIO," + r.getNombre() + "," + r.getValor() + "," + r.getTipo());
            }
        }

        return gestorArchivo.escribirConfiguracion(nombreArchivo, lineas);
    }

    public String[] separarLinea(String linea) {
        linea = linea.trim();
        if (linea.isEmpty() || linea.startsWith("#")) {
            return null;
        }
        String[] campos = linea.split(",");
        for (int i = 0; i < campos.length; i++) {
            campos[i] = campos[i].trim();
        }
        return campos;
    }

    private List<String> crearEncabezado() {
        List<String> lineas = new ArrayList<>();
        lineas.add("# Configuracion del juego (las lineas que empiezan con # se ignoran)");
        lineas.add("# TABLERO,columnas,filas");
        lineas.add("# INVENTARIO,capacidad");
        lineas.add("# NIVEL,nombre,numero,dificultad");
        lineas.add("# NAVE,nombre,vida,vidaMaxima,x,y");
        lineas.add("# CHECKPOINT,nombre,x,y,activado");
        lineas.add("# ASTEROIDE,nombre,dano,x,y,direccion");
        lineas.add("# SATELITE,nombre,descripcion,x,y");
        lineas.add("# ARMA_MAPA,nombre,dano,alcance,x,y");
        lineas.add("# RECOMPENSA_MAPA,nombre,valor,tipo,x,y");
        lineas.add("# ARMA_INVENTARIO,nombre,dano,alcance");
        lineas.add("# RECOMPENSA_INVENTARIO,nombre,valor,tipo");
        return lineas;
    }
}