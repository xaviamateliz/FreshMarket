package com.freshmarket.app.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class FreshMarketDbHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "freshmarket_local.db";
    public static final int DB_VERSION = 1;

    public static final String T_CARRITO = "carrito_local";
    public static final String T_FAVORITOS = "favoritos_local";

    public FreshMarketDbHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_CARRITO + " ("
                + "id_local INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "producto_id INTEGER UNIQUE NOT NULL, "
                + "nombre TEXT NOT NULL, "
                + "precio REAL NOT NULL, "
                + "cantidad INTEGER NOT NULL, "
                + "imagen_url TEXT)");
        // Opcional (Fragment 4). Se crea ya para no tener que migrar después.
        db.execSQL("CREATE TABLE " + T_FAVORITOS + " ("
                + "producto_id INTEGER PRIMARY KEY, "
                + "nombre TEXT NOT NULL, "
                + "precio REAL NOT NULL, "
                + "categoria TEXT, "
                + "imagen_url TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + T_CARRITO);
        db.execSQL("DROP TABLE IF EXISTS " + T_FAVORITOS);
        onCreate(db);
    }
}