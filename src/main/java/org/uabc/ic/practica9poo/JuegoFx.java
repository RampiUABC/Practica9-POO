package org.uabc.ic.practica9poo;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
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
    private int score = 0;
    private int vidas = 3;

    // Gestor de guardado (hereda de CheckPoint)
    private CheckPointFx saveManager;

    private final int[][] mapa = {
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

        HBox topBar = new HBox(15);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: #222222;");
        
        lblScore = new Label("Score: 0");
        lblScore.setTextFill(Color.WHITE);
        lblScore.setFont(new Font("Arial", 16));
        
        lblVidas = new Label("Vidas: 3");
        lblVidas.setTextFill(Color.WHITE);
        lblVidas.setFont(new Font("Arial", 16));

        lblEstado = new Label("");
        lblEstado.setTextFill(Color.YELLOW);
        lblEstado.setFont(new Font("Arial", 16));

        // BOTONES DE GUARDADO Y CARGA
        Button btnGuardar = new Button("Guardar");
        Button btnCargar = new Button("Cargar");
        // MUY IMPORTANTE: Evita que el botón se quede con el "foco" del teclado
        btnGuardar.setFocusTraversable(false);
        btnCargar.setFocusTraversable(false);
        
        topBar.getChildren().addAll(lblScore, lblVidas, btnGuardar, btnCargar, lblEstado);
        root.setTop(topBar);
        root.setCenter(gamePane);

        inventario = new Inventario(100);
        Nivel nivel = new Nivel("Laberinto PacMan", 1, "Normal", inventario);
        paredes = new ArrayList<>();
        puntos = new ArrayList<>();
        fantasmas = new ArrayList<>();

        // Inicializamos nuestro CheckPointFx
        saveManager = new CheckPointFx("PuntoSeguro", 0, 0, "pacman_save.txt");
        nivel.agregarCheckPoint(saveManager);

        construirMapa();

        pacman = new PersonajeFx("PacMan", vidas, 1, 1, Color.YELLOW);
        nivel.agregarElementoDinamico(pacman);
        gamePane.getChildren().add(pacman.getNodoGrafico());

        FantasmaFx fantasma1 = new FantasmaFx("Blinky", 1, 7, 4, Color.RED);
        FantasmaFx fantasma2 = new FantasmaFx("Inky", 1, 7, 5, Color.CYAN);
        fantasmas.add(fantasma1);
        fantasmas.add(fantasma2);

        for (FantasmaFx f : fantasmas) {
            nivel.agregarElementoDinamico(f);
            gamePane.getChildren().add(f.getNodoGrafico());
        }

        // LÓGICA DE BOTONES
        btnGuardar.setOnAction(e -> {
            if (vidas > 0) {
                saveManager.guardarEstado(score, vidas, pacman.getPosicionX(), pacman.getPosicionY(), fantasmas, puntos);
                lblEstado.setText("¡Partida Guardada!");
                lblEstado.setTextFill(Color.CYAN);
            }
        });

        btnCargar.setOnAction(e -> {
            List<String> data = saveManager.cargarEstado();
            if (data.isEmpty()) {
                lblEstado.setText("No hay datos");
                lblEstado.setTextFill(Color.RED);
                return;
            }
            try {
                score = Integer.parseInt(data.get(0));
                vidas = Integer.parseInt(data.get(1));
                String[] pacCoords = data.get(2).split(",");
                pacman.setPosicion(Integer.parseInt(pacCoords[0]), Integer.parseInt(pacCoords[1]));
                pacman.actualizarPosicionGrafica();

                // Restaurar fantasmas
                int numFantasmas = Integer.parseInt(data.get(3));
                int idx = 4;
                for(FantasmaFx f : fantasmas) gamePane.getChildren().remove(f.getNodoGrafico());
                fantasmas.clear();

                for (int i = 0; i < numFantasmas; i++) {
                    String[] fData = data.get(idx++).split(",");
                    Color colorFantasma = fData[0].equals("Blinky") ? Color.RED : Color.CYAN;
                    FantasmaFx f = new FantasmaFx(fData[0], 1, Integer.parseInt(fData[1]), Integer.parseInt(fData[2]), colorFantasma);
                    fantasmas.add(f);
                    gamePane.getChildren().add(f.getNodoGrafico());
                }

                // Restaurar puntos
                int numPuntos = Integer.parseInt(data.get(idx++));
                for(RecompensaFx p : puntos) gamePane.getChildren().remove(p.getNodoGrafico());
                puntos.clear();
                
                for (int i = 0; i < numPuntos; i++) {
                    String[] pData = data.get(idx++).split(",");
                    int tipo = Integer.parseInt(pData[0]);
                    int px = Integer.parseInt(pData[1]);
                    int py = Integer.parseInt(pData[2]);

                    if (tipo == 3) {
                        SuperRecompensaFx sp = new SuperRecompensaFx("SuperPunto", 50, "powerup", px, py);
                        puntos.add(sp);
                        gamePane.getChildren().add(sp.getNodoGrafico());
                    } else {
                        RecompensaFx rp = new RecompensaFx("Punto", 10, "comida", px, py);
                        puntos.add(rp);
                        gamePane.getChildren().add(rp.getNodoGrafico());
                    }
                }

                actualizarUI();
                lblEstado.setText("¡Partida Cargada!");
                lblEstado.setTextFill(Color.LIME);
                
                if (powerTimer != null) powerTimer.stop();
                pacman.setPoderoso(false);
                
                // Reiniciar el motor si el juego estaba pausado por game over o victoria
                if (vidas > 0 && !fantasmas.isEmpty()) {
                    timeline.play();
                }
            } catch (Exception ex) {
                lblEstado.setText("Error al cargar");
                lblEstado.setTextFill(Color.RED);
            }
        });

        Scene scene = new Scene(root, 650, 450);
        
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

        primaryStage.setTitle("Pac-Man UABC - JavaFX");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void construirMapa() {
        for (int y = 0; y < mapa.length; y++) {
            for (int x = 0; x < mapa[y].length; x++) {
                if (mapa[y][x] == 1) {
                    ObstaculoFx muro = new ObstaculoFx("Muro", 0, x, y);
                    paredes.add(muro);
                    gamePane.getChildren().add(muro.getNodoGrafico());
                } else if (mapa[y][x] == 0) {
                    RecompensaFx punto = new RecompensaFx("Punto", 10, "comida", x, y);
                    puntos.add(punto);
                    gamePane.getChildren().add(punto.getNodoGrafico());
                } else if (mapa[y][x] == 3) {
                    SuperRecompensaFx superPunto = new SuperRecompensaFx("SuperPunto", 50, "powerup", x, y);
                    puntos.add(superPunto);
                    gamePane.getChildren().add(superPunto.getNodoGrafico());
                }
            }
        }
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
        lblEstado.setText("¡PAC-MAN PODEROSO!");

        if (powerTimer != null) {
            powerTimer.stop();
        }

        powerTimer = new PauseTransition(Duration.seconds(3));
        powerTimer.setOnFinished(e -> {
            pacman.setPoderoso(false);
            lblEstado.setText("");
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
                    lblEstado.setText("¡VICTORIA!");
                    lblEstado.setTextFill(Color.LIME);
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
                    lblEstado.setText("GAME OVER");
                    lblEstado.setTextFill(Color.RED);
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

    public static void main(String[] args) {
        launch(args);
    }
}
