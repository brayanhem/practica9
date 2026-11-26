package videojuego;

import java.util.HashMap;
import java.util.Map;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.util.Duration;

public class VistaJuego extends VBox {

    private double celda = 56;
    private int msPorTick = 700;
    private int msAnimacion = 600;
    private String archivoConfiguracion = "configuracion.txt";

    private Juego juego;
    private Pane capaDinamica;
    private Map<Object, Node> spritesActivos = new HashMap<>();
    private Timeline temporizador;

    private Label lblVida;
    private Label lblInventario;
    private Label lblCheckPoint;
    private Label lblMensaje;

    private Image imgNave;
    private Image imgEstacion;
    private Image imgAsteroide;
    private Image imgFondo;
    private Image imgCristal;
    private Image imgLaser;
    private Image imgSatelite;

    public VistaJuego() {
        super(8);
        setPadding(new Insets(15));
        setStyle("-fx-background-color: #0b0b2b;");

        juego = new Juego(archivoConfiguracion);
        cargarImagenes();
        construirInterfaz();
        crearSprites();
        refrescar();
        iniciarTemporizador();
    }

    private void cargarImagenes() {
        imgAsteroide = new Image("file:src/main/resources/asteroide.png");
        imgNave = new Image("file:src/main/resources/nave.png");
        imgEstacion = new Image("file:src/main/resources/estacion.png");
        imgCristal = new Image("file:src/main/resources/cristal.png");
        imgLaser = new Image("file:src/main/resources/laser.png");
        imgSatelite = new Image("file:src/main/resources/satelite.png");
        imgFondo = new Image("file:src/main/resources/espacio.png");
    }

    private void construirInterfaz() {
        capaDinamica = new Pane();
        double ancho = juego.getColumnas() * celda;
        double alto = juego.getFilas() * celda;
        capaDinamica.setPrefSize(ancho, alto);
        capaDinamica.setMinSize(ancho, alto);
        capaDinamica.setMaxSize(ancho, alto);

        lblVida = crearEtiqueta("");
        lblInventario = crearEtiqueta("");
        lblCheckPoint = crearEtiqueta("");
        lblMensaje = crearEtiqueta("");
        lblMensaje.setWrapText(true);
        lblMensaje.setMinHeight(36);
        lblMensaje.setMaxWidth(ancho);

        Label lblAyuda = crearEtiqueta("Flechas/WASD: mover  |  ESPACIO: disparar  |  G: guardar  |  L: cargar");

        Button btnReiniciar = crearBoton("Reiniciar", () -> reiniciarPartida());
        Button btnGuardar = crearBoton("Guardar", () -> guardarPartida());
        Button btnCargar = crearBoton("Cargar", () -> cargarPartida());

        HBox filaInfo = new HBox(30, lblVida, lblCheckPoint, lblInventario);
        HBox filaAyuda = new HBox(10, btnGuardar, btnCargar, btnReiniciar, lblAyuda);

        getChildren().addAll(filaInfo, capaDinamica, lblMensaje, filaAyuda);
    }

    private Label crearEtiqueta(String texto) {
        Label etiqueta = new Label(texto);
        etiqueta.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
        return etiqueta;
    }

    private Button crearBoton(String texto, Runnable accion) {
        Button boton = new Button(texto);
        boton.setFocusTraversable(false);
        boton.setOnAction(e -> accion.run());
        return boton;
    }

    private void iniciarTemporizador() {
        temporizador = new Timeline(new KeyFrame(Duration.millis(msPorTick), e -> {
            juego.avanzarTiempo();
            deslizarElementos();
            refrescar();
        }));
        temporizador.setCycleCount(Timeline.INDEFINITE);
        temporizador.play();
    }

    public void manejarTecla(KeyCode codigo) {
        switch (codigo) {
            case UP:
            case W:
                juego.moverNave("ARRIBA");
                break;
            case DOWN:
            case S:
                juego.moverNave("ABAJO");
                break;
            case LEFT:
            case A:
                juego.moverNave("IZQUIERDA");
                break;
            case RIGHT:
            case D:
                juego.moverNave("DERECHA");
                break;
            case SPACE:
                juego.disparar();
                if (juego.isHayRayo()) {
                    dibujarRayoLaser();
                }
                break;
            case G:
                guardarPartida();
                return;
            case L:
                cargarPartida();
                return;
            default:
                return;
        }
        refrescar();
    }

    private void dibujarRayoLaser() {
        double inicioX = (juego.getNave().getPosicionX() + 0.5) * celda;
        double inicioY = (juego.getNave().getPosicionY() + 0.5) * celda;
        double finX = (juego.getRayoX() + 0.5) * celda;
        double finY = (juego.getRayoY() + 0.5) * celda;

        Line rayo = new Line(inicioX, inicioY, finX, finY);
        rayo.setStroke(Color.CYAN);
        rayo.setStrokeWidth(4);
        capaDinamica.getChildren().add(rayo);

        PauseTransition pausa = new PauseTransition(Duration.millis(150));
        pausa.setOnFinished(e -> capaDinamica.getChildren().remove(rayo));
        pausa.play();
    }

    private void reiniciarPartida() {
        temporizador.stop();
        juego = new Juego();
        crearSprites();
        refrescar();
        temporizador.playFromStart();
    }

