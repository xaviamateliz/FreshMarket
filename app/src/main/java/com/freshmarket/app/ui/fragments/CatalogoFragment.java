package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.freshmarket.app.MainActivity;
import com.freshmarket.app.R;
import com.freshmarket.app.database.CarritoDao;
import com.freshmarket.app.model.ItemCarrito;
import com.freshmarket.app.model.Producto;
import com.freshmarket.app.network.ApiCallback;
import com.freshmarket.app.network.ApiClient;
import com.freshmarket.app.ui.adapters.ProductoAdapter;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class CatalogoFragment extends Fragment {

    private static final String CATEGORIA_TODAS = "Todas";

    private EditText etBuscar;
    private Spinner spCategoria;
    private RecyclerView rvProductos;
    private ProgressBar progressCatalogo;
    private TextView tvVacioCatalogo;

    private ProductoAdapter adapter;
    private final List<Producto> todosLosProductos = new ArrayList<>();
    private String categoriaSeleccionada = CATEGORIA_TODAS;
    private String textoBusqueda = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_catalogo, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etBuscar = view.findViewById(R.id.etBuscar);
        spCategoria = view.findViewById(R.id.spCategoria);
        rvProductos = view.findViewById(R.id.rvProductos);
        progressCatalogo = view.findViewById(R.id.progressCatalogo);
        tvVacioCatalogo = view.findViewById(R.id.tvVacioCatalogo);

        rvProductos.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ProductoAdapter(new ProductoAdapter.OnProductoActionListener() {
            @Override
            public void onAnadirClick(Producto producto, int cantidad) {
                anadirAlCarrito(producto, cantidad);
            }

            @Override
            public void onFavoritoClick(Producto producto) {
                producto.setFavorito(!producto.isFavorito());
                adapter.notifyDataSetChanged();
            }
        });
        rvProductos.setAdapter(adapter);

        configurarBuscador();
        configurarSpinnerCategorias(new ArrayList<>());
        cargarProductos();
    }

    private void configurarBuscador() {
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                textoBusqueda = s != null ? s.toString().trim().toLowerCase(Locale.getDefault()) : "";
                aplicarFiltros();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void configurarSpinnerCategorias(List<Producto> productos) {
        Set<String> categorias = new LinkedHashSet<>();
        categorias.add(CATEGORIA_TODAS);
        for (Producto p : productos) {
            if (p.getCategoria() != null && !p.getCategoria().trim().isEmpty()) {
                categorias.add(p.getCategoria().trim());
            }
        }

        List<String> listaCategorias = new ArrayList<>(categorias);
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                listaCategorias
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoria.setAdapter(spinnerAdapter);

        spCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                categoriaSeleccionada = listaCategorias.get(position);
                aplicarFiltros();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void cargarProductos() {
        progressCatalogo.setVisibility(View.VISIBLE);
        tvVacioCatalogo.setVisibility(View.GONE);
        rvProductos.setVisibility(View.GONE);

        ApiClient.obtenerProductos(new ApiCallback<List<Producto>>() {
            @Override
            public void onSuccess(List<Producto> data) {
                if (!isAdded()) return;
                progressCatalogo.setVisibility(View.GONE);
                todosLosProductos.clear();
                if (data != null) {
                    todosLosProductos.addAll(data);
                }
                configurarSpinnerCategorias(todosLosProductos);
                aplicarFiltros();
            }

            @Override
            public void onError(String mensaje) {
                if (!isAdded()) return;
                progressCatalogo.setVisibility(View.GONE);
                rvProductos.setVisibility(View.GONE);
                tvVacioCatalogo.setText(mensaje != null && !mensaje.isEmpty()
                        ? mensaje
                        : "No se han podido cargar los productos");
                tvVacioCatalogo.setVisibility(View.VISIBLE);
            }
        });
    }

    private void aplicarFiltros() {
        List<Producto> filtrados = new ArrayList<>();
        for (Producto p : todosLosProductos) {
            boolean coincideCategoria = CATEGORIA_TODAS.equals(categoriaSeleccionada)
                    || (p.getCategoria() != null && p.getCategoria().equalsIgnoreCase(categoriaSeleccionada));

            String nombre = p.getNombre() != null ? p.getNombre().toLowerCase(Locale.getDefault()) : "";
            boolean coincideTexto = textoBusqueda.isEmpty() || nombre.contains(textoBusqueda);

            if (coincideCategoria && coincideTexto) {
                filtrados.add(p);
            }
        }

        adapter.setProductos(filtrados);
        boolean hayResultados = !filtrados.isEmpty();
        rvProductos.setVisibility(hayResultados ? View.VISIBLE : View.GONE);
        tvVacioCatalogo.setVisibility(hayResultados ? View.GONE : View.VISIBLE);
        if (!hayResultados) {
            tvVacioCatalogo.setText("No hay productos");
        }
    }

    private void anadirAlCarrito(Producto producto, int cantidad) {
        CarritoDao dao = new CarritoDao(requireContext());
        ItemCarrito item = new ItemCarrito(
                producto.getId(),
                producto.getNombre(),
                producto.getPrecio(),
                cantidad,
                producto.getImagenUrl(),
                producto.getStock()
        );
        dao.insertarOSumar(item);

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).actualizarBadgeCarrito(dao.contarUnidades());
        }

        Toast.makeText(
                requireContext(),
                "Añadido: " + producto.getNombre() + " (x" + cantidad + ")",
                Toast.LENGTH_SHORT
        ).show();
    }
}
