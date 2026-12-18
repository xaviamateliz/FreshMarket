package com.freshmarket.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.freshmarket.app.R;
import com.freshmarket.app.model.Pedido;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PedidoAdapter extends RecyclerView.Adapter<PedidoAdapter.PedidoViewHolder> {

    public interface OnPedidoClickListener {
        void onPedidoClick(Pedido pedido);
    }

    private final List<Pedido> pedidos = new ArrayList<>();
    private final OnPedidoClickListener listener;

    public PedidoAdapter(OnPedidoClickListener listener) {
        this.listener = listener;
    }

    public void setPedidos(List<Pedido> nuevosPedidos) {
        pedidos.clear();
        if (nuevosPedidos != null) {
            pedidos.addAll(nuevosPedidos);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PedidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pedido, parent, false);
        return new PedidoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PedidoViewHolder holder, int position) {
        Pedido pedido = pedidos.get(position);
        holder.tvPedidoId.setText("Pedido #" + pedido.getId());
        holder.tvFechaPedido.setText(pedido.getFecha() != null ? pedido.getFecha() : "");
        holder.tvClientePedido.setText(pedido.getNombreCliente() != null ? pedido.getNombreCliente() : "Cliente");
        int numArticulos = pedido.getNumArticulos();
        holder.tvNumArticulos.setText(numArticulos + (numArticulos == 1 ? " artículo" : " artículos"));
        holder.tvTotalPedido.setText(String.format(Locale.getDefault(), "%.2f €", pedido.getTotal()));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPedidoClick(pedido);
            }
        });
    }

    @Override
    public int getItemCount() {
        return pedidos.size();
    }

    static class PedidoViewHolder extends RecyclerView.ViewHolder {
        final TextView tvPedidoId;
        final TextView tvFechaPedido;
        final TextView tvClientePedido;
        final TextView tvNumArticulos;
        final TextView tvTotalPedido;

        PedidoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPedidoId = itemView.findViewById(R.id.tvPedidoId);
            tvFechaPedido = itemView.findViewById(R.id.tvFechaPedido);
            tvClientePedido = itemView.findViewById(R.id.tvClientePedido);
            tvNumArticulos = itemView.findViewById(R.id.tvNumArticulos);
            tvTotalPedido = itemView.findViewById(R.id.tvTotalPedido);
        }
    }
}
