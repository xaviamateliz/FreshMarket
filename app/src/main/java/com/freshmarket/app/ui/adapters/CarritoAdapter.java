package com.freshmarket.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.freshmarket.app.R;
import com.freshmarket.app.model.ItemCarrito;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.VH> {

    public interface Listener {
        void onMas(ItemCarrito item);
        void onMenos(ItemCarrito item);
        void onEliminar(ItemCarrito item);
    }

    private final List<ItemCarrito> items = new ArrayList<>();
    private final Listener listener;

    public CarritoAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<ItemCarrito> nuevos) {
        items.clear();
        items.addAll(nuevos);
        notifyDataSetChanged();
    }

    public ItemCarrito getItem(int pos) { return items.get(pos); }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_carrito, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ItemCarrito it = items.get(position);
        h.tvNombre.setText(it.getNombre());
        h.tvPrecio.setText(String.format(Locale.getDefault(), "%.2f €", it.getPrecio()));
        h.tvCantidad.setText(String.valueOf(it.getCantidad()));
        h.tvSubtotal.setText(String.format(Locale.getDefault(), "%.2f €", it.getSubtotal()));
        Glide.with(h.img).load(it.getImagenUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(h.img);

        h.btnMas.setOnClickListener(v -> listener.onMas(it));
        h.btnMenos.setOnClickListener(v -> listener.onMenos(it));
        h.btnEliminar.setOnClickListener(v -> listener.onEliminar(it));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        TextView tvNombre, tvPrecio, tvCantidad, tvSubtotal;
        ImageButton btnMas, btnMenos, btnEliminar;

        VH(@NonNull View v) {
            super(v);
            img = v.findViewById(R.id.imgProducto);
            tvNombre = v.findViewById(R.id.tvNombre);
            tvPrecio = v.findViewById(R.id.tvPrecio);
            tvCantidad = v.findViewById(R.id.tvCantidad);
            tvSubtotal = v.findViewById(R.id.tvSubtotal);
            btnMas = v.findViewById(R.id.btnMas);
            btnMenos = v.findViewById(R.id.btnMenos);
            btnEliminar = v.findViewById(R.id.btnEliminar);
        }
    }
}