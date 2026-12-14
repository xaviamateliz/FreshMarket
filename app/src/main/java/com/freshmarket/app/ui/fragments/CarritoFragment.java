package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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
import com.freshmarket.app.ui.adapters.CarritoAdapter;

import java.util.List;
import java.util.Locale;

public class CarritoFragment extends Fragment {

    private RecyclerView rvCarrito;
    private TextView tvVacioCarrito;
    private TextView tvTotalCarrito;
    private View layoutResumenCarrito;
    private Button btnVaciarCarrito;
    private Button btnConfirmarPedido;

    private CarritoDao carritoDao;
    private CarritoAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_carrito, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        carritoDao = new CarritoDao(requireContext());

        rvCarrito = view.findViewById(R.id.rvCarrito);
        tvVacioCarrito = view.findViewById(R.id.tvVacioCarrito);
        tvTotalCarrito = view.findViewById(R.id.tvTotalCarrito);
        layoutResumenCarrito = view.findViewById(R.id.layoutResumenCarrito);
        btnVaciarCarrito = view.findViewById(R.id.btnVaciarCarrito);
        btnConfirmarPedido = view.findViewById(R.id.btnConfirmarPedido);

        rvCarrito.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CarritoAdapter(new CarritoAdapter.OnCarritoActionListener() {
            @Override
            public void onCambiarCantidad(ItemCarrito item, int nuevaCantidad) {
                carritoDao.actualizarCantidad(item.getProductoId(), nuevaCantidad);
                refrescarCarrito();
            }

            @Override
            public void onEliminarItem(ItemCarrito item) {
                carritoDao.eliminarItem(item.getProductoId());
                refrescarCarrito();
            }
        });
        rvCarrito.setAdapter(adapter);

        btnVaciarCarrito.setOnClickListener(v -> {
            carritoDao.vaciarCarrito();
            refrescarCarrito();
        });

        btnConfirmarPedido.setOnClickListener(v -> {
            carritoDao.vaciarCarrito();
            refrescarCarrito();
            Toast.makeText(requireContext(), "Pedido registrado", Toast.LENGTH_SHORT).show();
        });

        refrescarCarrito();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (carritoDao != null) {
            refrescarCarrito();
        }
    }

    private void refrescarCarrito() {
        List<ItemCarrito> items = carritoDao.obtenerTodos();
        adapter.setItems(items);

        double total = 0.0;
        for (ItemCarrito item : items) {
            total += item.getPrecio() * item.getCantidad();
        }

        tvTotalCarrito.setText(String.format(Locale.getDefault(), "Total: %.2f €", total));

        boolean vacio = items.isEmpty();
        rvCarrito.setVisibility(vacio ? View.GONE : View.VISIBLE);
        layoutResumenCarrito.setVisibility(vacio ? View.GONE : View.VISIBLE);
        tvVacioCarrito.setVisibility(vacio ? View.VISIBLE : View.GONE);

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).actualizarBadgeCarrito(carritoDao.contarUnidades());
        }
    }
}
