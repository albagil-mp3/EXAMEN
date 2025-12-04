package com.example.examen.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import androidx.fragment.app.Fragment;
import com.example.examen.R;
import com.example.examen.model.Entrenamiento;
import com.example.examen.ui.adapters.EntrenamientoAdapter;
import java.util.ArrayList;
import java.util.List;

public class ListaEntrenamientosFragment extends Fragment {
    private EntrenamientoAdapter adapter;
    private List<Entrenamiento> entrenamientos;
    private OnEntrenamientoSelectedListener listener;
    private Entrenamiento entrenamientoSeleccionado;

    public interface OnEntrenamientoSelectedListener {
        void onEntrenamientoSelected(Entrenamiento entrenamiento);
    }

    public void setOnEntrenamientoSelectedListener(OnEntrenamientoSelectedListener listener) {
        this.listener = listener;
    }

    public void setEntrenamientos(List<Entrenamiento> entrenamientos) {
        this.entrenamientos = entrenamientos;
        if (adapter != null) {
            adapter.updateEntrenamientos(entrenamientos);
            // Restaurar selección si existe
            if (entrenamientoSeleccionado != null) {
                adapter.setSeleccionado(entrenamientoSeleccionado);
            }
        }
        // Si el adaptador aún no existe, los datos se establecerán en onCreateView
    }

    /**
     * Establece cuál entrenamiento debe aparecer como seleccionado visualmente
     */
    public void setSeleccionActual(Entrenamiento entrenamiento) {
        this.entrenamientoSeleccionado = entrenamiento;
        if (adapter != null) {
            adapter.setSeleccionado(entrenamiento);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_lista_entrenamientos, container, false);

        ListView listView = view.findViewById(R.id.listView_entrenamientos);

        // Crear el adaptador con los entrenamientos (pueden ser null inicialmente)
        if (entrenamientos != null) {
            adapter = new EntrenamientoAdapter(getContext(), entrenamientos);
        } else {
            adapter = new EntrenamientoAdapter(getContext(), new ArrayList<>());
        }

        // Establecer selección inicial si existe
        if (entrenamientoSeleccionado != null) {
            adapter.setSeleccionado(entrenamientoSeleccionado);
        }

        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view1, position, id) -> {
            if (listener != null && entrenamientos != null && position < entrenamientos.size()) {
                Entrenamiento seleccionado = entrenamientos.get(position);
                entrenamientoSeleccionado = seleccionado;
                adapter.setSeleccionado(seleccionado);
                listener.onEntrenamientoSelected(seleccionado);
            }
        });

        return view;
    }

    public void updateEntrenamientos(List<Entrenamiento> nuevosEntrenamientos) {
        this.entrenamientos = nuevosEntrenamientos;
        if (adapter != null) {
            adapter.updateEntrenamientos(nuevosEntrenamientos);
            // Restaurar selección si existe
            if (entrenamientoSeleccionado != null) {
                adapter.setSeleccionado(entrenamientoSeleccionado);
            }
        }
        // Si el adaptador aún no existe, los datos se establecerán en onCreateView
    }
}
