package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.freshmarket.app.R;
import com.freshmarket.app.model.Pedido;
import com.freshmarket.app.network.ApiCallback;
import com.freshmarket.app.network.ApiClient;
import com.freshmarket.app.ui.adapters.PedidoAdapter;

import java.util.List;

public class PedidosFragment extends Fragment {

    private RecyclerView rvPedidos;
    private ProgressBar progressPedidos;
    private TextView tvVacioPedidos;
    private PedidoAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pedidos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvPedidos = view.findViewById(R.id.rvPedidos);
        progressPedidos = view.findViewById(R.id.progressPedidos);
        tvVacioPedidos = view.findViewById(R.id.tvVacioPedidos);

        rvPedidos.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new PedidoAdapter(pedido -> {
            // Aquí se podrá abrir DetallePedidoDialog cuando esté listo
        });
        rvPedidos.setAdapter(adapter);

        cargarPedidos();
    }

    private void cargarPedidos() {
        progressPedidos.setVisibility(View.VISIBLE);
        tvVacioPedidos.setVisibility(View.GONE);
        rvPedidos.setVisibility(View.GONE);

        ApiClient.obtenerHistorial(new ApiCallback<List<Pedido>>() {
            @Override
            public void onSuccess(List<Pedido> data) {
                if (!isAdded()) return;
                progressPedidos.setVisibility(View.GONE);

                if (data == null || data.isEmpty()) {
                    rvPedidos.setVisibility(View.GONE);
                    tvVacioPedidos.setText("Todavía no hay pedidos");
                    tvVacioPedidos.setVisibility(View.VISIBLE);
                } else {
                    adapter.setPedidos(data);
                    tvVacioPedidos.setVisibility(View.GONE);
                    rvPedidos.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onError(String mensaje) {
                if (!isAdded()) return;
                progressPedidos.setVisibility(View.GONE);
                rvPedidos.setVisibility(View.GONE);
                tvVacioPedidos.setText(mensaje != null && !mensaje.isEmpty()
                        ? mensaje
                        : "No se han podido cargar los pedidos");
                tvVacioPedidos.setVisibility(View.VISIBLE);
            }
        });
    }
}
