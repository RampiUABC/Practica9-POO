package org.uabc.ic.practica9poo;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import org.uabc.ic.practica9poo.practica8.Personaje;

public class PersonajeFx extends Personaje {
    private Circle nodoGrafico;
    private boolean esPoderoso;
    private Color colorBase;
    public static final int TAMANO_CELDA = 40;

    public PersonajeFx(String nombre, int vida, int posicionX, int posicionY, Color color) {
        super(nombre, vida, posicionX, posicionY);
        this.colorBase = color;
        this.nodoGrafico = new Circle(TAMANO_CELDA / 2.0 - 2, color);
        this.esPoderoso = false;
        actualizarPosicionGrafica();
    }

    public Circle getNodoGrafico() {
        return nodoGrafico;
    }

    public boolean esPoderoso() {
        return esPoderoso;
    }

    public void setPoderoso(boolean poderoso) {
        this.esPoderoso = poderoso;
        if (poderoso) {
            nodoGrafico.setFill(Color.DODGERBLUE);
        } else {
            nodoGrafico.setFill(colorBase);
        }
    }

    @Override
    public void mover(String direccion, int distancia) {
        if (direccion.equals("norte")) {
            setPosicion(getPosicionX(), getPosicionY() - distancia);
        } else if (direccion.equals("sur")) {
            setPosicion(getPosicionX(), getPosicionY() + distancia);
        } else if (direccion.equals("este")) {
            setPosicion(getPosicionX() + distancia, getPosicionY());
        } else if (direccion.equals("oeste")) {
            setPosicion(getPosicionX() - distancia, getPosicionY());
        }
        actualizarPosicionGrafica();
    }

    public void actualizarPosicionGrafica() {
        nodoGrafico.setTranslateX(getPosicionX() * TAMANO_CELDA + (TAMANO_CELDA / 2.0));
        nodoGrafico.setTranslateY(getPosicionY() * TAMANO_CELDA + (TAMANO_CELDA / 2.0));
    }

    public String toFormatoArchivo() {
        return "PACMAN;" + getPosicionX() + ";" + getPosicionY() + ";" + getVida() + ";" + esPoderoso;
    }
}