package com.example.examen.ui.adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.example.examen.R;
import com.example.examen.model.Entrenamiento;
import com.example.examen.utils.IconosManager;
import java.util.List;

/**
 * Adapter personalizado para mostrar una lista de entrenamientos en un ListView.
 *
 * Esta clase se encarga de:
 * - Convertir los datos del modelo (Entrenamiento) en vistas visuales
 * - Cargar y mostrar las imágenes de los entrenamientos desde assets o almacenamiento interno
 * - Optimizar el rendimiento reutilizando vistas (ViewHolder pattern implícito)
 * - Manejar la actualización de la lista cuando cambian los datos
 */
public class EntrenamientoAdapter extends ArrayAdapter<Entrenamiento> {
    private Context context;
    private List<Entrenamiento> entrenamientos;
    private IconosManager iconosManager;
    private Entrenamiento entrenamientoSeleccionado;

    /**
     * Constructor del adapter.
     *
     * @param context El contexto de la aplicación (generalmente un Fragment o Activity)
     * @param entrenamientos Lista de entrenamientos que se van a mostrar
     */
    public EntrenamientoAdapter(Context context, List<Entrenamiento> entrenamientos) {
        super(context, R.layout.item_entrenamiento, entrenamientos);
        this.context = context;
        this.entrenamientos = entrenamientos;
        this.iconosManager = new IconosManager(context);
    }

    /**
     * Establece cuál entrenamiento debe aparecer como seleccionado
     */
    public void setSeleccionado(Entrenamiento entrenamiento) {
        this.entrenamientoSeleccionado = entrenamiento;
        notifyDataSetChanged(); // Refrescar para mostrar la selección
    }

    /**
     * Metodo principal que crea y configura la vista para cada elemento de la lista.
     * Se llama automáticamente por el ListView para cada posición visible.
     *
     * @param position Posición del elemento en la lista
     * @param convertView Vista reciclada (null si es nueva)
     * @param parent ViewGroup padre que contiene la vista
     * @return Vista configurada con los datos del entrenamiento
     */
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        try {
            // Verificar que la posición sea válida
            if (entrenamientos == null || position < 0 || position >= entrenamientos.size()) {
                // Crear vista vacía si hay problema con la posición
                if (convertView == null) {
                    LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                    convertView = inflater.inflate(R.layout.item_entrenamiento, parent, false);
                }
                return convertView;
            }

            // Reutilizar vista existente o crear una nueva (optimización de memoria)
            if (convertView == null) {
                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                if (inflater == null) {
                    return new View(context); // Fallback si hay problema con el inflater
                }
                convertView = inflater.inflate(R.layout.item_entrenamiento, parent, false);
            }

            // Obtener el entrenamiento correspondiente a esta posición
            Entrenamiento entrenamiento = entrenamientos.get(position);

            if (entrenamiento == null) {
                return convertView; // Retornar vista vacía si el entrenamiento es null
            }

            // Referenciar los elementos visuales del layout
            ImageView imageView = convertView.findViewById(R.id.imageView_entrenamiento);
            TextView textViewNombre = convertView.findViewById(R.id.textView_nombre);
            TextView textViewDescripcion = convertView.findViewById(R.id.textView_descripcion);

            // Verificar que las vistas existen antes de usarlas
            if (imageView != null) {
                cargarImagenEntrenamiento(entrenamiento.getNombreImagen(), imageView);
            }

            if (textViewNombre != null) {
                String nombre = entrenamiento.getNombre();
                textViewNombre.setText(nombre != null ? nombre : "Sin nombre");
            }

            if (textViewDescripcion != null) {
                String descripcion = entrenamiento.getDescripcion();
                textViewDescripcion.setText(descripcion != null ? descripcion : "Sin descripción");
            }

            // Aplicar estilo visual para el elemento seleccionado
            aplicarEstiloSeleccion(convertView, entrenamiento);

            return convertView;

        } catch (Exception e) {
            e.printStackTrace();
            // En caso de cualquier error, devolver una vista básica
            if (convertView == null) {
                return new View(context);
            }
            return convertView;
        }
    }

    /**
     * Método helper para cargar las imágenes de los entrenamientos.
     * Carga la imagen especificada desde assets o usa default si no se encuentra.
     *
     * @param nombreImagen Nombre del archivo de imagen a cargar (viene del archivo entrenamientos.txt)
     * @param imageView ImageView donde mostrar la imagen
     */
    private void cargarImagenEntrenamiento(String nombreImagen, ImageView imageView) {
        try {
            if (imageView == null || iconosManager == null) {
                return;
            }

            Bitmap bitmap = null;

            // Si tenemos nombre de imagen, intentar cargarla desde assets
            if (nombreImagen != null && !nombreImagen.isEmpty()) {
                bitmap = iconosManager.getIconoBitmap(nombreImagen);
            }

            // Si no se encontró la imagen o no hay nombre, usar imagen por defecto
            if (bitmap == null || bitmap.isRecycled()) {
                bitmap = iconosManager.getIconoBitmap(iconosManager.getIconoDefault());
            }

            // Establecer la imagen en el ImageView
            if (bitmap != null && !bitmap.isRecycled()) {
                imageView.setImageBitmap(bitmap);
            } else {
                // Último recurso: icono del sistema
                imageView.setImageResource(android.R.drawable.ic_menu_gallery);
            }

        } catch (Exception e) {
            e.printStackTrace();
            // En caso de error, usar icono del sistema
            try {
                if (imageView != null) {
                    imageView.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Actualiza la lista de entrenamientos y notifica al ListView para que se refresque.
     *
     * @param nuevosEntrenamientos Nueva lista de entrenamientos
     */
    public void updateEntrenamientos(List<Entrenamiento> nuevosEntrenamientos) {
        try {
            if (this.entrenamientos != null) {
                this.entrenamientos.clear();
                if (nuevosEntrenamientos != null) {
                    this.entrenamientos.addAll(nuevosEntrenamientos);
                }
                notifyDataSetChanged(); // Notifica al ListView que los datos han cambiado
            }
        } catch (Exception e) {
            e.printStackTrace();
            // En caso de error, intentar reemplazar la lista completa
            try {
                if (nuevosEntrenamientos != null) {
                    this.entrenamientos = nuevosEntrenamientos;
                    notifyDataSetChanged();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Aplica el estilo visual correspondiente al elemento según si está seleccionado o no
     */
    private void aplicarEstiloSeleccion(View convertView, Entrenamiento entrenamiento) {
        if (convertView == null || entrenamiento == null) return;

        boolean esSeleccionado = entrenamientoSeleccionado != null &&
                                entrenamientoSeleccionado.getId() == entrenamiento.getId();

        try {
            if (esSeleccionado) {
                // Aplicar estilo de selección (fondo destacado)
                convertView.setBackgroundColor(0xFF87CEEB); // Light blue
            } else {
                // Aplicar estilo normal (fondo transparente)
                convertView.setBackgroundColor(0x00000000); // Transparent
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
