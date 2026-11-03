package org.uabc.ic.practica9poo;

import javafx.scene.paint.Color;

public class FantasmaFx extends PersonajeFx {

    public FantasmaFx(String nombre, int vida, int posicionX, int posicionY, Color color) {
        super(nombre, vida, posicionX, posicionY, color);
    }

    public String obtenerMejorDireccion(int pacmanX, int pacmanY, java.util.List<ObstaculoFx> paredes) {
        int diffX = pacmanX - getPosicionX();
        int diffY = pacmanY - getPosicionY();
        
        String dirX = diffX > 0 ? "este" : "oeste";
        String dirY = diffY > 0 ? "sur" : "norte";

        if (Math.abs(diffX) > Math.abs(diffY)) {
            if (!hayPared(dirX, paredes)) return dirX;
            if (!hayPared(dirY, paredes)) return dirY;
        } else {
            if (!hayPared(dirY, paredes)) return dirY;
            if (!hayPared(dirX, paredes)) return dirX;
        }
        
        String[] todas = {"norte", "sur", "este", "oeste"};
        for (String dir : todas) {
            if (!hayPared(dir, paredes)) return dir;
        }
        return "este";
    }

    private boolean hayPared(String direccion, java.util.List<ObstaculoFx> paredes) {
        int nextX = getPosicionX();
        int nextY = getPosicionY();
        
        if (direccion.equals("este")) nextX++;
        if (direccion.equals("oeste")) nextX--;
        if (direccion.equals("sur")) nextY++;
        if (direccion.equals("norte")) nextY--;

        for (ObstaculoFx p : paredes) {
            if (p.getPosicionX() == nextX && p.getPosicionY() == nextY) {
                return true;
            }
        }
        return false;
    }
}
