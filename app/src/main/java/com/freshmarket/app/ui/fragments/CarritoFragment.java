package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.freshmarket.app.R;
import com.freshmarket.app.database.CarritoDao;
import com.freshmarket.app.model.ItemCarrito;
import com.freshmarket.app.network.ApiCallback;
import com.freshmarket.app.network.ApiClient;
import com.freshmarket.app.ui.adapters.CarritoAdapter;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

public class CarritoFragment extends Fragment implements CarritoAdapter.Listener {

    private static final double IVA = 0.10;
    /** Pendiente de confirmar con el profe: true = los precios ya llevan IVA incluido. */
    private static final boolean PRECIOS_CON_IVA = true;

    private CarritoDao dao;
    private CarritoAdapter adapter;
    private TextView tvVacio, tvBase, tvIva, tvTotal;
    private ProgressBar progress;
    private MaterialButton btnConfirmar;
    private List<ItemCarrito> itemsActuales;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_carrito, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        dao = new CarritoDao(requireContext());

        tvVacio = v.findViewById(R.id.tvVacio);
        tvBase = v.findViewById(R.id.tvBase);
        tvIva = v.findViewById(R.id.tvIva);
        tvTotal = v.findViewById(R.id.tvTotal);
        progress = v.findViewById(R.id.progress);
        btnConfirmar = v.findViewById(R.id.btnConfirmar);

        RecyclerView rv = v.findViewById(R.id.rvCarrito);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CarritoAdapter(this);
        rv.setAdapter(adapter);

        // Gesto swipe para eliminar
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView r, @NonNull RecyclerView.ViewHolder a,
                                  @NonNull RecyclerView.ViewHolder b) { return false; }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int dir) {
                onEliminar(adapter.getItem(vh.getAdapterPosition()));
            }
        }).attachToRecyclerView(rv);

        btnConfirmar.setOnClickListener(x -> onConfirmarPulsado());
    }

    /** Releer SQLite cada vez que se vuelve al fragment (p. ej. tras añadir desde el catálogo). */
    @Override
    public void onResume() {
        super.onResume();
        recargar();
    }

    private void recargar() {
        itemsActuales = dao.obtenerTodos();
        adapter.setItems(itemsActuales);
        boolean vacio = itemsActuales.isEmpty();
        tvVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
        btnConfirmar.setEnabled(!vacio);
        actualizarResumen();
    }

    private double calcularTotal() {
        double suma = 0;
        for (ItemCarrito i : itemsActuales) suma += i.getSubtotal();
        return PRECIOS_CON_IVA ? suma : suma * (1 + IVA);
    }

    private void actualizarResumen() {
        double total = calcularTotal();
        double base = total / (1 + IVA);
        double iva = total - base;
        tvBase.setText(String.format(Locale.getDefault(), "%.2f €", base));
        tvIva.setText(String.format(Locale.getDefault(), "%.2f €", iva));
        tvTotal.setText(String.format(Locale.getDefault(), "%.2f €", total));
    }

    // ---- CarritoAdapter.Listener ----
    @Override
    public void onMas(ItemCarrito item) {
        dao.actualizarCantidad(item.getProductoId(), item.getCantidad() + 1);
        recargar();
    }

    @Override
    public void onMenos(ItemCarrito item) {
        if (item.getCantidad() > 1) {
            dao.actualizarCantidad(item.getProductoId(), item.getCantidad() - 1);
            recargar();
        }
    }

    @Override
    public void onEliminar(ItemCarrito item) {
        dao.eliminar(item.getProductoId());
        recargar();
    }

    // ---- Confirmar pedido ----
    private void onConfirmarPulsado() {
        if (itemsActuales == null || itemsActuales.isEmpty()) {
            Toast.makeText(requireContext(), R.string.carrito_vacio_aviso, Toast.LENGTH_SHORT).show();
            return;
        }
        View form = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_confirmar_pedido, null);
        EditText etNombre = form.findViewById(R.id.etNombre);
        EditText etDireccion = form.findViewById(R.id.etDireccion);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(R.string.confirmar_titulo)
                .setView(form)
                .setPositiveButton(R.string.confirmar_enviar, null)   // se sobrescribe abajo
                .setNegativeButton(android.R.string.cancel, null)
                .create();
        dialog.show();
        // Sobrescribimos el click para que no se cierre si faltan datos
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b -> {
            String nombre = etNombre.getText().toString().trim();
            String direccion = etDireccion.getText().toString().trim();
            if (nombre.isEmpty()) { etNombre.setError(getString(R.string.campo_obligatorio)); return; }
            if (direccion.isEmpty()) { etDireccion.setError(getString(R.string.campo_obligatorio)); return; }
            dialog.dismiss();
            enviarPedido(nombre, direccion);
        });
    }

    private void enviarPedido(String nombre, String direccion) {
        setCargando(true);
        double total = Math.round(calcularTotal() * 100.0) / 100.0;

        // Contrato con A: ApiClient.crearPedido(cliente, direccion, total, lineas, callback)
        // El callback debe llegar en el hilo principal (lo gestiona ApiClient con Handler).
        new ApiClient().crearPedido(nombre, direccion, total, itemsActuales, new ApiCallback<Integer>() {
            @Override
            public void onExito(Integer pedidoId) {
                if (!isAdded()) return;
                setCargando(false);
                dao.vaciar();
                recargar();
                new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.pedido_ok_titulo)
                        .setMessage(getString(R.string.pedido_ok_mensaje, pedidoId))
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
            }

            @Override
            public void onError(String mensaje) {
                if (!isAdded()) return;
                setCargando(false);   // el carrito NO se vacía si falla
                Toast.makeText(requireContext(),
                        getString(R.string.pedido_error, mensaje), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setCargando(boolean cargando) {
        progress.setVisibility(cargando ? View.VISIBLE : View.GONE);
        btnConfirmar.setEnabled(!cargando);
    }
}