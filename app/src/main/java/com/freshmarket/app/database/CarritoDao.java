package com.freshmarket.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.freshmarket.app.model.ItemCarrito;

import java.util.ArrayList;
import java.util.List;

public class CarritoDao extends SQLiteOpenHelper {

    private static final String DB_NAME = "freshmarket.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE_CARRITO = "carrito";

    private static final String COL_ID = "producto_id";
    private static final String COL_NOMBRE = "nombre";
    private static final String COL_PRECIO = "precio";
    private static final String COL_CANTIDAD = "cantidad";
    private static final String COL_IMAGEN_URL = "imagen_url";
    private static final String COL_STOCK = "stock";

    public CarritoDao(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_CARRITO + " ("
                + COL_ID + " INTEGER PRIMARY KEY, "
                + COL_NOMBRE + " TEXT, "
                + COL_PRECIO + " REAL, "
                + COL_CANTIDAD + " INTEGER, "
                + COL_IMAGEN_URL + " TEXT, "
                + COL_STOCK + " INTEGER)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CARRITO);
        onCreate(db);
    }

    public void insertarOSumar(ItemCarrito item) {
        if (item == null) return;
        SQLiteDatabase db = getWritableDatabase();

        Cursor cursor = db.query(
                TABLE_CARRITO,
                new String[]{COL_CANTIDAD, COL_STOCK},
                COL_ID + " = ?",
                new String[]{String.valueOf(item.getProductoId())},
                null,
                null,
                null
        );

        if (cursor.moveToFirst()) {
            int cantidadActual = cursor.getInt(0);
            int stockMax = cursor.getInt(1);
            int nuevaCantidad = cantidadActual + item.getCantidad();
            if (stockMax > 0 && nuevaCantidad > stockMax) {
                nuevaCantidad = stockMax;
            }
            ContentValues values = new ContentValues();
            values.put(COL_CANTIDAD, nuevaCantidad);
            db.update(TABLE_CARRITO, values, COL_ID + " = ?",
                    new String[]{String.valueOf(item.getProductoId())});
        } else {
            int cantidadInicial = item.getCantidad();
            if (item.getStock() > 0 && cantidadInicial > item.getStock()) {
                cantidadInicial = item.getStock();
            }
            ContentValues values = new ContentValues();
            values.put(COL_ID, item.getProductoId());
            values.put(COL_NOMBRE, item.getNombre());
            values.put(COL_PRECIO, item.getPrecio());
            values.put(COL_CANTIDAD, cantidadInicial);
            values.put(COL_IMAGEN_URL, item.getImagenUrl());
            values.put(COL_STOCK, item.getStock());
            db.insert(TABLE_CARRITO, null, values);
        }

        cursor.close();
    }

    public List<ItemCarrito> obtenerTodos() {
        List<ItemCarrito> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_CARRITO,
                null,
                null,
                null,
                null,
                null,
                null
        );

        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
            String nombre = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE));
            double precio = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PRECIO));
            int cantidad = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CANTIDAD));
            String imagenUrl = cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGEN_URL));
            int stock = cursor.getInt(cursor.getColumnIndexOrThrow(COL_STOCK));

            lista.add(new ItemCarrito(id, nombre, precio, cantidad, imagenUrl, stock));
        }

        cursor.close();
        return lista;
    }

    public void actualizarCantidad(int productoId, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            eliminarItem(productoId);
            return;
        }
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CANTIDAD, nuevaCantidad);
        db.update(TABLE_CARRITO, values, COL_ID + " = ?",
                new String[]{String.valueOf(productoId)});
    }

    public void eliminarItem(int productoId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_CARRITO, COL_ID + " = ?",
                new String[]{String.valueOf(productoId)});
    }

    public int contarUnidades() {
        int total = 0;
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COALESCE(SUM(" + COL_CANTIDAD + "), 0) FROM " + TABLE_CARRITO, null);
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    public void vaciarCarrito() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_CARRITO, null, null);
    }
}
