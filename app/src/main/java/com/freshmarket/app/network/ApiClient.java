package com.freshmarket.app.network;

import android.os.Handler;
import android.os.Looper;

import com.freshmarket.app.model.Pedido;
import com.freshmarket.app.model.Producto;

import java.util.ArrayList;
import java.util.List;

public class ApiClient {

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final List<Pedido> PEDIDOS_MOCK = new ArrayList<>();

    static {
        PEDIDOS_MOCK.add(new Pedido(101, "12/12/2026", "Saúl Martín", 3, 8.45));
        PEDIDOS_MOCK.add(new Pedido(102, "14/12/2026", "Saúl Martín", 5, 14.20));
    }

    private ApiClient() {
    }

    public static void obtenerProductos(ApiCallback<List<Producto>> callback) {
        MAIN_HANDLER.post(() -> {
            if (callback == null) return;
            List<Producto> lista = new ArrayList<>();
            lista.add(new Producto(1, "Manzanas Golden", "Frutas", 1.85, 20, "", false));
            lista.add(new Producto(2, "Plátano de Canarias", "Frutas", 2.10, 15, "", true));
            lista.add(new Producto(3, "Tomate Rama", "Verduras", 2.40, 18, "", false));
            lista.add(new Producto(4, "Lechuga Romana", "Verduras", 1.15, 12, "", false));
            lista.add(new Producto(5, "Leche Entera 1L", "Lácteos", 1.05, 30, "", false));
            lista.add(new Producto(6, "Yogur Natural Pack 4", "Lácteos", 1.60, 10, "", false));
            callback.onSuccess(lista);
        });
    }

    public static void obtenerHistorial(ApiCallback<List<Pedido>> callback) {
        MAIN_HANDLER.post(() -> {
            if (callback != null) {
                callback.onSuccess(new ArrayList<>(PEDIDOS_MOCK));
            }
        });
    }
}
