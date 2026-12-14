package com.freshmarket.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.freshmarket.app.R;
import com.freshmarket.app.model.ItemCarrito;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.CarritoViewHolder> {

    public interface OnCarritoActionListener {
        void onCambiarCantidad(ItemCarrito item, int nuevaCantidad);
        void onEliminarItem(ItemCarrito item);
    }

    private final List<ItemCarrito> items = new ArrayList<>();
    private final OnCarritoActionListener listener;

    public CarritoAdapter(OnCarritoActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<ItemCarrito> nuevosItems) {
        items.clear();
        if (nuevosItems != null) {
            items.addAll(nuevosItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CarritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto, parent, false);
        return new CarritoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CarritoViewHolder holder, int position) {
        ItemCarrito item = items.get(position);
        int cantidad = item.getCantidad();
        int stock = item.getStock();
        double subtotal = item.getPrecio() * cantidad;

        holder.tvNombre.setText(item.getNombre() != null ? item.getNombre() : "");
        holder.tvPrecio.setText(String.format(Locale.getDefault(), "%.2f €", subtotal));
        holder.tvStock.setText(String.format(Locale.getDefault(), "%.2f € / ud.", item.getPrecio()));
        holder.tvCantidad.setText(String.valueOf(cantidad));
        holder.ivProducto.setImageResource(android.R.drawable.ic_menu_gallery);

        holder.btnMenos.setOnClickListener(v -> {
            if (listener == null) return;
            if (cantidad > 1) {
                listener.onCambiarCantidad(item, cantidad - 1);
            } else {
                listener.onEliminarItem(item);
            }
        });

        holder.btnMas.setOnClickListener(v -> {
            if (listener == null) return;
            if (stock <= 0 || cantidad < stock) {
                listener.onCambiarCantidad(item, cantidad + 1);
            }
        });

        holder.btnAnadir.setText("Quitar");
        holder.btnAnadir.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEliminarItem(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CarritoViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivProducto;
        final TextView tvNombre;
        final TextView tvPrecio;
        final TextView tvStock;
        final Button btnMenos;
        final TextView tvCantidad;
        final Button btnMas;
        final Button btnAnadir;

        CarritoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProducto = itemView.findViewById(R.id.ivProducto);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvPrecio = itemView.findViewById(R.id.tvPrecio);
            tvStock = itemView.findViewById(R.id.tvStock);
            btnMenos = itemView.findViewById(R.id.btnMenos);
            tvCantidad = itemView.findViewById(R.id.tvCantidad);
            btnMas = itemView.findViewById(R.id.btnMas);
            btnAnadir = itemView.findViewById(R.id.btnAnadir);
            View btnFavorito = itemView.findViewById(R.id.btnFavorito);
            if (btnFavorito != null) {
                btnFavorito.setVisibility(View.GONE);
            }
        }
    }
}
