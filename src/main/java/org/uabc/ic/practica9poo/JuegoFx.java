package org.uabc.ic.practica9poo;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import org.uabc.ic.practica9poo.practica8.Inventario;
import org.uabc.ic.practica9poo.practica8.Nivel;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class JuegoFx extends Application {
    private Pane gamePane;
    private Nivel nivel;
    private PersonajeFx pacman;
    private List<FantasmaFx> fantasmas;
    private Inventario inventario;
    private List<ObstaculoFx> paredes;
    private List<RecompensaFx> puntos;
    private Timeline timeline;
    private PauseTransition powerTimer;

    private Label lblScore;
    private Label lblVidas;
    private Label lblEstado;
    private ComboBox<String> cmbRanuras;

    private int score = 0;
    private int vidas = 3;

    private GestorPartidas gestorPartidas;
    private CheckPointFx puntoControl;

    private final int[][] mapaInicial = {
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
            {1,3,0,0,0,0,0,1,0,0,0,0,0,0,1},
            {1,0,1,1,0,1,0,1,0,1,0,1,1,0,1},
            {1,0,0,0,0,1,0,0,0,1,0,0,0,0,1},
            {1,0,1,1,0,1,1,2,1,1,0,1,1,0,1},
            {1,0,0,0,0,0,0,2,0,0,0,0,0,0,1},
            {1,0,1,1,0,1,1,1,1,1,0,1,1,0,1},
            {1,0,1,0,0,0,0,1,0,0,0,0,1,0,1},
            {1,0,0,0,1,1,0,0,0,1,1,0,0,3,1},
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}
    };

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        gamePane = new Pane();
        gamePane.setStyle("-fx-background-color: black;");

        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #222222;");

        lblScore = new Label("Score: 0");
        lblScore.setTextFill(Color.WHITE);
        lblScore.setFont(new Font("Arial", 14));

        lblVidas = new Label("Vidas: 3");
        lblVidas.setTextFill(Color.WHITE);
        lblVidas.setFont(new Font("Arial", 14));

        gestorPartidas = new GestorPartidas();

        cmbRanuras = new ComboBox<>();
        cmbRanuras.setPrefWidth(220);
        cmbRanuras.setFocusTraversable(false);
        actualizarComboRanuras(0);

        Button btnGuardar = new Button("Guardar Partida");
        Button btnCargar = new Button("Cargar Partida");
        Button btnReiniciar = new Button("Reiniciar");
        btnGuardar.setFocusTraversable(false);
        btnCargar.setFocusTraversable(false);
        btnReiniciar.setFocusTraversable(false);

        lblEstado = new Label("");
        lblEstado.setTextFill(Color.YELLOW);
        lblEstado.setFont(new Font("Arial", 14));

        topBar.getChildren().addAll(
                lblScore, lblVidas, cmbRanuras, btnGuardar, btnCargar, btnReiniciar, lblEstado
        );
        root.setTop(topBar);
        root.setCenter(gamePane);

        paredes = new ArrayList<>();
        puntos = new ArrayList<>();
        fantasmas = new ArrayList<>();

        inicializarNivelPorDefecto();

        // R02: Guardar estado actual en la ranura seleccionada
        btnGuardar.setOnAction(e -> {
            int ranura = cmbRanuras.getSelectionModel().getSelectedIndex();
            if (ranura < 0) ranura = 0;

            if (vidas <= 0) {
                mostrarMensaje("No puedes guardar en Game Over", Color.ORANGE);
                gamePane.requestFocus();
                return;
            }

            puntoControl.setRanuraAsociada(ranura);
            puntoControl.activar();

            boolean guardado = gestorPartidas.guardarPartida(
                    ranura, score, vidas, nivel.getNombre(), pacman, fantasmas, paredes, puntos
            );

            if (guardado) {
                actualizarComboRanuras(ranura);
                mostrarMensaje("¡Guardado en Ranura " + (ranura + 1) + "!", Color.CYAN);
            } else {
                mostrarMensaje("Error al guardar partida", Color.RED);
            }
            gamePane.requestFocus();
        });

        // R01: Leer configuración/estado desde archivo y restaurar el nivel
        btnCargar.setOnAction(e -> {
            int ranura = cmbRanuras.getSelectionModel().getSelectedIndex();
            if (ranura < 0) ranura = 0;
            cargarDesdeRanura(ranura);
            gamePane.requestFocus();
        });

        btnReiniciar.setOnAction(e -> {
            if (powerTimer != null) powerTimer.stop();
            inicializarNivelPorDefecto();
            mostrarMensaje("Nivel reiniciado", Color.WHITE);
            if (timeline != null) timeline.play();
            gamePane.requestFocus();
        });

        Scene scene = new Scene(root, 780, 455);

        scene.setOnKeyPressed(event -> {
            if (vidas <= 0 || fantasmas.isEmpty()) return;

            int posXAnt = pacman.getPosicionX();
            int posYAnt = pacman.getPosicionY();
            int distancia = 1;

            if (event.getCode() == KeyCode.UP || event.getCode() == KeyCode.W) pacman.mover("norte", distancia);
            if (event.getCode() == KeyCode.DOWN || event.getCode() == KeyCode.S) pacman.mover("sur", distancia);
            if (event.getCode() == KeyCode.LEFT || event.getCode() == KeyCode.A) pacman.mover("oeste", distancia);
            if (event.getCode() == KeyCode.RIGHT || event.getCode() == KeyCode.D) pacman.mover("este", distancia);

            verificarColisionesPacman(posXAnt, posYAnt);
        });

        timeline = new Timeline(new KeyFrame(Duration.millis(450), e -> moverFantasmas()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        primaryStage.setTitle("Pac-Man UABC - Práctica 10 (Persistencia)");
        primaryStage.setScene(scene);
        primaryStage.show();
        gamePane.requestFocus();
    }

    private void inicializarNivelPorDefecto() {
        score = 0;
        vidas = 3;
        gamePane.getChildren().clear();
        paredes.clear();
        puntos.clear();
        fantasmas.clear();

        inventario = new Inventario(200);
        nivel = new Nivel("Laberinto PacMan", 1, "Normal", inventario);
        puntoControl = new CheckPointFx("PuntoSeguro", 1, 1, 0);
        nivel.agregarCheckPoint(puntoControl);

        for (int y = 0; y < mapaInicial.length; y++) {
            for (int x = 0; x < mapaInicial[y].length; x++) {
                if (mapaInicial[y][x] == 1) {
                    ObstaculoFx muro = new ObstaculoFx("Muro", 0, x, y);
                    paredes.add(muro);
                    nivel.agregarObstaculo(muro);
                    gamePane.getChildren().add(muro.getNodoGrafico());
                } else if (mapaInicial[y][x] == 0) {
                    RecompensaFx punto = new RecompensaFx("Punto", 10, "comida", x, y);
                    puntos.add(punto);
                    gamePane.getChildren().add(punto.getNodoGrafico());
                } else if (mapaInicial[y][x] == 3) {
                    SuperRecompensaFx superPunto = new SuperRecompensaFx("SuperPunto", 50, "powerup", x, y);
                    puntos.add(superPunto);
                    gamePane.getChildren().add(superPunto.getNodoGrafico());
                }
            }
        }

        pacman = new PersonajeFx("PacMan", vidas, 1, 1, Color.YELLOW);
        nivel.agregarElementoDinamico(pacman);
        gamePane.getChildren().add(pacman.getNodoGrafico());

        FantasmaFx fantasma1 = new FantasmaFx("Blinky", 1, 7, 4, "RED");
        FantasmaFx fantasma2 = new FantasmaFx("Inky", 1, 7, 5, "CYAN");
        fantasmas.add(fantasma1);
        fantasmas.add(fantasma2);

        for (FantasmaFx f : fantasmas) {
            nivel.agregarElementoDinamico(f);
            gamePane.getChildren().add(f.getNodoGrafico());
        }

        actualizarUI();
        mostrarMensaje("", Color.YELLOW);
    }

    private void cargarDesdeRanura(int ranura) {
        List<String> lineas = gestorPartidas.leerPartida(ranura);
        if (lineas.isEmpty()) {
            mostrarMensaje("Ranura " + (ranura + 1) + " vacía", Color.RED);
            return;
        }

        try {
            if (timeline != null) timeline.stop();
            if (powerTimer != null) powerTimer.stop();

            gamePane.getChildren().clear();
            paredes.clear();
            puntos.clear();
            fantasmas.clear();

            inventario = new Inventario(200);
            String nombreNivel = "Laberinto PacMan";

            for (String linea : lineas) {
                String[] datos = linea.split(";");
                String tipo = datos[0];

                switch (tipo) {
                    case "ESTADO":
                        score = Integer.parseInt(datos[1]);
                        vidas = Integer.parseInt(datos[2]);
                        if (datos.length >= 4) nombreNivel = datos[3];
                        nivel = new Nivel(nombreNivel, 1, "Normal", inventario);
                        puntoControl = new CheckPointFx("PuntoSeguro", 1, 1, ranura);
                        nivel.agregarCheckPoint(puntoControl);
                        break;

                    case "PACMAN":
                        int px = Integer.parseInt(datos[1]);
                        int py = Integer.parseInt(datos[2]);
                        int pVidas = Integer.parseInt(datos[3]);
                        boolean poderoso = Boolean.parseBoolean(datos[4]);
                        pacman = new PersonajeFx("PacMan", pVidas, px, py, Color.YELLOW);
                        pacman.setPoderoso(poderoso);
                        nivel.agregarElementoDinamico(pacman);
                        gamePane.getChildren().add(pacman.getNodoGrafico());
                        break;

                    case "OBSTACULO":
                        int ox = Integer.parseInt(datos[1]);
                        int oy = Integer.parseInt(datos[2]);
                        int danio = Integer.parseInt(datos[3]);
                        ObstaculoFx muro = new ObstaculoFx("Muro", danio, ox, oy);
                        paredes.add(muro);
                        nivel.agregarObstaculo(muro);
                        gamePane.getChildren().add(muro.getNodoGrafico());
                        break;

                    case "FANTASMA":
                        String fNombre = datos[1];
                        String fColor = datos[2];
                        int fx = Integer.parseInt(datos[3]);
                        int fy = Integer.parseInt(datos[4]);
                        FantasmaFx fantasma = new FantasmaFx(fNombre, 1, fx, fy, fColor);
                        fantasmas.add(fantasma);
                        nivel.agregarElementoDinamico(fantasma);
                        gamePane.getChildren().add(fantasma.getNodoGrafico());
                        break;

                    case "RECOMPENSA":
                        int rx = Integer.parseInt(datos[1]);
                        int ry = Integer.parseInt(datos[2]);
                        int rValor = Integer.parseInt(datos[3]);
                        RecompensaFx punto = new RecompensaFx("Punto", rValor, "comida", rx, ry);
                        puntos.add(punto);
                        gamePane.getChildren().add(punto.getNodoGrafico());
                        break;

                    case "SUPER_RECOMPENSA":
                        int srx = Integer.parseInt(datos[1]);
                        int sry = Integer.parseInt(datos[2]);
                        int srValor = Integer.parseInt(datos[3]);
                        SuperRecompensaFx superPunto = new SuperRecompensaFx("SuperPunto", srValor, "powerup", srx, sry);
                        puntos.add(superPunto);
                        gamePane.getChildren().add(superPunto.getNodoGrafico());
                        break;
                }
            }

            if (pacman != null) pacman.getNodoGrafico().toFront();
            for (FantasmaFx f : fantasmas) {
                f.getNodoGrafico().toFront();
            }

            actualizarUI();
            mostrarMensaje("¡Ranura " + (ranura + 1) + " cargada!", Color.LIME);

            if (pacman != null && pacman.esPoderoso()) {
                activarModoPoderoso();
            }

            if (vidas > 0 && !fantasmas.isEmpty() && timeline != null) {
                timeline.play();
            }
        } catch (Exception ex) {
            mostrarMensaje("Archivo dañado en Ranura " + (ranura + 1), Color.RED);
            System.err.println("Error al reconstruir partida: " + ex.getMessage());
        }
    }

    private void actualizarComboRanuras(int indiceSeleccionado) {
        List<String> resumenes = gestorPartidas.obtenerResumenRanuras();
        cmbRanuras.getItems().setAll(resumenes);
        cmbRanuras.getSelectionModel().select(indiceSeleccionado);
    }

    private void moverFantasmas() {
        if (vidas <= 0 || fantasmas.isEmpty()) return;

        for (FantasmaFx f : new ArrayList<>(fantasmas)) {
            String direccion = f.obtenerMejorDireccion(pacman.getPosicionX(), pacman.getPosicionY(), paredes);
            f.mover(direccion, 1);
            verificarColisionConFantasma(f);
        }
    }

    private void verificarColisionesPacman(int xAnt, int yAnt) {
        for (ObstaculoFx pared : paredes) {
            if (pacman.getPosicionX() == pared.getPosicionX() && pacman.getPosicionY() == pared.getPosicionY()) {
                pacman.setPosicion(xAnt, yAnt);
                pacman.actualizarPosicionGrafica();
                return;
            }
        }

        Iterator<RecompensaFx> iter = puntos.iterator();
        while (iter.hasNext()) {
            RecompensaFx punto = iter.next();
            if (pacman.getPosicionX() == punto.getPosX() && pacman.getPosicionY() == punto.getPosY()) {
                inventario.agregarItem(punto);
                gamePane.getChildren().remove(punto.getNodoGrafico());
                iter.remove();
                score += punto.getValor();

                if (punto instanceof SuperRecompensaFx) {
                    activarModoPoderoso();
                }

                actualizarUI();
            }
        }

        for (FantasmaFx f : new ArrayList<>(fantasmas)) {
            verificarColisionConFantasma(f);
        }
    }

    private void activarModoPoderoso() {
        pacman.setPoderoso(true);
        mostrarMensaje("¡PAC-MAN PODEROSO!", Color.YELLOW);

        if (powerTimer != null) {
            powerTimer.stop();
        }

        powerTimer = new PauseTransition(Duration.seconds(3));
        powerTimer.setOnFinished(e -> {
            pacman.setPoderoso(false);
            mostrarMensaje("", Color.YELLOW);
        });
        powerTimer.play();
    }

    private void verificarColisionConFantasma(FantasmaFx f) {
        if (fantasmas.contains(f) && pacman.getPosicionX() == f.getPosicionX() && pacman.getPosicionY() == f.getPosicionY()) {
            if (pacman.esPoderoso()) {
                f.destruye();
                gamePane.getChildren().remove(f.getNodoGrafico());
                fantasmas.remove(f);
                score += 200;
                actualizarUI();

                if (fantasmas.isEmpty()) {
                    mostrarMensaje("¡VICTORIA!", Color.LIME);
                    timeline.stop();
                    if (powerTimer != null) powerTimer.stop();
                }
            } else {
                vidas--;
                pacman.recibirDaño(1);
                actualizarUI();

                if (vidas > 0) {
                    pacman.setPosicion(1, 1);
                    pacman.actualizarPosicionGrafica();
                } else {
                    mostrarMensaje("GAME OVER", Color.RED);
                    gamePane.getChildren().remove(pacman.getNodoGrafico());
                    timeline.stop();
                    if (powerTimer != null) powerTimer.stop();
                }
            }
        }
    }

    private void actualizarUI() {
        lblScore.setText("Score: " + score);
        lblVidas.setText("Vidas: " + vidas);
    }

    private void mostrarMensaje(String texto, Color color) {
        lblEstado.setText(texto);
        lblEstado.setTextFill(color);
    }

    public static void main(String[] args) {
        launch(args);
    }
}