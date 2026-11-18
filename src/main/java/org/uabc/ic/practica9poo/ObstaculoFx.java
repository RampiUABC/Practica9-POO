package org.uabc.ic.practica9poo;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.uabc.ic.practica9poo.practica8.Obstaculo;

public class ObstaculoFx extends Obstaculo {
    private Rectangle nodoGrafico;
    private static final int TAMANO_CELDA = 40;

    public ObstaculoFx(String nombre, int danio, int posicionX, int posicionY) {
        super(nombre, danio, posicionX, posicionY);
        this.nodoGrafico = new Rectangle(TAMANO_CELDA, TAMANO_CELDA, Color.web("#1919A6"));
        this.nodoGrafico.setTranslateX(posicionX * TAMANO_CELDA);
        this.nodoGrafico.setTranslateY(posicionY * TAMANO_CELDA);
        this.nodoGrafico.setStroke(Color.BLUE);
        this.nodoGrafico.setStrokeWidth(2);
    }

    public Rectangle getNodoGrafico() {
        return nodoGrafico;
    }

    public String toFormatoArchivo() {
        return "OBSTACULO;" + getPosicionX() + ";" + getPosicionY() + ";" + getDanio();
    }
}