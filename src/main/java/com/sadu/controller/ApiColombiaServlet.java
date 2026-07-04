package com.sadu.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Servlet que consume la API pública de Colombia para obtener departamentos.
 *
 * Endpoint: https://api-colombia.com/api/v1/Department
 *
 * Métodos soportados:
 *   GET  → carga y muestra los departamentos (llamado desde enlace o botón)
 *   POST → delega al GET (permite formularios con method="post")
 */
@WebServlet(name = "ApiColombiaServlet", urlPatterns = {"/ApiColombiaServlet"})
public class ApiColombiaServlet extends HttpServlet {

    /**
     * Método GET: consulta la API Colombia y envía los departamentos al JSP.
     * Contiene toda la lógica principal del servlet.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Validar sesión activa — si no hay sesión, redirigir al login
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("nombreUsuario") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        List<String[]> departamentos = new ArrayList<>();

        try {
            // 2. Configurar conexión HTTP a la API Colombia
            URL url = new URL("https://api-colombia.com/api/v1/Department");
            HttpURLConnection conexion = (HttpURLConnection) url.openConnection();
            conexion.setRequestMethod("GET");
            conexion.setRequestProperty("Accept", "application/json");
            conexion.setConnectTimeout(5000);
            conexion.setReadTimeout(5000);

            int codigoRespuesta = conexion.getResponseCode();

            if (codigoRespuesta == 200) {

                // 3. Leer la respuesta como texto JSON
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conexion.getInputStream(), "UTF-8")
                );
                StringBuilder resultado = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    resultado.append(linea);
                }
                reader.close();

                // 4. Parsear el JSON como arreglo de objetos
                JSONArray jsonArray = new JSONArray(resultado.toString());

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject dep = jsonArray.getJSONObject(i);

                    String id          = dep.optString("id", "");
                    String nombre      = dep.optString("name", "");
                    String descripcion = dep.optString("description", "");

                    // CORRECCIÓN: cityCapital es un objeto anidado, no un string
                    String capital = "";
                    if (!dep.isNull("cityCapital")) {
                        JSONObject capitalObj = dep.optJSONObject("cityCapital");
                        if (capitalObj != null) {
                            capital = capitalObj.optString("name", "");
                        }
                    }

                    // CORRECCIÓN: population es entero, no string
                    String poblacion = String.valueOf(dep.optInt("population", 0));

                    departamentos.add(new String[]{id, nombre, descripcion, capital, poblacion});
                }

                request.setAttribute("departamentos", departamentos);

            } else {
                request.setAttribute("mensajeError",
                        "Error al consultar la API Colombia. Código HTTP: " + codigoRespuesta);
            }

        } catch (Exception e) {
            request.setAttribute("mensajeError",
                    "Error al consumir API Colombia: " + e.getMessage());
        }

        // 5. Redirigir al JSP con los resultados
        request.getRequestDispatcher("/consultaApiColombia.jsp").forward(request, response);
    }

    /**
     * Método POST: delega al método GET.
     * Permite que formularios con method="post" también usen este servlet.
     * Cumple el requisito de soportar ambos métodos HTTP.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Servlet para consultar departamentos desde API Colombia";
    }
}