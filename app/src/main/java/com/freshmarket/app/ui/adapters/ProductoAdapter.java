package com.freshmarket.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.freshmarket.app.R;
import com.freshmarket.app.model.Producto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    public interface OnProductoActionListener {
        void onAnadirClick(Producto producto, int cantidad);
        void onFavoritoClick(Producto producto);
    }

    private final List<Producto> productos = new ArrayList<>();
    private final Map<Integer, Integer> cantidadesPorId = new HashMap<>();
    private final OnProductoActionListener listener;

    public ProductoAdapter(OnProductoActionListener listener) {
        this.listener = listener;
    }

    public void setProductos(List<Producto> nuevosProductos) {
        productos.clear();
        cantidadesPorId.clear();
        if (nuevosProductos != null) {
            productos.addAll(nuevosProductos);
            for (Producto p : nuevosProductos) {
                cantidadesPorId.put(p.getId(), 1);
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = productos.get(position);
        int id = producto.getId();
        int stock = producto.getStock();

        int cantidadActual = cantidadesPorId.containsKey(id) ? cantidadesPorId.get(id) : 1;
        if (stock > 0 && cantidadActual > stock) {
            cantidadActual = stock;
            cantidadesPorId.put(id, cantidadActual);
        }

        holder.tvNombre.setText(producto.getNombre() != null ? producto.getNombre() : "");
        holder.tvPrecio.setText(String.format(Locale.getDefault(), "%.2f €", producto.getPrecio()));
        holder.tvStock.setText("Stock: " + stock);
        holder.tvCantidad.setText(String.valueOf(cantidadActual));

        holder.btnFavorito.setImageResource(
                producto.isFavorito()
                        ? android.R.drawable.btn_star_big_on
                        : android.R.drawable.btn_star_big_off
        );

        // Carga de la imagen remota con Glide (antes se ponía siempre el icono genérico)
        Glide.with(holder.ivProducto)
                .load(producto.getImagenUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(holder.ivProducto);

        boolean hayStock = stock > 0;
        holder.btnMas.setEnabled(hayStock);
        holder.btnMenos.setEnabled(hayStock);
        holder.btnAnadir.setEnabled(hayStock);

        holder.btnMenos.setOnClickListener(v -> {
            int actual = cantidadesPorId.containsKey(id) ? cantidadesPorId.get(id) : 1;
            if (actual > 1) {
                actual--;
                cantidadesPorId.put(id, actual);
                holder.tvCantidad.setText(String.valueOf(actual));
            }
        });

        holder.btnMas.setOnClickListener(v -> {
            int actual = cantidadesPorId.containsKey(id) ? cantidadesPorId.get(id) : 1;
            int max = producto.getStock();
            if (max > 0 && actual < max) {
                actual++;
                cantidadesPorId.put(id, actual);
                holder.tvCantidad.setText(String.valueOf(actual));
            }
        });

        holder.btnAnadir.setOnClickListener(v -> {
            int cantidadAEnviar = cantidadesPorId.containsKey(id) ? cantidadesPorId.get(id) : 1;
            if (listener != null && producto.getStock() > 0) {
                listener.onAnadirClick(producto, cantidadAEnviar);
            }
        });

        holder.btnFavorito.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFavoritoClick(producto);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivProducto;
        final TextView tvNombre;
        final ImageButton btnFavorito;
        final TextView tvPrecio;
        final TextView tvStock;
        final Button btnMenos;
        final TextView tvCantidad;
        final Button btnMas;
        final Button btnAnadir;

        ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProducto = itemView.findViewById(R.id.ivProducto);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            btnFavorito = itemView.findViewById(R.id.btnFavorito);
            tvPrecio = itemView.findViewById(R.id.tvPrecio);
            tvStock = itemView.findViewById(R.id.tvStock);
            btnMenos = itemView.findViewById(R.id.btnMenos);
            tvCantidad = itemView.findViewById(R.id.tvCantidad);
            btnMas = itemView.findViewById(R.id.btnMas);
            btnAnadir = itemView.findViewById(R.id.btnAnadir);
        }
    }
}