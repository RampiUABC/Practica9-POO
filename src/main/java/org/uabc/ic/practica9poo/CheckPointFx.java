package org.uabc.ic.practica9poo;

import org.uabc.ic.practica9poo.practica8.CheckPoint;

public class CheckPointFx extends CheckPoint {
    private int ranuraAsociada;

    public CheckPointFx(String nombre, int posicionX, int posicionY, int ranuraAsociada) {
        super(nombre, posicionX, posicionY);
        this.ranuraAsociada = ranuraAsociada;
    }

    public int getRanuraAsociada() {
        return ranuraAsociada;
    }

    public void setRanuraAsociada(int ranuraAsociada) {
        this.ranuraAsociada = ranuraAsociada;
    }
}