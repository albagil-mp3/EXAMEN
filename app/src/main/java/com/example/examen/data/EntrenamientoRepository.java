package com.example.examen.data;

import android.content.Context;
import com.example.examen.model.Entrenamiento;
import com.example.examen.utils.IconosManager;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class EntrenamientoRepository {
    private static final String FILE_NAME = "entrenamientos.txt";
    private static final String ASSETS_FILE = "data/entrenamientos.txt";
    private static final String SEPARATOR = "|";

    private Context context;
    private IconosManager iconosManager;
    private File entrenamientosFile;

    public EntrenamientoRepository(Context context) {
        this.context = context;
        this.iconosManager = new IconosManager(context);
        this.entrenamientosFile = new File(context.getFilesDir(), FILE_NAME);
    }

    public List<Entrenamiento> getEntrenamientos() {
        List<Entrenamiento> entrenamientos = new ArrayList<>();

        // Primero intentar leer desde el archivo interno (datos del usuario)
        if (entrenamientosFile.exists()) {
            entrenamientos = readFromInternalFile();
        } else {
            // Si no existe archivo interno, leer desde assets y copiarlo
            entrenamientos = readFromAssetsAndCopy();
        }

        return entrenamientos;
    }

    private List<Entrenamiento> readFromInternalFile() {
        List<Entrenamiento> entrenamientos = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(entrenamientosFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Entrenamiento entrenamiento = parseEntrenamientoFromLine(line);
                    if (entrenamiento != null) {
                        entrenamientos.add(entrenamiento);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            // Si hay error, leer desde assets
            entrenamientos = readFromAssetsAndCopy();
        }

        return entrenamientos;
    }

    private List<Entrenamiento> readFromAssetsAndCopy() {
        List<Entrenamiento> entrenamientos = new ArrayList<>();

        try {
            // Intentar leer desde assets
            InputStream inputStream = context.getAssets().open(ASSETS_FILE);
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Entrenamiento entrenamiento = parseEntrenamientoFromLine(line);
                    if (entrenamiento != null) {
                        entrenamientos.add(entrenamiento);
                    }
                }
            }

            reader.close();

            // Copiar a archivo interno para futuras modificaciones
            saveEntrenamientos(entrenamientos);

        } catch (IOException e) {
            e.printStackTrace();
            // Si no existe en assets, crear una lista vacía
            entrenamientos = new ArrayList<>();
        }

        return entrenamientos;
    }

    public void saveEntrenamientos(List<Entrenamiento> entrenamientos) {
        try (FileWriter writer = new FileWriter(entrenamientosFile)) {
            for (Entrenamiento entrenamiento : entrenamientos) {
                String line = entrenamiento.getId() + SEPARATOR +
                             entrenamiento.getNombre() + SEPARATOR +
                             entrenamiento.getDescripcion() + SEPARATOR +
                             entrenamiento.getNombreImagen() + "\n";
                writer.write(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void addEntrenamiento(Entrenamiento entrenamiento) {
        List<Entrenamiento> entrenamientos = getEntrenamientos();
        entrenamiento.setId(getNextId(entrenamientos));

        // Siempre asignar imagen por defecto para nuevos entrenamientos
        entrenamiento.setNombreImagen(iconosManager.getIconoDefault());

        entrenamientos.add(entrenamiento);
        saveEntrenamientos(entrenamientos);
    }

    public void updateEntrenamiento(Entrenamiento entrenamientoActualizado) {
        List<Entrenamiento> entrenamientos = getEntrenamientos();
        for (int i = 0; i < entrenamientos.size(); i++) {
            if (entrenamientos.get(i).getId() == entrenamientoActualizado.getId()) {
                entrenamientos.set(i, entrenamientoActualizado);
                break;
            }
        }
        saveEntrenamientos(entrenamientos);
    }

    /**
     * Obtiene un entrenamiento por su ID
     */
    public Entrenamiento getEntrenamientoById(int id) {
        List<Entrenamiento> entrenamientos = getEntrenamientos();
        for (Entrenamiento entrenamiento : entrenamientos) {
            if (entrenamiento.getId() == id) {
                return entrenamiento;
            }
        }
        return null;
    }

    private int getNextId(List<Entrenamiento> entrenamientos) {
        int maxId = 0;
        for (Entrenamiento entrenamiento : entrenamientos) {
            if (entrenamiento.getId() > maxId) {
                maxId = entrenamiento.getId();
            }
        }
        return maxId + 1;
    }

    private Entrenamiento parseEntrenamientoFromLine(String line) {
        try {
            String[] parts = line.split("\\" + SEPARATOR, 4); // Limitar a 4 partes máximo
            if (parts.length >= 4) {
                int id = Integer.parseInt(parts[0]);
                String nombre = parts[1];
                String descripcion = parts[2];
                String nombreImagen = parts[3];
                return new Entrenamiento(id, nombre, descripcion, nombreImagen);
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        return null;
    }
}
