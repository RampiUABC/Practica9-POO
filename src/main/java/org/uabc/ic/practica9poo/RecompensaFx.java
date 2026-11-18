package org.uabc.ic.practica9poo;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import org.uabc.ic.practica9poo.practica8.Recompensa;

public class RecompensaFx extends Recompensa {
    private Circle nodoGrafico;
    private int posX, posY;
    private static final int TAMANO_CELDA = 40;

    public RecompensaFx(String nombre, int valor, String tipo, int posX, int posY) {
        super(nombre, valor, tipo);
        this.posX = posX;
        this.posY = posY;
        this.nodoGrafico = new Circle(3, Color.web("#FFB8AE"));
        this.nodoGrafico.setTranslateX(posX * TAMANO_CELDA + (TAMANO_CELDA / 2.0));
        this.nodoGrafico.setTranslateY(posY * TAMANO_CELDA + (TAMANO_CELDA / 2.0));
    }

    public Circle getNodoGrafico() { return nodoGrafico; }
    public int getPosX() { return posX; }
    public int getPosY() { return posY; }

    public String toFormatoArchivo() {
        return "RECOMPENSA;" + posX + ";" + posY + ";" + getValor();
    }
}