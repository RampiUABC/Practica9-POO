package org.uabc.ic.practica9poo;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class GestorPartidas {
    public static final int TOTAL_RANURAS = 4;
    private static final String[] ARCHIVOS = {
            "partida_1.txt",
            "partida_2.txt",
            "partida_3.txt",
            "partida_4.txt"
    };

    public String obtenerNombreArchivo(int indiceRanura) {
        if (indiceRanura < 0 || indiceRanura >= TOTAL_RANURAS) {
            return ARCHIVOS[0];
        }
        return ARCHIVOS[indiceRanura];
    }

    // R02: Guarda el estado completo del nivel y sus entidades en el .txt correspondiente
    public boolean guardarPartida(
            int indiceRanura,
            int score,
            int vidas,
            String nombreNivel,
            PersonajeFx pacman,
            List<FantasmaFx> fantasmas,
            List<ObstaculoFx> paredes,
            List<RecompensaFx> puntos) {

        String ruta = obtenerNombreArchivo(indiceRanura);
        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(ruta)))) {
            writer.println("ESTADO;" + score + ";" + vidas + ";" + nombreNivel);
            writer.println(pacman.toFormatoArchivo());

            for (ObstaculoFx muro : paredes) {
                writer.println(muro.toFormatoArchivo());
            }

            for (FantasmaFx fantasma : fantasmas) {
                writer.println(fantasma.toFormatoArchivo());
            }

            // Polimorfismo: llama a RecompensaFx.toFormatoArchivo() o SuperRecompensaFx.toFormatoArchivo()
            for (RecompensaFx punto : puntos) {
                writer.println(punto.toFormatoArchivo());
            }

            return true;
        } catch (IOException e) {
            System.err.println("Error al guardar en " + ruta + ": " + e.getMessage());
            return false;
        }
    }

    // R01: Lee todas las líneas del archivo de configuración/partida seleccionada
    public List<String> leerPartida(int indiceRanura) {
        List<String> lineas = new ArrayList<>();
        String ruta = obtenerNombreArchivo(indiceRanura);
        File archivo = new File(ruta);

        if (!archivo.exists()) {
            return lineas;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    lineas.add(linea.trim());
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer " + ruta + ": " + e.getMessage());
        }
        return lineas;
    }

    // Genera las etiquetas descriptivas para las 4 opciones del ComboBox
    public List<String> obtenerResumenRanuras() {
        List<String> resumenes = new ArrayList<>();

        for (int i = 0; i < TOTAL_RANURAS; i++) {
            File archivo = new File(ARCHIVOS[i]);
            String etiqueta = "Ranura " + (i + 1) + " - Vacía";

            if (archivo.exists() && archivo.length() > 0) {
                try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
                    String primeraLinea = reader.readLine();
                    if (primeraLinea != null && primeraLinea.startsWith("ESTADO;")) {
                        String[] partes = primeraLinea.split(";");
                        if (partes.length >= 3) {
                            etiqueta = "Ranura " + (i + 1) + " - Score: " + partes[1] + " | Vidas: " + partes[2];
                        }
                    }
                } catch (IOException e) {
                    etiqueta = "Ranura " + (i + 1) + " - Error de lectura";
                }
            }
            resumenes.add(etiqueta);
        }
        return resumenes;
    }
}