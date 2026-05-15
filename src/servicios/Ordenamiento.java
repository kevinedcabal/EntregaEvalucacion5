package servicios;

import modelos.Persona;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class Ordenamiento {

    public static void desordenarDatos(List<Persona> lista) {
        Random rand = new Random();
        for (int i = lista.size() - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            Persona temp = lista.get(i);
            lista.set(i, lista.get(j));
            lista.set(j, temp);
        }
    }

    public static void ordenarAZ(List<Persona> lista) {
        lista.sort(Comparator.comparing(Persona::getApellido1, String.CASE_INSENSITIVE_ORDER));
    }

    public static void ordenarZA(List<Persona> lista) {
        lista.sort(Comparator.comparing(Persona::getApellido1, String.CASE_INSENSITIVE_ORDER).reversed());
    }

    public static boolean insertarEnArchivo(String ruta, Persona p) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ruta, true))) {
            bw.newLine(); 
            bw.write(p.escribeCSV());
            return true;
        } catch (IOException e) {
            System.err.println("Error al escribir: " + e.getMessage());
            return false;
        }
    }

}