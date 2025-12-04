package com.example.examen.ui.fragments;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

import com.example.examen.R;
import com.example.examen.model.Entrenamiento;
import com.example.examen.utils.IconosManager;

import java.util.List;

public class DetalleEntrenamientoFragment extends Fragment {
    private TextView textViewNombre;
    private TextView textViewDescripcion;
    private ImageView imageView;
    private Entrenamiento entrenamiento;
    private OnImagenCambiadaListener listener;
    private IconosManager iconosManager;

    public interface OnImagenCambiadaListener {
        void onImagenCambiada(Entrenamiento entrenamiento, String nuevaImagen);
    }

    public void setOnImagenCambiadaListener(OnImagenCambiadaListener listener) {
        this.listener = listener;
    }

    public void setEntrenamiento(Entrenamiento entrenamiento) {
        this.entrenamiento = entrenamiento;

        // Debug: verificar que el entrenamiento no sea null
        if (entrenamiento != null) {
            System.out.println("DetalleFragment: Configurando entrenamiento: " + entrenamiento.getNombre());
        } else {
            System.out.println("DetalleFragment: Configurando entrenamiento NULL");
        }

        // Actualizar UI inmediatamente si todo está listo
        if (areViewsReady()) {
            updateUI();
        } else if (getView() != null) {
            // Usar ViewTreeObserver para detectar cuando las vistas estén listas
            getView().getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    if (areViewsReady()) {
                        getView().getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        updateUI();
                    }
                }
            });
        } else {
            System.out.println("DetalleFragment: Vista no lista, esperando onCreateView");
        }
    }

    /**
     * Verifica si todas las vistas necesarias están inicializadas y listas
     */
    private boolean areViewsReady() {
        return getView() != null &&
               textViewNombre != null &&
               textViewDescripcion != null &&
               imageView != null &&
               iconosManager != null;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_detalle_entrenamiento, container, false);

        // Inicializar IconosManager con verificación de contexto
        if (getContext() != null) {
            iconosManager = new IconosManager(getContext());
        }

        textViewNombre = view.findViewById(R.id.textView_detalle_nombre);
        textViewDescripcion = view.findViewById(R.id.textView_detalle_descripcion);
        imageView = view.findViewById(R.id.imageView_detalle);

        imageView.setOnClickListener(v -> mostrarDialogoSeleccionImagen());

        // Actualizar UI después de que todo esté inicializado
        updateUI();

        return view;
    }

    private void updateUI() {
        // Verificación robusta antes de actualizar
        if (!areViewsReady()) {
            return;
        }

        try {
            if (entrenamiento != null) {
                // Hay entrenamiento seleccionado, mostrar sus datos
                String nombre = entrenamiento.getNombre();
                String descripcion = entrenamiento.getDescripcion();

                // Verificar que los valores no sean null y manejar apropiadamente
                if (nombre != null && !nombre.trim().isEmpty()) {
                    textViewNombre.setText(nombre);
                } else {
                    textViewNombre.setText("Sin nombre");
                }

                if (descripcion != null && !descripcion.trim().isEmpty()) {
                    textViewDescripcion.setText(descripcion);
                } else {
                    textViewDescripcion.setText("Sin descripción");
                }

                // Hacer visibles los elementos
                textViewNombre.setVisibility(View.VISIBLE);
                textViewDescripcion.setVisibility(View.VISIBLE);
                imageView.setVisibility(View.VISIBLE);

                // Cargar imagen
                cargarImagen();
            } else {
                // No hay entrenamiento seleccionado, mostrar estado vacío
                mostrarEstadoVacio();
            }
        } catch (Exception e) {
            e.printStackTrace();
            // En caso de error, mostrar información de debug
            mostrarEstadoError();
        }
    }

    /**
     * Método separado para cargar la imagen del entrenamiento
     */
    private void cargarImagen() {
        try {
            String nombreImagen = entrenamiento.getNombreImagen();
            if (nombreImagen != null && !nombreImagen.isEmpty()) {
                Bitmap bitmap = iconosManager.getIconoBitmap(nombreImagen);
                if (bitmap != null && !bitmap.isRecycled()) {
                    imageView.setImageBitmap(bitmap);
                    return;
                }
            }

            // Usar imagen por defecto
            Bitmap defaultBitmap = iconosManager.getIconoBitmap(iconosManager.getIconoDefault());
            if (defaultBitmap != null && !defaultBitmap.isRecycled()) {
                imageView.setImageBitmap(defaultBitmap);
            } else {
                // Último recurso
                imageView.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } catch (Exception e) {
            e.printStackTrace();
            imageView.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    /**
     * Muestra un estado vacío cuando no hay entrenamiento seleccionado
     */
    private void mostrarEstadoVacio() {
        try {
            if (textViewNombre != null) {
                textViewNombre.setText("Selecciona un entrenamiento");
                textViewNombre.setVisibility(View.VISIBLE);
            }
            if (textViewDescripcion != null) {
                textViewDescripcion.setText("Toca un entrenamiento de la lista para ver sus detalles aquí");
                textViewDescripcion.setVisibility(View.VISIBLE);
            }
            if (imageView != null) {
                imageView.setVisibility(View.GONE); // Ocultar imagen cuando no hay selección
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Muestra información de error para debug
     */
    private void mostrarEstadoError() {
        try {
            if (textViewNombre != null) {
                textViewNombre.setText("Error al cargar entrenamiento");
                textViewNombre.setVisibility(View.VISIBLE);
            }
            if (textViewDescripcion != null) {
                textViewDescripcion.setText("Hubo un problema al mostrar los datos. Intenta seleccionar otro entrenamiento.");
                textViewDescripcion.setVisibility(View.VISIBLE);
            }
            if (imageView != null) {
                imageView.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Método público para forzar la actualización de la UI
     */
    public void actualizarUI() {
        if (getView() != null) {
            getView().post(() -> {
                updateUI();
            });
        } else {
            // Si no hay vista, usar handler con delay
            new android.os.Handler().postDelayed(() -> {
                updateUI();
            }, 100);
        }
    }

    private void mostrarDialogoSeleccionImagen() {
        if (entrenamiento == null) return;

        // Obtener solo iconos disponibles en assets
        List<String> iconosDisponibles = iconosManager.getIconosDisponibles();

        String[] opciones = iconosDisponibles.toArray(new String[0]);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Seleccionar imagen");
        builder.setItems(opciones, (dialog, which) -> {
            // Seleccionar uno de los iconos disponibles en assets
            String nombreImagen = opciones[which];
            cambiarImagen(nombreImagen);
        });
        builder.show();
    }


    private void cambiarImagen(String nombreImagen) {
        entrenamiento.setNombreImagen(nombreImagen);
        updateUI();

        if (listener != null) {
            listener.onImagenCambiada(entrenamiento, nombreImagen);
        }
    }
}
