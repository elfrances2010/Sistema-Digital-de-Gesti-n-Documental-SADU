<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="javax.servlet.http.HttpSession"%>

<%
    HttpSession sesion = request.getSession(false);
    if (sesion == null || sesion.getAttribute("nombreUsuario") == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    String mensajeError  = (String) request.getAttribute("mensajeError");
    String idConsultado  = (String) request.getAttribute("idConsultado");
    List<String[]> municipios = (List<String[]>) request.getAttribute("municipios");
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Municipios por Departamento - SADU</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

    <style>
        body {
            margin: 0;
            background-color: #f4f6f9;
            font-family: Arial, sans-serif;
        }

        .content {
            margin-left: 250px;
            padding: 30px;
        }

        .contenedor {
            max-width: 1100px;
            background: white;
            padding: 30px;
            border-radius: 12px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
        }

        h1 {
            color: #1b4332;
            margin-bottom: 5px;
            font-size: 1.6rem;
        }

        .subtitulo {
            color: #555;
            margin-bottom: 20px;
            font-size: 14px;
        }

        .form-busqueda {
            display: flex;
            gap: 10px;
            align-items: flex-end;
            margin-bottom: 20px;
            flex-wrap: wrap;
        }

        .form-busqueda input {
            width: 200px;
            padding: 10px 14px;
            border: 1px solid #ccc;
            border-radius: 8px;
            font-size: 15px;
            outline: none;
        }

        .form-busqueda input:focus {
            border-color: #2d6a4f;
            box-shadow: 0 0 5px rgba(45, 106, 79, 0.3);
        }

        .btn-buscar {
            padding: 10px 20px;
            background-color: #2d6a4f;
            color: white;
            border: none;
            border-radius: 8px;
            font-size: 15px;
            cursor: pointer;
            text-decoration: none;
        }

        .btn-buscar:hover { background-color: #1b4332; color: white; }

        .btn-volver {
            padding: 10px 20px;
            background-color: #1f3b57;
            color: white;
            border-radius: 8px;
            text-decoration: none;
            font-size: 14px;
            white-space: nowrap;
        }

        .btn-volver:hover { background-color: #162d42; color: white; }

        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 10px;
            table-layout: fixed;
        }

        th {
            background-color: #2d6a4f;
            color: white;
            padding: 12px 10px;
            text-align: left;
            font-size: 13px;
        }

        td {
            padding: 10px;
            border-bottom: 1px solid #e2e8f0;
            vertical-align: top;
            font-size: 14px;
        }

        tr:hover td { background-color: #f0fdf4; }

        /* Anchos fijos para que la descripción larga no descuadre la tabla */
        th:nth-child(1), td:nth-child(1) { width: 50px; }
        th:nth-child(2), td:nth-child(2) { width: 160px; }
        th:nth-child(3), td:nth-child(3) { width: auto; }
        th:nth-child(4), td:nth-child(4) { width: 130px; text-align: right; }
        th:nth-child(5), td:nth-child(5) { width: 110px; text-align: right; }

        .descripcion {
            max-height: 3.2em;
            overflow: hidden;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            cursor: pointer;
            font-size: 13px;
            color: #444;
        }

        .descripcion.expandido {
            max-height: none;
            display: block;
            -webkit-line-clamp: unset;
        }

        .ver-mas {
            color: #2d6a4f;
            font-size: 12px;
            font-weight: 600;
            display: block;
            margin-top: 3px;
            cursor: pointer;
        }

        .badge-total {
            background-color: #2d6a4f;
            color: white;
            padding: 4px 10px;
            border-radius: 20px;
            font-size: 13px;
        }

        .error-box {
            background-color: #fee2e2;
            color: #b91c1c;
            padding: 12px 16px;
            border-radius: 8px;
            margin-bottom: 20px;
        }

        .info-box {
            background-color: #dbeafe;
            color: #1e40af;
            padding: 12px 16px;
            border-radius: 8px;
            margin-bottom: 20px;
            font-size: 14px;
        }

        .referencia {
            background-color: #f8fafc;
            border: 1px solid #e2e8f0;
            border-radius: 10px;
            padding: 15px 20px;
            margin-bottom: 20px;
            font-size: 13px;
            color: #444;
        }

        .referencia strong {
            display: block;
            margin-bottom: 8px;
            color: #1b4332;
        }

        .referencia span {
            display: inline-block;
            margin: 3px 6px 3px 0;
            background: #d1fae5;
            color: #065f46;
            padding: 2px 8px;
            border-radius: 12px;
        }
    </style>
</head>
<body>
    <%@ include file="sidebar.jsp" %>

    <div class="content">
        <div class="contenedor">

            <div class="d-flex justify-content-between align-items-start mb-3">
                <div>
                    <h1>Municipios por Departamento</h1>
                    <p class="subtitulo">Consulta las ciudades de un departamento colombiano usando la API Colombia.</p>
                </div>
                <a href="dashboard.jsp" class="btn-volver">← Volver al dashboard</a>
            </div>

            <div class="referencia">
                <strong>IDs de referencia (algunos departamentos):</strong>
                <span>1 - Amazonas</span>
                <span>2 - Antioquia</span>
                <span>3 - Arauca</span>
                <span>4 - Atlántico</span>
                <span>5 - Bolívar</span>
                <span>6 - Boyacá</span>
                <span>7 - Caldas</span>
                <span>8 - Caquetá</span>
                <span>11 - Cundinamarca</span>
                <span>19 - Nariño</span>
                <span>25 - Valle del Cauca</span>
                <br>
                <small>
                    Para ver todos los IDs, consulta primero la página de
                    <a href="ApiColombiaServlet" style="color:#2d6a4f;">Departamentos</a>.
                </small>
            </div>

            <form action="MunicipiosServlet" method="get" class="form-busqueda">
                <div>
                    <label for="idDepartamento" style="font-weight:bold; display:block; margin-bottom:5px;">
                        ID del departamento:
                    </label>
                    <input
                        type="number"
                        id="idDepartamento"
                        name="idDepartamento"
                        placeholder="Ej: 2"
                        min="1"
                        value="<%= idConsultado != null ? idConsultado : "" %>"
                        required
                    >
                </div>
                <button type="submit" class="btn-buscar">Buscar municipios</button>
            </form>

            <% if (mensajeError != null) { %>
                <div class="error-box">⚠️ <%= mensajeError %></div>
            <% } %>

            <% if (municipios != null && !municipios.isEmpty()) { %>

                <div class="d-flex justify-content-between align-items-center mb-2">
                    <h5 style="color:#1b4332; margin:0;">
                        Resultados para departamento ID: <strong><%= idConsultado %></strong>
                    </h5>
                    <span class="badge-total"><%= municipios.size() %> municipios</span>
                </div>

                <table>
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Nombre</th>
                            <th>Descripción</th>
                            <th>Superficie (km²)</th>
                            <th>Población</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (String[] m : municipios) { %>
                            <tr>
                                <td><%= m[0] %></td>
                                <td><%= m[1] %></td>
                                <td>
                                    <% if (m[2].isEmpty()) { %>
                                        —
                                    <% } else { %>
                                        <div class="descripcion" onclick="this.classList.toggle('expandido')"><%= m[2] %></div>
                                        <span class="ver-mas" onclick="this.previousElementSibling.classList.toggle('expandido')">Ver más / menos</span>
                                    <% } %>
                                </td>
                                <td><%= m[3].equals("0.0") ? "—" : m[3] %></td>
                                <td><%= m[4].equals("0") ? "—" : m[4] %></td>
                            </tr>
                        <% } %>
                    </tbody>
                </table>

            <% } else if (idConsultado != null && mensajeError == null) { %>
                <div class="info-box">
                    ℹ️ No se encontraron municipios para el departamento con ID: <strong><%= idConsultado %></strong>
                </div>
            <% } %>

        </div>
    </div>
</body>
</html>