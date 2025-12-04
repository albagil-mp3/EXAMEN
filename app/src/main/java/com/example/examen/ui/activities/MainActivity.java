package com.example.examen.ui.activities;

import android.app.AlertDialog;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.examen.R;
import com.example.examen.model.Entrenamiento;
import com.example.examen.data.EntrenamientoRepository;
import com.example.examen.ui.fragments.ListaEntrenamientosFragment;
import com.example.examen.ui.fragments.DetalleEntrenamientoFragment;
import com.example.examen.utils.IconosManager;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity
        implements ListaEntrenamientosFragment.OnEntrenamientoSelectedListener,
                   DetalleEntrenamientoFragment.OnImagenCambiadaListener {

    private List<Entrenamiento> entrenamientos;
    private ListaEntrenamientosFragment listaFragment;
    private DetalleEntrenamientoFragment detalleFragment;
    private Entrenamiento entrenamientoSeleccionado;
    private boolean mostrandoDetalle = false;
    private EntrenamientoRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repository = new EntrenamientoRepository(this);
        cargarEntrenamientos();

        // Restaurar estado después de cargar entrenamientos
        if (savedInstanceState != null) {
            int entrenamientoId = savedInstanceState.getInt("entrenamiento_seleccionado", -1);
            mostrandoDetalle = savedInstanceState.getBoolean("mostrando_detalle", false);

            if (entrenamientoId != -1 && entrenamientos != null) {
                // Buscar el entrenamiento en la lista cargada
                for (Entrenamiento entrenamiento : entrenamientos) {
                    if (entrenamiento.getId() == entrenamientoId) {
                        entrenamientoSeleccionado = entrenamiento;
                        break;
                    }
                }
            }
        }

        setupFragments();

        // Añadir listener para cambios en el backstack
        getSupportFragmentManager().addOnBackStackChangedListener(() -> {
            if (getSupportFragmentManager().getBackStackEntryCount() == 0) {
                mostrandoDetalle = false;
                updateActionBarTitle();
            }
        });
    }

    private void updateActionBarTitle() {
        if (getSupportActionBar() != null) {
            if (mostrandoDetalle && entrenamientoSeleccionado != null) {
                // Mostrar el nombre del entrenamiento seleccionado
                String nombreEntrenamiento = entrenamientoSeleccionado.getNombre();
                if (nombreEntrenamiento != null && !nombreEntrenamiento.isEmpty()) {
                    getSupportActionBar().setTitle(nombreEntrenamiento);
                } else {
                    getSupportActionBar().setTitle("Detalle");
                }
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            } else {
                getSupportActionBar().setTitle(R.string.app_name);
                getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            }
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        try {
            super.onSaveInstanceState(outState);
            if (entrenamientoSeleccionado != null) {
                outState.putInt("entrenamiento_seleccionado", entrenamientoSeleccionado.getId());
            }
            // Guardar si estamos mostrando detalle (importante para portrait)
            outState.putBoolean("mostrando_detalle", mostrandoDetalle);

            // También guardar si hay selección activa (útil para landscape)
            outState.putBoolean("hay_seleccion", entrenamientoSeleccionado != null);
        } catch (Exception e) {
            e.printStackTrace();
            // En caso de error, al menos guardar el estado básico
            try {
                super.onSaveInstanceState(outState);
                outState.putBoolean("mostrando_detalle", false);
                outState.putBoolean("hay_seleccion", false);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Método para asegurar que la selección se muestre correctamente después de configurar fragmentos
     */
    private void asegurarSeleccionVisible() {
        if (entrenamientoSeleccionado == null) return;

        try {
            if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
                // En landscape, asegurar que tanto lista como detalle muestren la selección
                if (listaFragment != null) {
                    // Verificar si la vista está lista antes de usar post
                    if (listaFragment.getView() != null) {
                        listaFragment.getView().post(() -> {
                            listaFragment.setSeleccionActual(entrenamientoSeleccionado);
                        });
                    } else {
                        // Si la vista no está lista, usar un handler para intentar más tarde
                        new android.os.Handler().postDelayed(() -> {
                            if (listaFragment != null) {
                                listaFragment.setSeleccionActual(entrenamientoSeleccionado);
                            }
                        }, 100);
                    }
                }
                if (detalleFragment != null) {
                    // Configurar directamente - el fragmento maneja el timing internamente
                    detalleFragment.setEntrenamiento(entrenamientoSeleccionado);
                }
            } else {
                // En portrait, si hay selección y no estamos mostrando detalle, navegar a detalle
                if (!mostrandoDetalle) {
                    mostrandoDetalle = true;
                    updateActionBarTitle();

                    detalleFragment = new DetalleEntrenamientoFragment();
                    detalleFragment.setOnImagenCambiadaListener(this);

                    // Configurar entrenamiento antes de la transacción
                    if (entrenamientoSeleccionado != null) {
                        detalleFragment.setEntrenamiento(entrenamientoSeleccionado);
                    }

                    FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
                    ft.replace(R.id.fragment_lista, detalleFragment);
                    ft.addToBackStack(null);
                    ft.commit();

                    // Asegurar configuración después del commit
                    new android.os.Handler().postDelayed(() -> {
                        if (detalleFragment != null && entrenamientoSeleccionado != null) {
                            detalleFragment.setEntrenamiento(entrenamientoSeleccionado);
                            detalleFragment.actualizarUI();
                        }
                    }, 150);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Verificar una vez más que el estado sea consistente después de resumir
        if (entrenamientoSeleccionado != null) {
            new android.os.Handler().postDelayed(() -> {
                asegurarSeleccionVisible();
            }, 200); // Dar tiempo a que los fragmentos se configuren completamente
        }
    }

    private void cargarEntrenamientos() {
        try {
            entrenamientos = repository.getEntrenamientos();
            if (entrenamientos == null) {
                entrenamientos = new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            // En caso de error, usar lista vacía
            entrenamientos = new ArrayList<>();
        }
    }

    private void setupFragments() {
        try {
            FragmentManager fm = getSupportFragmentManager();

            // Configurar fragmento de lista SIEMPRE (portrait y landscape)
            listaFragment = (ListaEntrenamientosFragment) fm.findFragmentById(R.id.fragment_lista);
            if (listaFragment == null) {
                listaFragment = new ListaEntrenamientosFragment();
                FragmentTransaction ft = fm.beginTransaction();
                ft.replace(R.id.fragment_lista, listaFragment);
                ft.commitNow(); // Usar commitNow para ejecutar inmediatamente
            }

            // SIEMPRE configurar el fragmento de lista
            listaFragment.setOnEntrenamientoSelectedListener(this);
            if (entrenamientos != null && !entrenamientos.isEmpty()) {
                listaFragment.setEntrenamientos(entrenamientos);
            }

            // En landscape, configurar TAMBIÉN el fragmento de detalle
            if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
                detalleFragment = (DetalleEntrenamientoFragment) fm.findFragmentById(R.id.fragment_detalle);
                if (detalleFragment == null) {
                    detalleFragment = new DetalleEntrenamientoFragment();
                    FragmentTransaction ft = fm.beginTransaction();
                    ft.replace(R.id.fragment_detalle, detalleFragment);
                    ft.commitNow(); // Usar commitNow para ejecutar inmediatamente
                }

                if (detalleFragment != null) {
                    detalleFragment.setOnImagenCambiadaListener(this);

                    // Configurar el entrenamiento directamente - el fragmento manejará el timing internamente
                    if (entrenamientoSeleccionado != null) {
                        detalleFragment.setEntrenamiento(entrenamientoSeleccionado);
                    } else {
                        detalleFragment.setEntrenamiento(null);
                    }
                }

                // Configurar la selección visual en la lista DESPUÉS de configurar entrenamientos
                if (entrenamientoSeleccionado != null && listaFragment != null) {
                    listaFragment.setSeleccionActual(entrenamientoSeleccionado);
                }

                // En landscape, resetear el estado de mostrandoDetalle ya que ambos fragmentos están visibles
                mostrandoDetalle = false;

                // Limpiar el back stack si venimos de portrait con detalle
                if (fm.getBackStackEntryCount() > 0) {
                    fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
                }
            } else {
                // En portrait - verificar si necesitamos mostrar detalle
                if ((mostrandoDetalle && entrenamientoSeleccionado != null) ||
                    (entrenamientoSeleccionado != null && fm.getBackStackEntryCount() == 0)) {
                    // En portrait, mostrar detalle si:
                    // 1. Estábamos mostrando detalle antes, O
                    // 2. Hay un entrenamiento seleccionado y no hay back stack (venimos de landscape)

                    mostrandoDetalle = true; // Asegurar que el estado esté correcto
                    detalleFragment = new DetalleEntrenamientoFragment();
                    if (detalleFragment != null) {
                        detalleFragment.setOnImagenCambiadaListener(this);

                        // Configurar entrenamiento con verificación adicional
                        if (entrenamientoSeleccionado != null) {
                            detalleFragment.setEntrenamiento(entrenamientoSeleccionado);
                        }

                        FragmentTransaction ft = fm.beginTransaction();
                        ft.replace(R.id.fragment_lista, detalleFragment);
                        ft.addToBackStack(null);
                        ft.commit(); // Aquí sí podemos usar commit normal

                        // Forzar configuración después del commit
                        new android.os.Handler().postDelayed(() -> {
                            if (detalleFragment != null && entrenamientoSeleccionado != null) {
                                detalleFragment.setEntrenamiento(entrenamientoSeleccionado);
                                detalleFragment.actualizarUI();
                            }
                        }, 100);
                    }
                }
            }

            updateActionBarTitle();

            // Asegurar que la selección sea visible después de configurar fragmentos
            asegurarSeleccionVisible();
        } catch (Exception e) {
            e.printStackTrace();
            // En caso de error, al menos intentar configurar fragmento de lista básico
            try {
                FragmentManager fm = getSupportFragmentManager();
                if (listaFragment == null) {
                    listaFragment = new ListaEntrenamientosFragment();
                    FragmentTransaction ft = fm.beginTransaction();
                    ft.replace(R.id.fragment_lista, listaFragment);
                    ft.commitNow();

                    if (entrenamientos != null) {
                        listaFragment.setEntrenamientos(entrenamientos);
                    }
                    listaFragment.setOnEntrenamientoSelectedListener(this);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private void updateFragments() {
        if (listaFragment != null) {
            listaFragment.updateEntrenamientos(entrenamientos);
        }

        if (detalleFragment != null && entrenamientoSeleccionado != null) {
            detalleFragment.setEntrenamiento(entrenamientoSeleccionado);
        }
    }

    @Override
    public void onEntrenamientoSelected(Entrenamiento entrenamiento) {
        entrenamientoSeleccionado = entrenamiento;

        // Debug: verificar que el entrenamiento llegue correctamente
        if (entrenamiento != null) {
            System.out.println("MainActivity: Entrenamiento seleccionado: " + entrenamiento.getNombre());
        } else {
            System.out.println("MainActivity: Entrenamiento seleccionado es NULL");
        }

        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
            // Siempre obtener la referencia actual del fragmento de detalle
            FragmentManager fm = getSupportFragmentManager();
            detalleFragment = (DetalleEntrenamientoFragment) fm.findFragmentById(R.id.fragment_detalle);

            if (detalleFragment != null) {
                // Configurar el entrenamiento
                detalleFragment.setEntrenamiento(entrenamiento);

                // Forzar actualización usando el método público
                new android.os.Handler().postDelayed(() -> {
                    if (detalleFragment != null) {
                        detalleFragment.actualizarUI();
                    }
                }, 50);
            } else {
                // Si no existe el fragmento, intentar crearlo nuevamente
                crearFragmentoDetalle(entrenamiento);
            }

            // Actualizar la selección visual en la lista
            if (listaFragment != null) {
                listaFragment.setSeleccionActual(entrenamiento);
            }

            updateActionBarTitle();
        } else {
            // En portrait, reemplazar el fragment de lista
            System.out.println("MainActivity: Modo portrait, creando fragmento de detalle");

            mostrandoDetalle = true;
            updateActionBarTitle();

            detalleFragment = new DetalleEntrenamientoFragment();
            detalleFragment.setOnImagenCambiadaListener(this);

            // Asegurar que el entrenamiento se configure correctamente
            if (entrenamiento != null) {
                System.out.println("MainActivity: Configurando entrenamiento en portrait: " + entrenamiento.getNombre());
                detalleFragment.setEntrenamiento(entrenamiento);
            } else {
                System.out.println("MainActivity: ADVERTENCIA - entrenamiento es NULL en portrait");
            }

            FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
            ft.replace(R.id.fragment_lista, detalleFragment);
            ft.addToBackStack(null);
            ft.commit();

            // Forzar actualización después del commit
            new android.os.Handler().postDelayed(() -> {
                if (detalleFragment != null && entrenamiento != null) {
                    System.out.println("MainActivity: Forzando actualización en portrait");
                    detalleFragment.setEntrenamiento(entrenamiento);
                    detalleFragment.actualizarUI();
                }
            }, 100);
        }
    }

    /**
     * Método auxiliar para crear el fragmento de detalle cuando sea necesario
     */
    private void crearFragmentoDetalle(Entrenamiento entrenamiento) {
        try {
            FragmentManager fm = getSupportFragmentManager();
            detalleFragment = new DetalleEntrenamientoFragment();

            FragmentTransaction ft = fm.beginTransaction();
            ft.replace(R.id.fragment_detalle, detalleFragment);
            ft.commitNow();

            // Configurar después de crear
            detalleFragment.setOnImagenCambiadaListener(this);
            detalleFragment.setEntrenamiento(entrenamiento);

            // Forzar actualización
            new android.os.Handler().postDelayed(() -> {
                if (detalleFragment != null) {
                    detalleFragment.actualizarUI();
                }
            }, 100);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onImagenCambiada(Entrenamiento entrenamiento, String nuevaImagen) {
        // Actualizar el entrenamiento en el repository
        entrenamiento.setNombreImagen(nuevaImagen);
        repository.updateEntrenamiento(entrenamiento);

        // Recargar la lista desde el repository
        cargarEntrenamientos();

        if (listaFragment != null) {
            listaFragment.updateEntrenamientos(entrenamientos);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Botón volver pulsado
            onBackPressed();
            return true;
        } else if (item.getItemId() == R.id.action_add_entrenamiento) {
            mostrarDialogoNuevoEntrenamiento();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void mostrarDialogoNuevoEntrenamiento() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_nuevo_entrenamiento, null);

        EditText editNombre = dialogView.findViewById(R.id.editText_nombre);
        EditText editDescripcion = dialogView.findViewById(R.id.editText_descripcion);

        builder.setView(dialogView)
            .setTitle("Nuevo Entrenamiento")
            .setPositiveButton("Guardar", (dialog, which) -> {
                String nombre = editNombre.getText().toString().trim();
                String descripcion = editDescripcion.getText().toString().trim();

                if (!nombre.isEmpty() && !descripcion.isEmpty()) {
                    Entrenamiento nuevoEntrenamiento = new Entrenamiento(
                        0, nombre, descripcion, new IconosManager(MainActivity.this).getIconoDefault());
                    repository.addEntrenamiento(nuevoEntrenamiento);
                    cargarEntrenamientos();
                    updateFragments();
                }
            })
            .setNegativeButton(R.string.cancelar, null)
            .show();
    }


    @Override
    public void onBackPressed() {
        if (mostrandoDetalle && getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT) {
            // Volver a la lista en portrait
            mostrandoDetalle = false;
            updateActionBarTitle();
            super.onBackPressed();
        } else {
            super.onBackPressed();
        }
    }
}
