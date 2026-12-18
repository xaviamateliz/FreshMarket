package com.freshmarket.app.network;

import android.os.Handler;
import android.os.Looper;

import com.freshmarket.app.model.ItemCarrito;
import com.freshmarket.app.model.Pedido;
import com.freshmarket.app.model.Producto;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiClient {

    private static final String BASE_URL = "http://10.0.2.2/freshmarket_api/";
    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private ApiClient() {
    }

    public static void obtenerProductos(ApiCallback<List<Producto>> callback) {
        EXECUTOR.execute(() -> {
            try {
                String jsonStr = hacerGet(BASE_URL + "productos.php");
                JSONArray array = extraerArray(jsonStr, "productos");
                List<Producto> lista = new ArrayList<>();

                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    int id = obj.optInt("id", 0);
                    String nombre = obj.optString("nombre", "");
                    String categoria = obj.optString("categoria", "");
                    double precio = obj.optDouble("precio", 0.0);
                    int stock = obj.optInt("stock", 0);
                    String imagenUrl = obj.optString("imagen_url", obj.optString("imagen", ""));
                    boolean favorito = obj.optInt("favorito", 0) == 1 || obj.optBoolean("favorito", false);

                    if (imagenUrl != null && !imagenUrl.isEmpty() && !imagenUrl.startsWith("http")) {
                        imagenUrl = BASE_URL + imagenUrl.replaceFirst("^/+", "");
                    }

                    lista.add(new Producto(id, nombre, categoria, precio, stock, imagenUrl, favorito));
                }

                MAIN_HANDLER.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(lista);
                    }
                });
            } catch (Exception e) {
                String msg = e.getMessage() != null && !e.getMessage().isEmpty()
                        ? e.getMessage()
                        : "Error al cargar productos";
                MAIN_HANDLER.post(() -> {
                    if (callback != null) {
                        callback.onError(msg);
                    }
                });
            }
        });
    }

    public static void obtenerHistorial(ApiCallback<List<Pedido>> callback) {
        EXECUTOR.execute(() -> {
            try {
                String jsonStr = hacerGet(BASE_URL + "historial_pedidos.php");
                JSONArray array = extraerArray(jsonStr, "pedidos");
                List<Pedido> lista = new ArrayList<>();

                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    int id = obj.optInt("id", 0);
                    String fecha = obj.optString("fecha", "");
                    String nombreCliente = obj.optString("nombre_cliente", obj.optString("cliente", "Cliente"));
                    int numArticulos = obj.optInt("num_articulos", obj.optInt("total_articulos", 0));
                    double total = obj.optDouble("total", 0.0);

                    lista.add(new Pedido(id, fecha, nombreCliente, numArticulos, total));
                }

                MAIN_HANDLER.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(lista);
                    }
                });
            } catch (Exception e) {
                String msg = e.getMessage() != null && !e.getMessage().isEmpty()
                        ? e.getMessage()
                        : "Error al cargar historial de pedidos";
                MAIN_HANDLER.post(() -> {
                    if (callback != null) {
                        callback.onError(msg);
                    }
                });
            }
        });
    }

    /**
     * NUEVO: envía el pedido al servidor (crear_pedido.php) en segundo plano.
     * Entradas: nombre del cliente, dirección, lista de ítems del carrito y callback.
     * Salida: por el callback (en el hilo principal), onSuccess con el id del pedido creado,
     * u onError con el mensaje de error (por ejemplo, stock insuficiente).
     * El total no se envía porque lo calcula el servidor con sus precios.
     */
    public static void crearPedido(String cliente, String direccion, List<ItemCarrito> items,
                                   ApiCallback<Integer> callback) {
        EXECUTOR.execute(() -> {
            try {
                // Construimos el JSON que espera crear_pedido.php
                JSONArray lineas = new JSONArray();
                for (ItemCarrito item : items) {
                    JSONObject linea = new JSONObject();
                    linea.put("producto_id", item.getProductoId());
                    linea.put("cantidad", item.getCantidad());
                    lineas.put(linea);
                }
                JSONObject cuerpo = new JSONObject();
                cuerpo.put("cliente_nombre", cliente);
                cuerpo.put("direccion", direccion);
                cuerpo.put("lineas", lineas);

                String respuesta = hacerPost(BASE_URL + "crear_pedido.php", cuerpo.toString());
                int pedidoId = new JSONObject(respuesta).optInt("pedido_id", 0);

                MAIN_HANDLER.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(pedidoId);
                    }
                });
            } catch (Exception e) {
                String msg = e.getMessage() != null && !e.getMessage().isEmpty()
                        ? e.getMessage()
                        : "Error al crear el pedido";
                MAIN_HANDLER.post(() -> {
                    if (callback != null) {
                        callback.onError(msg);
                    }
                });
            }
        });
    }

    private static String hacerGet(String urlCompleta) throws Exception {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlCompleta);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setRequestProperty("Accept", "application/json");

            int code = conn.getResponseCode();
            InputStream is = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
            if (is == null) {
                throw new Exception("Respuesta HTTP " + code);
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String linea;
            while ((linea = reader.readLine()) != null) {
                sb.append(linea);
            }
            reader.close();

            if (code < 200 || code >= 300) {
                throw new Exception("Error HTTP " + code);
            }
            return sb.toString();
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    /**
     * NUEVO: hace una petición POST con un cuerpo JSON.
     * Entradas: url completa y el JSON a enviar (String).
     * Salida: el cuerpo de la respuesta (String) si el código HTTP es 2xx.
     * Si el servidor responde con error lanza una Exception con el mensaje del servidor.
     */
    private static String hacerPost(String urlCompleta, String cuerpoJson) throws Exception {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlCompleta);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("Accept", "application/json");

            OutputStream os = conn.getOutputStream();
            os.write(cuerpoJson.getBytes(StandardCharsets.UTF_8));
            os.close();

            int code = conn.getResponseCode();
            InputStream is = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
            if (is == null) {
                throw new Exception("Respuesta HTTP " + code);
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String linea;
            while ((linea = reader.readLine()) != null) {
                sb.append(linea);
            }
            reader.close();

            if (code < 200 || code >= 300) {
                throw new Exception(extraerMensajeError(sb.toString(), code));
            }
            return sb.toString();
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    /**
     * NUEVO: saca el mensaje de error del JSON que devuelve el servidor.
     * Entradas: cuerpo de la respuesta (String) y código HTTP (int).
     * Salida: el mensaje del servidor, o "Error HTTP <código>" si no se puede leer.
     */
    private static String extraerMensajeError(String cuerpo, int code) {
        try {
            JSONObject obj = new JSONObject(cuerpo);
            String[] claves = {"error", "mensaje", "message"};
            for (String clave : claves) {
                String valor = obj.optString(clave, "");
                if (!valor.isEmpty()) {
                    return valor;
                }
            }
        } catch (Exception ignorada) {
            // si no es JSON válido usamos el mensaje genérico
        }
        return "Error HTTP " + code;
    }

    private static JSONArray extraerArray(String jsonStr, String claveObjeto) throws Exception {
        String limpio = jsonStr != null ? jsonStr.trim() : "";
        if (limpio.startsWith("[")) {
            return new JSONArray(limpio);
        }
        JSONObject root = new JSONObject(limpio);
        if (root.has(claveObjeto) && root.get(claveObjeto) instanceof JSONArray) {
            return root.getJSONArray(claveObjeto);
        }
        if (root.has("data") && root.get("data") instanceof JSONArray) {
            return root.getJSONArray("data");
        }
        return new JSONArray();
    }
}