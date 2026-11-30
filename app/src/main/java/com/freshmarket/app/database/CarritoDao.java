package com.freshmarket.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.freshmarket.app.model.ItemCarrito;

import java.util.ArrayList;
import java.util.List;

public class CarritoDao {

    private final FreshMarketDbHelper helper;

    public CarritoDao(Context context) {
        this.helper = new FreshMarketDbHelper(context);
    }

    /** INSERT, o suma la cantidad si el producto ya está en el carrito. */
    public void insertarOSumar(ItemCarrito item) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues cv = new ContentValues();
            try (Cursor c = db.query(FreshMarketDbHelper.T_CARRITO, new String[]{"cantidad"},
                    "producto_id = ?", new String[]{String.valueOf(item.getProductoId())},
                    null, null, null)) {
                if (c.moveToFirst()) {
                    cv.put("cantidad", c.getInt(0) + item.getCantidad());
                    db.update(FreshMarketDbHelper.T_CARRITO, cv,
                            "producto_id = ?", new String[]{String.valueOf(item.getProductoId())});
                } else {
                    cv.put("producto_id", item.getProductoId());
                    cv.put("nombre", item.getNombre());
                    cv.put("precio", item.getPrecio());
                    cv.put("cantidad", item.getCantidad());
                    cv.put("imagen_url", item.getImagenUrl());
                    db.insert(FreshMarketDbHelper.T_CARRITO, null, cv);
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** SELECT * para pintar el carrito. */
    public List<ItemCarrito> obtenerTodos() {
        List<ItemCarrito> lista = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.query(FreshMarketDbHelper.T_CARRITO, null, null, null,
                null, null, "id_local ASC")) {
            while (c.moveToNext()) {
                lista.add(new ItemCarrito(
                        c.getInt(c.getColumnIndexOrThrow("producto_id")),
                        c.getString(c.getColumnIndexOrThrow("nombre")),
                        c.getDouble(c.getColumnIndexOrThrow("precio")),
                        c.getInt(c.getColumnIndexOrThrow("cantidad")),
                        c.getString(c.getColumnIndexOrThrow("imagen_url"))));
            }
        }
        return lista;
    }

    /** UPDATE cantidad. */
    public void actualizarCantidad(int productoId, int cantidad) {
        ContentValues cv = new ContentValues();
        cv.put("cantidad", cantidad);
        helper.getWritableDatabase().update(FreshMarketDbHelper.T_CARRITO, cv,
                "producto_id = ?", new String[]{String.valueOf(productoId)});
    }

    /** DELETE por ítem. */
    public void eliminar(int productoId) {
        helper.getWritableDatabase().delete(FreshMarketDbHelper.T_CARRITO,
                "producto_id = ?", new String[]{String.valueOf(productoId)});
    }

    /** DELETE global tras confirmar pedido. */
    public void vaciar() {
        helper.getWritableDatabase().delete(FreshMarketDbHelper.T_CARRITO, null, null);
    }

    /** Suma de unidades (para el badge del menú). */
    public int contarUnidades() {
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(cantidad), 0) FROM " + FreshMarketDbHelper.T_CARRITO, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }
}