    private void guardarPartida() {
        juego.guardarPartida(archivoConfiguracion);
        refrescar();
    }

    private void cargarPartida() {
        temporizador.stop();
        juego = new Juego(archivoConfiguracion);
        crearSprites();
        refrescar();
        temporizador.playFromStart();
    }

    private void crearSprites() {
        capaDinamica.getChildren().clear();
        spritesActivos.clear();

        ImageView fondo = new ImageView(imgFondo);
        fondo.setFitWidth(juego.getColumnas() * celda);
        fondo.setFitHeight(juego.getFilas() * celda);
        capaDinamica.getChildren().add(fondo);

        for (CheckPoint c : juego.getNivel().getCheckPoints()) {
            agregarSprite(c, crearImagen(imgEstacion), c.getPosicionX(), c.getPosicionY());
        }

        for (ItemEnMapa e : juego.getItemsEnMapa()) {
            Node sprite = (e.getItem() instanceof Arma) ? crearImagen(imgLaser) : crearImagen(imgCristal);
            agregarSprite(e, sprite, e.getPosicionX(), e.getPosicionY());
        }

        for (Obstaculo o : juego.getNivel().getObstaculos()) {
            agregarSprite(o, crearImagen(imgAsteroide), o.getPosicionX(), o.getPosicionY());
        }

        for (ElementoDinamico e : juego.getNivel().getElementosDinamicos()) {
            if (e instanceof Satelite) {
                Satelite s = (Satelite) e;
                agregarSprite(s, crearImagen(imgSatelite), s.getPosicionX(), s.getPosicionY());
            }
        }

        Nave nave = juego.getNave();
        agregarSprite(nave, crearImagen(imgNave), nave.getPosicionX(), nave.getPosicionY());
    }

    private void agregarSprite(Object objeto, Node sprite, int x, int y) {
        sprite.setTranslateX(x * celda);
        sprite.setTranslateY(y * celda);
        spritesActivos.put(objeto, sprite);
        capaDinamica.getChildren().add(sprite);
    }

    private ImageView crearImagen(Image imagen) {
        ImageView vista = new ImageView(imagen);
        vista.setFitWidth(celda - 8);
        vista.setFitHeight(celda - 8);
        vista.setPreserveRatio(true);
        vista.setX(4);
        vista.setY(4);
        return vista;
    }

    private void deslizarElementos() {
        for (Object objeto : spritesActivos.keySet()) {
            Node sprite = spritesActivos.get(objeto);
            if (objeto instanceof Obstaculo) {
                Obstaculo o = (Obstaculo) objeto;
                if (!o.isDestruido()) deslizar(sprite, o.getPosicionX(), o.getPosicionY());
            } else if (objeto instanceof Satelite) {
                Satelite s = (Satelite) objeto;
                if (!s.isUsada()) deslizar(sprite, s.getPosicionX(), s.getPosicionY());
            }
        }
    }

    private void deslizar(Node sprite, int x, int y) {
        double destinoX = x * celda;
        double destinoY = y * celda;

        if (Math.abs(sprite.getTranslateY() - destinoY) > 2 * celda) {
            sprite.setTranslateX(destinoX);
            sprite.setTranslateY(destinoY);
            return;
        }

        TranslateTransition animacion = new TranslateTransition(Duration.millis(msAnimacion), sprite);
        animacion.setToX(destinoX);
        animacion.setToY(destinoY);
        animacion.setInterpolator(Interpolator.LINEAR);
        animacion.play();
    }

    private void refrescar() {
        actualizarSprites();
        actualizarPanel();
    }

    private void actualizarSprites() {
        for (Object objeto : spritesActivos.keySet()) {
            Node sprite = spritesActivos.get(objeto);
            if (objeto instanceof Obstaculo) {
                sprite.setVisible(!((Obstaculo) objeto).isDestruido());
            } else if (objeto instanceof Satelite) {
                sprite.setVisible(!((Satelite) objeto).isUsada());
            } else if (objeto instanceof ItemEnMapa) {
                sprite.setVisible(juego.getItemsEnMapa().contains(objeto));
            } else if (objeto instanceof CheckPoint) {
                sprite.setOpacity(((CheckPoint) objeto).isActivado() ? 1.0 : 0.4);
            } else if (objeto instanceof Nave) {
                Nave nave = (Nave) objeto;
                sprite.setTranslateX(nave.getPosicionX() * celda);
                sprite.setTranslateY(nave.getPosicionY() * celda);
            }
        }
    }

    private void actualizarPanel() {
        Nave nave = juego.getNave();
        lblVida.setText("Vida: " + nave.getVida() + " / " + nave.getVidaMaxima());

        String estadoCheckPoint = "sin activar";
        for (CheckPoint c : juego.getNivel().getCheckPoints()) {
            if (c.isActivado()) {
                estadoCheckPoint = "ACTIVADO";
            }
        }
        lblCheckPoint.setText("CheckPoint: " + estadoCheckPoint);

        StringBuilder texto = new StringBuilder();
        texto.append("Inventario (").append(nave.getInventario().getItems().size())
                .append("/").append(nave.getInventario().getCapacidadMaxima()).append("): ");
        for (Inventariable item : nave.getInventario().getItems()) {
            texto.append(item).append("  ");
        }
        lblInventario.setText(texto.toString());
        lblMensaje.setText(juego.getMensaje());
    }
}
