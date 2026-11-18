package org.uabc.ic.practica9poo;

import javafx.scene.paint.Color;

public class SuperRecompensaFx extends RecompensaFx {

    public SuperRecompensaFx(String nombre, int valor, String tipo, int posX, int posY) {
        super(nombre, valor, tipo, posX, posY);
        getNodoGrafico().setRadius(8);
        getNodoGrafico().setFill(Color.WHITE);
    }

    @Override
    public String toFormatoArchivo() {
        return "SUPER_RECOMPENSA;" + getPosX() + ";" + getPosY() + ";" + getValor();
    }
}