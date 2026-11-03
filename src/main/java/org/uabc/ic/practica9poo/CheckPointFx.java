package org.uabc.ic.practica9poo;

import org.uabc.ic.practica9poo.practica8.CheckPoint;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CheckPointFx extends CheckPoint {
    private String archivoGuardado;

    public CheckPointFx(String nombre, int posicionX, int posicionY, String archivoGuardado) {
        super(nombre, posicionX, posicionY);
        this.archivoGuardado = archivoGuardado;
    }

    public void guardarEstado(int score, int vidas, int pacX, int pacY, List<FantasmaFx> fantasmas, List<RecompensaFx> puntos) {
        activar(); // Llamamos al método de la clase padre CheckPoint
        try (PrintWriter out = new PrintWriter(new FileWriter(archivoGuardado))) {
            out.println(score);
            out.println(vidas);
            out.println(pacX + "," + pacY);
            
            out.println(fantasmas.size());
            for (FantasmaFx f : fantasmas) {
                out.println(f.getNombre() + "," + f.getPosicionX() + "," + f.getPosicionY());
            }
            
            out.println(puntos.size());
            for (RecompensaFx p : puntos) {
                int tipo = (p instanceof SuperRecompensaFx) ? 3 : 0;
                out.println(tipo + "," + p.getPosX() + "," + p.getPosY());
            }
        } catch (IOException e) {
            System.err.println("Error al guardar: " + e.getMessage());
        }
    }

    public List<String> cargarEstado() {
        List<String> lineas = new ArrayList<>();
        File file = new File(archivoGuardado);
        if (!file.exists()) return lineas;

        try (BufferedReader br = new BufferedReader(new FileReader(archivoGuardado))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                lineas.add(linea);
            }
        } catch (IOException e) {
            System.err.println("Error al cargar: " + e.getMessage());
        }
        return lineas;
    }
}
