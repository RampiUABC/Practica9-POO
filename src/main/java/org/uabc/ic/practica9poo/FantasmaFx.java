package org.uabc.ic.practica9poo;

import javafx.scene.paint.Color;
import java.util.List;

public class FantasmaFx extends PersonajeFx {
    private String colorNombre;

    public FantasmaFx(String nombre, int vida, int posicionX, int posicionY, String colorNombre) {
        super(nombre, vida, posicionX, posicionY, parsearColor(colorNombre));
        this.colorNombre = colorNombre.toUpperCase();
    }

    public String getColorNombre() {
        return colorNombre;
    }

    public static Color parsearColor(String nombreColor) {
        switch (nombreColor.toUpperCase()) {
            case "RED":
                return Color.RED;
            case "CYAN":
                return Color.CYAN;
            case "PINK":
                return Color.PINK;
            case "ORANGE":
                return Color.ORANGE;
            default:
                return Color.MAGENTA;
        }
    }

    public String obtenerMejorDireccion(int pacmanX, int pacmanY, List<ObstaculoFx> paredes) {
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

    private boolean hayPared(String direccion, List<ObstaculoFx> paredes) {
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

    @Override
    public String toFormatoArchivo() {
        return "FANTASMA;" + getNombre() + ";" + colorNombre + ";" + getPosicionX() + ";" + getPosicionY();
    }
}