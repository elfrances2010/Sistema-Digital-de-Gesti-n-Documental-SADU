<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Registrar Usuario - SADU</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f4f6f9;
            padding: 20px;
        }

        h1 {
            color: #1f4e79;
        }

        form {
            background-color: white;
            padding: 20px;
            width: 400px;
            border-radius: 8px;
        }

        label {
            display: block;
            margin-top: 10px;
        }

        input, select {
            width: 100%;
            padding: 8px;
            margin-top: 5px;
        }

        button {
            margin-top: 15px;
            background-color: #1f4e79;
            color: white;
            border: none;
            padding: 10px 15px;
            cursor: pointer;
        }

        .error {
            color: red;
        }
    </style>
</head>
<body>

    <h1>Registrar Usuario</h1>

    <%
        String error = (String) request.getAttribute("error");
        if (error != null) {
    %>
        <p class="error"><%= error %></p>
    <%
        }
    %>

    <form action="registrarUsuario" method="post">
        <label for="nombre">Nombre</label>
        <input type="text" id="nombre" name="nombre" required>

        <label for="correo">Correo</label>
        <input type="email" id="correo" name="correo" required>

        <label for="contrasena">Contraseña</label>
        <input type="text" id="contrasena" name="contrasena" required>

        <label for="estado">Estado</label>
        <select id="estado" name="estado" required>
            <option value="ACTIVO">ACTIVO</option>
            <option value="INACTIVO">INACTIVO</option>
        </select>

        <label for="rolId">Rol ID</label>
        <input type="number" id="rolId" name="rolId" required>

        <label for="idDependencia">Dependencia ID</label>
        <input type="number" id="idDependencia" name="idDependencia" required>

        <button type="submit">Guardar usuario</button>
    </form>

</body>
</html>