# SADU — Sistema de Administración Documental Unificado
## Evidencia GA8-220501096-AA1-EV01
### Desarrollo del software a partir de la integración de sus módulos componentes

**Programa:** Tecnólogo en Análisis y Desarrollo de Software  
**Ficha:** 3186583  
**Centro de Formación:** SENA  
**Fecha:** Julio 2026

---

## 1. Requerimientos del Sistema

### 1.1 Requerimientos Funcionales

| ID | Requerimiento | Módulo | Prioridad |
|---|---|---|---|
| RF-01 | El sistema debe permitir a los usuarios autenticarse con correo y contraseña | Autenticación | Alta |
| RF-02 | El sistema debe gestionar usuarios (crear, editar, listar, buscar, activar/desactivar, cambiar rol) | Usuarios | Alta |
| RF-03 | El sistema debe gestionar documentos con código único automático (DOC-AÑO-SEQ), código QR, TRD y estados (REGISTRADO, EN_PROCESO, ARCHIVADO) | Documentos | Alta |
| RF-04 | El sistema debe gestionar comunicaciones radicadas con número único (RAD-AÑO-SEQ) y estados (RECIBIDA, EN_TRAMITE, RESPONDIDA) | Comunicaciones | Alta |
| RF-05 | El sistema debe proporcionar un chat interno entre usuarios | Mensajería | Media |
| RF-06 | El sistema debe registrar automáticamente un log de auditoría para cada acción relevante (LOGIN, REGISTRO_DOCUMENTO, ENVIO_MENSAJE, etc.) | Auditoría | Alta |
| RF-07 | El sistema debe generar reportes estadísticos con gráficos (documentos por estado/tipo/dependencia/mes, comunicaciones por estado/tipo, usuarios por rol/estado, auditoría por acción) | Reportes | Media |
| RF-08 | El sistema debe implementar control de acceso por roles (Administrador, Gestor de Archivo, Dependencia Municipal) | Seguridad | Alta |
| RF-09 | El sistema debe permitir recuperar contraseña mediante envío de código por correo electrónico | Recuperación | Media |
| RF-10 | El sistema debe exponer una API REST para gestión de usuarios (GET, POST, PUT, DELETE) consumible desde herramientas externas como Postman/Thunder Client | API REST | Alta |
| RF-11 | El sistema debe consumir la API Colombia para consultar departamentos y municipios | Consultas Externas | Baja |
| RF-12 | El sistema debe permitir buscar documentos por código o código QR | Consultas | Media |

### 1.2 Requerimientos No Funcionales

| ID | Requerimiento | Categoría |
|---|---|---|
| RNF-01 | La aplicación debe ejecutarse sobre Apache Tomcat 9.x con Java 17 | Plataforma |
| RNF-02 | La base de datos debe ser MySQL 8.x con driver Connector/J 8.0.33 | Almacenamiento |
| RNF-03 | Las contraseñas de base de datos no deben estar expuestas en código fuente en producción (variables de entorno) | Seguridad |
| RNF-04 | Se debe usar PreparedStatement en todas las consultas SQL para prevenir SQL Injection | Seguridad |
| RNF-05 | La API REST debe soportar CORS para ser consumida desde cualquier origen | Interoperabilidad |
| RNF-06 | La interfaz debe ser responsive y usar Bootstrap 5 para compatibilidad multidispositivo | Usabilidad |
| RNF-07 | Los gráficos de reportes deben renderizarse con Chart.js | Rendimiento |
| RNF-08 | El envío de correos debe soportar múltiples proveedores SMTP (Gmail, Outlook, Yahoo, MISENA, SENA) | Compatibilidad |
| RNF-09 | La auditoría no debe interrumpir el flujo principal si falla el registro del log | Resiliencia |
| RNF-10 | Los logs de auditoría deben limitarse a 500 registros por consulta para evitar sobrecarga | Rendimiento |

---

## 2. Arquitectura del Sistema

### 2.1 Diagrama de Capas (Arquitectura MVC por Capas)

![Diagrama de Arquitectura por Capas del Sistema SADU](C:/Users/Usuario/.gemini/antigravity/brain/5ddf19b0-8a25-41b2-89fb-baa317f28720/diagrama_capas.jpg)

### 2.2 Diagrama de Clases

![Diagrama de Clases UML del Sistema SADU](C:/Users/Usuario/.gemini/antigravity/brain/5ddf19b0-8a25-41b2-89fb-baa317f28720/diagrama_clases.jpg)

### 2.3 Diagrama de Paquetes

![Diagrama de Paquetes UML del Sistema SADU](C:/Users/Usuario/.gemini/antigravity/brain/5ddf19b0-8a25-41b2-89fb-baa317f28720/diagrama_paquetes.jpg)

### 2.4 Diagrama de Componentes

![Diagrama de Componentes UML del Sistema SADU](C:/Users/Usuario/.gemini/antigravity/brain/5ddf19b0-8a25-41b2-89fb-baa317f28720/diagrama_componentes.jpg)

---

## 3. Mecanismos de Seguridad

### 3.1 Autenticación basada en sesiones HTTP

El sistema usa `HttpSession` para mantener la sesión del usuario autenticado. Al hacer login exitoso, se almacenan en sesión:

```java
// LoginServlet.java — Líneas 73-78
HttpSession session = request.getSession();
session.setAttribute("idUsuario",     rs.getInt("id_usuario"));
session.setAttribute("nombreUsuario", rs.getString("nombre_completo"));
session.setAttribute("correoUsuario", rs.getString("correo"));
session.setAttribute("username",      rs.getString("username"));
session.setAttribute("rolUsuario",    rs.getInt("id_rol"));
```

### 3.2 Control de acceso por roles (RBAC)

Se implementa mediante la clase utilitaria `VerificadorRol` que verifica permisos antes de procesar cualquier solicitud:

| Rol ID | Nombre | Acceso permitido |
|---|---|---|
| 1 | Administrador | Acceso total a todos los módulos |
| 2 | Gestor de Archivo | Documentos, Comunicaciones, Chat, Consultas, Reportes |
| 3 | Dependencia Municipal | Consultas, API Colombia, Chat |

```java
// Ejemplo de uso en servlets — VerificadorRol.java
if (!VerificadorRol.verificar(request, response, 1, 2)) return;
// Solo permite acceso a roles 1 (Admin) y 2 (Gestor)
```

### 3.3 Prevención de SQL Injection

Todas las consultas SQL usan `PreparedStatement` con parámetros posicionales (`?`):

```java
// UsuarioDAO.java — Línea 48-58
String sql = "INSERT INTO usuarios " +
             "(nombre_completo, correo, username, password, estado, id_rol) " +
             "VALUES (?, ?, ?, ?, ?, ?)";
ps = con.prepareStatement(sql);
ps.setString(1, usuario.getNombreCompleto());
// ... parámetros enlazados de forma segura
```

### 3.4 Validación de duplicados

Se verifica correo y username únicos antes de registrar:

```java
// UsuarioDAO.java
public boolean existeCorreo(String correo, int idExcluir) { ... }
public boolean existeUsername(String username, int idExcluir) { ... }
```

### 3.5 Protección del último administrador

El sistema impide eliminar el único administrador:

```java
// UsuarioApiServlet.java — Línea 328-345
PreparedStatement psCheck = con.prepareStatement(
    "SELECT COUNT(*) FROM usuarios WHERE id_rol = 1");
// Si solo queda 1 admin, retorna HTTP 403 Forbidden
```

### 3.6 Cabeceras CORS en API REST

```java
// UsuarioApiServlet.java — Líneas 380-384
response.setHeader("Access-Control-Allow-Origin", "*");
response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
response.setHeader("Access-Control-Allow-Headers", "Content-Type");
```

### 3.7 Auditoría automática

Cada acción relevante genera un log automáticamente (patrón Observer simplificado):

```java
// Desde cualquier servlet:
Auditoria.registrar(idUsuario, "LOGIN", "Inicio de sesión exitoso");
// Nunca interrumpe el flujo principal si falla
```

---

## 4. Descripción de Módulos

### 4.1 Módulo de Autenticación

| Aspecto | Detalle |
|---|---|
| **Nombre** | Autenticación y Gestión de Sesiones |
| **Componentes** | `LoginServlet.java`, `login.jsp`, `logout.jsp`, `RecuperarPasswordServlet.java`, `VerificarCodigoServlet.java`, `NuevaPasswordServlet.java` |
| **Funcionalidad** | Login con correo/contraseña, logout, recuperación por correo (código 6 dígitos) |
| **Entradas** | Correo, contraseña, código de verificación |
| **Salidas** | Sesión HTTP con datos del usuario, redirección a dashboard o error |
| **Tecnologías** | Java Servlets, HttpSession, JavaMail API, SMTP |

### 4.2 Módulo de Gestión de Usuarios

| Aspecto | Detalle |
|---|---|
| **Nombre** | CRUD de Usuarios |
| **Componentes** | `UsuarioServlet.java`, `UsuarioApiServlet.java`, `RegistrarUsuarioServlet.java`, `UsuarioDAO.java`, `Usuario.java`, `usuarios.jsp`, `registrar_usuario.jsp` |
| **Funcionalidad** | Registrar, listar, buscar, editar, activar/desactivar, cambiar rol |
| **Entradas** | Nombre, correo, username, password, rol, estado |
| **Salidas** | Lista de usuarios, JSON (API), mensajes de confirmación/error |
| **Tecnologías** | Java Servlets, JDBC, MySQL, JSON (API REST) |

### 4.3 Módulo de Gestión Documental

| Aspecto | Detalle |
|---|---|
| **Nombre** | Gestión de Documentos |
| **Componentes** | `DocumentoServlet.java`, `DocumentoApiServlet.java`, `DocumentoRegistradoServlet.java`, `DocumentoDAO.java`, `Documento.java`, `documentos.jsp`, `documentos_registrados.jsp` |
| **Funcionalidad** | Registro con código automático (DOC-AÑO-SEQ), código QR, TRD, búsqueda, cambio de estado, consulta de archivados |
| **Entradas** | Nombre, tipo, dependencia, fecha, ruta archivo, TRD |
| **Salidas** | Código generado, lista de documentos, estado actualizado |
| **Tecnologías** | Java Servlets, JDBC, MySQL |

### 4.4 Módulo de Comunicaciones

| Aspecto | Detalle |
|---|---|
| **Nombre** | Radicación de Comunicaciones |
| **Componentes** | `ComunicacionServlet.java`, `ComunicacionDAO.java`, `Comunicacion.java`, `comunicaciones.jsp` |
| **Funcionalidad** | Radicar comunicaciones (INTERNA/EXTERNA) con número automático (RAD-AÑO-SEQ), buscar, cambiar estado |
| **Entradas** | Tipo, dependencia, asunto, fecha |
| **Salidas** | Radicado generado, lista de comunicaciones, estado actualizado |
| **Tecnologías** | Java Servlets, JDBC, MySQL |

### 4.5 Módulo de Chat Interno

| Aspecto | Detalle |
|---|---|
| **Nombre** | Mensajería Interna |
| **Componentes** | `ChatJsonServlet.java`, `EnviarMensajeServlet.java`, `ListarMensajesServlet.java`, `MensajeDAO.java`, `Mensaje.java`, `chat.jsp` |
| **Funcionalidad** | Enviar mensajes con asunto, listar mensajes, marcar como leído |
| **Entradas** | Asunto, cuerpo del mensaje |
| **Salidas** | Lista de mensajes JSON, confirmación de envío |
| **Tecnologías** | Java Servlets, JDBC, JSON, AJAX |

### 4.6 Módulo de Auditoría

| Aspecto | Detalle |
|---|---|
| **Nombre** | Logs de Auditoría |
| **Componentes** | `AuditoriaServlet.java`, `LogAuditoriaDAO.java`, `LogAuditoria.java`, `Auditoria.java`, `auditoria.jsp` |
| **Funcionalidad** | Registro automático de eventos, consulta con filtros (acción, usuario, rango de fechas), estadísticas |
| **Entradas** | Filtros de búsqueda (automáticos para registro) |
| **Salidas** | Lista de logs, contadores (total, hoy, usuarios activos) |
| **Tecnologías** | Java Servlets, JDBC, MySQL |

### 4.7 Módulo de Reportes

| Aspecto | Detalle |
|---|---|
| **Nombre** | Dashboard de Reportes Estadísticos |
| **Componentes** | `ReporteServlet.java`, `ReporteDAO.java`, `reportes.jsp` |
| **Funcionalidad** | 10 tipos de gráficos: documentos (estado, tipo, dependencia, mes), comunicaciones (estado, tipo), usuarios (rol, estado), auditoría (acción), totales generales |
| **Entradas** | Ninguna (consultas automáticas por agregación) |
| **Salidas** | JSON con datos para Chart.js, tarjetas resumen |
| **Tecnologías** | Java Servlets, JDBC, Chart.js, AJAX |

### 4.8 Módulo de Consultas Externas

| Aspecto | Detalle |
|---|---|
| **Nombre** | Consultas API Colombia |
| **Componentes** | `ApiColombiaServlet.java`, `MunicipiosServlet.java`, `ConsultaServlet.java`, `consultaApiColombia.jsp`, `consultaMunicipios.jsp`, `consultas.jsp` |
| **Funcionalidad** | Consulta de departamentos y municipios de Colombia vía API externa |
| **Entradas** | ID de departamento |
| **Salidas** | Lista de departamentos/municipios en JSON |
| **Tecnologías** | Java HttpURLConnection, org.json, API Colombia |

---

## 5. Librerías y Frameworks

### 5.1 Backend (Java)

| Librería | Versión | Propósito | Scope Maven |
|---|---|---|---|
| `javax.servlet-api` | 4.0.1 | API de Servlets para Tomcat 9 | `provided` |
| `javax.servlet:jstl` | 1.2 | Etiquetas JSTL para JSP | `compile` |
| `mysql-connector-j` | 8.0.33 | Driver JDBC para MySQL 8.x | `compile` |
| `org.json:json` | 20240303 | Parseo/construcción de objetos JSON | `compile` |
| `javax.mail` | 1.6.2 | Envío de correos electrónicos SMTP | `compile` |

### 5.2 Frontend (JSP)

| Librería | Versión | Propósito |
|---|---|---|
| Bootstrap | 5.x | Framework CSS responsive, componentes UI |
| Chart.js | (via CDN) | Gráficos interactivos para módulo de reportes |
| Font Awesome | (via CDN) | Iconografía para menú y botones |

### 5.3 Servidor de Aplicaciones

| Componente | Versión |
|---|---|
| Apache Tomcat | 9.x |
| Java JDK | 17 |
| Apache Maven | 3.x |

---

## 6. Fragmentos de Código Clave

### 6.1 Patrón DAO — Acceso a Datos

```java
// DocumentoDAO.java — Método con SQL dinámico y filtros
public List<Documento> buscarDocumentos(String nombre, String tipo,
                                        String dependencia, String estado) {
    StringBuilder sql = new StringBuilder(
        "SELECT d.*, u.nombre_completo FROM documentos d " +
        "INNER JOIN usuarios u ON d.id_usuario = u.id_usuario WHERE 1=1 ");
    List<Object> parametros = new ArrayList<>();

    if (nombre != null && !nombre.trim().isEmpty()) {
        sql.append("AND d.nombre_documento LIKE ? ");
        parametros.add("%" + nombre.trim() + "%");
    }
    // ... más filtros dinámicos
    sql.append("ORDER BY d.fecha_registro DESC");
}
```

### 6.2 API REST — Endpoint CRUD completo

```java
// UsuarioApiServlet.java — Endpoints:
// GET    /api/usuarios        → Listar todos
// GET    /api/usuarios?id=1   → Obtener por ID
// POST   /api/usuarios        → Crear (body JSON)
// PUT    /api/usuarios?id=1   → Actualizar parcial
// DELETE /api/usuarios?id=1   → Eliminar con protección

@WebServlet(name = "UsuarioApiServlet", urlPatterns = {"/api/usuarios"})
public class UsuarioApiServlet extends HttpServlet {
    @Override
    protected void doGet(...) { /* Listar o buscar por ID */ }
    @Override
    protected void doPost(...) { /* Crear con validación de duplicados */ }
    @Override
    protected void doPut(...) { /* Actualización parcial dinámica */ }
    @Override
    protected void doDelete(...) { /* Eliminar con protección de admin */ }
}
```

### 6.3 Seguridad — Verificación de Rol

```java
// VerificadorRol.java
public static boolean verificar(HttpServletRequest request,
        HttpServletResponse response, int... rolesPermitidos) throws IOException {
    HttpSession sesion = request.getSession(false);
    if (sesion == null || sesion.getAttribute("nombreUsuario") == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return false;
    }
    int rolUsuario = (int) sesion.getAttribute("rolUsuario");
    for (int rolPermitido : rolesPermitidos) {
        if (rolUsuario == rolPermitido) return true;
    }
    response.sendRedirect(request.getContextPath() + "/acceso_denegado.jsp");
    return false;
}
```

### 6.4 Código Auto-Generado — Secuencias únicas

```java
// DocumentoDAO.java — Genera DOC-2026-001, DOC-2026-002, etc.
public String generarCodigo() {
    int anio = Calendar.getInstance().get(Calendar.YEAR);
    String sql = "SELECT COUNT(*) FROM documentos WHERE YEAR(fecha_registro) = ?";
    // ...
    return String.format("DOC-%d-%03d", anio, secuencia);
}
```

---

## 7. Control de Versiones

### 7.1 Estructura del Repositorio

```
sadu_apis/
├── pom.xml                          # Configuración Maven
├── .gitignore                       # Archivos excluidos de Git
├── docs/                            # Documentación y diagramas
│   ├── Evidencia_GA8_SADU_DocumentacionTecnica.md
│   ├── diagrama_clases.jpg
│   ├── diagrama_capas.jpg
│   ├── diagrama_paquetes.jpg
│   ├── diagrama_componentes.jpg
│   └── mapa_navegacion.jpg
├── src/
│   ├── main/
│   │   ├── java/com/sadu/
│   │   │   ├── config/              # Conexión a BD
│   │   │   ├── controller/          # 20 Servlets
│   │   │   ├── dao/                 # 6 clases DAO
│   │   │   ├── modelo/              # 5 POJOs
│   │   │   └── util/                # 3 utilidades
│   │   └── webapp/
│   │       ├── WEB-INF/web.xml
│   │       ├── login.jsp
│   │       ├── dashboard.jsp
│   │       ├── usuarios.jsp
│   │       ├── documentos.jsp
│   │       ├── comunicaciones.jsp
│   │       ├── chat.jsp
│   │       ├── reportes.jsp
│   │       ├── auditoria.jsp
│   │       ├── consultas.jsp
│   │       ├── sidebar.jsp
│   │       └── ... (más JSPs)
└── test/
    ├── SADU_API_Postman_Collection.json
    ├── sadu_apis_collection.json
    ├── ListarTodos.png
    ├── ObtenerPorId.png
    ├── CrearNuevo.png
    ├── Actualizar.png
    └── Eliminar.png
```

### 7.2 Herramientas de Control de Versiones

- **Git** como sistema de control de versiones
- **GitHub** como repositorio remoto — [https://github.com/elfrances2010/sadu_apis](https://github.com/elfrances2010/sadu_apis)
- **NetBeans** como IDE con integración Git nativa

---

## 8. Pruebas Funcionales

### 8.1 Colección de Pruebas API REST (Postman / Thunder Client)

La colección de pruebas está en `test/SADU_API_Postman_Collection.json`:

| # | Nombre de la Prueba | Método | URL | Resultado Esperado |
|---|---|---|---|---|
| 1 | Listar todos los usuarios | `GET` | `/api/usuarios` | Array JSON con todos los usuarios |
| 2 | Obtener usuario por ID | `GET` | `/api/usuarios?id=1` | Objeto JSON del usuario |
| 3 | Crear nuevo usuario | `POST` | `/api/usuarios` | HTTP 201, JSON con ID generado |
| 4 | Actualizar usuario | `PUT` | `/api/usuarios?id=62` | JSON confirmación de actualización |
| 5 | Eliminar usuario | `DELETE` | `/api/usuarios?id=62` | JSON confirmación de eliminación |
| 6 | Crear correo duplicado | `POST` | `/api/usuarios` | HTTP 409 Conflict |
| 7 | Crear sin campos obligatorios | `POST` | `/api/usuarios` | HTTP 400 Bad Request |
| 8 | Usuario inexistente | `GET` | `/api/usuarios?id=99999` | HTTP 404 Not Found |
| 9 | ID inválido (texto) | `GET` | `/api/usuarios?id=abc` | HTTP 400 Bad Request |
| 10 | PUT sin campos | `PUT` | `/api/usuarios?id=1` | HTTP 400 Bad Request |

### 8.2 Casos de Prueba por Módulo

| Módulo | Caso de Prueba | Entrada | Resultado Esperado |
|---|---|---|---|
| Login | Login exitoso | Correo válido + password | Redirección a dashboard.jsp |
| Login | Login fallido | Correo inválido | Mensaje "Correo o contraseña incorrectos" |
| Login | Usuario inactivo | Correo de usuario INACTIVO | Mensaje de error |
| Usuarios | Registro duplicado | Correo ya existente | HTTP 409 Conflict |
| Usuarios | Eliminar último admin | DELETE al único admin | HTTP 403 Forbidden |
| Documentos | Código auto-generado | Registro de documento | Código formato DOC-2026-XXX |
| Comunicaciones | Radicado auto-generado | Nueva comunicación | Radicado formato RAD-2026-XXX |
| Auditoría | Log automático | Login exitoso | Registro en logs_auditoria |
| Seguridad | Acceso sin sesión | URL directa a módulo | Redirección a login.jsp |
| Seguridad | Acceso sin permiso | Rol 3 accede a Usuarios | Redirección a acceso_denegado.jsp |

---

## 9. Configuración de Servidores y Base de Datos

### 9.1 Base de Datos MySQL

**Nombre de la base de datos:** `sadu_apis`

**Tablas principales:**

| Tabla | Descripción | Campos clave |
|---|---|---|
| `usuarios` | Usuarios del sistema | id_usuario, nombre_completo, correo, username, password, estado, id_rol, fecha_creacion |
| `roles` | Roles del sistema | id_rol, nombre |
| `documentos` | Documentos registrados | id_documento, codigo, nombre_documento, tipo_documento, dependencia, fecha_documento, ruta_archivo, qr_codigo, trd, estado, id_usuario, fecha_registro |
| `comunicaciones` | Comunicaciones radicadas | id_comunicacion, radicado, tipo, dependencia, asunto, fecha_comunicacion, estado, id_usuario, fecha_registro |
| `mensajes_chat` | Mensajes del chat interno | id_mensaje, id_usuario, asunto, mensaje, estado, fecha_envio |
| `logs_auditoria` | Logs de auditoría | id_log, id_usuario, accion, detalle, fecha_log |

**Datos iniciales de la tabla `roles`:**

| id_rol | nombre |
|---|---|
| 1 | ADMINISTRADOR |
| 2 | GESTOR_ARCHIVO |
| 3 | DEPENDENCIA |

### 9.2 Configuración de Conexión

```java
// Conexion.java — Configuración local
private static final String URL = "jdbc:mysql://localhost:3306/sadu_apis?useSSL=false&serverTimezone=UTC";
private static final String USER = "root";
private static final String PASSWORD = "";
```

### 9.3 Servidor Apache Tomcat 9

| Configuración | Valor |
|---|---|
| Puerto HTTP | 8080 |
| Context Path | `/sadu_apis` |
| Archivo desplegado | `sadu_apis.war` |
| Java version | 17 |
| Servlet API | 4.0.1 (javax.servlet) |

### 9.4 Despliegue en Railway (Producción)

| Configuración | Valor |
|---|---|
| Plataforma | Railway (hosting gratuito) |
| Repositorio | GitHub — elfrances2010/sadu_apis |
| Base de datos | MySQL en Railway |
| Variables de entorno | `DB_URL`, `DB_USER`, `DB_PASSWORD` |

---

## 10. Ambientes de Desarrollo y Pruebas

### 10.1 Ambiente de Desarrollo

| Componente | Herramienta | Versión |
|---|---|---|
| IDE | Apache NetBeans | 22.x |
| JDK | OpenJDK | 17 |
| Servidor local | Apache Tomcat | 9.x |
| Base de datos local | MySQL Server | 8.x |
| Build tool | Apache Maven | 3.x |
| Control de versiones | Git + GitHub | — |
| Sistema operativo | Windows 10/11 | — |

### 10.2 Ambiente de Pruebas

| Componente | Herramienta |
|---|---|
| Pruebas API | Postman / Thunder Client |
| Pruebas funcionales | Navegador web (Chrome/Firefox) |
| Colección de pruebas | `test/SADU_API_Postman_Collection.json` |

### 10.3 Ambiente de Producción

| Componente | Herramienta |
|---|---|
| Hosting | Railway |
| Base de datos | MySQL en Railway |
| Deploy | Desde GitHub (manual recomendado) |

---

## 11. Mapa de Navegación

![Mapa de Navegación del Sistema SADU](C:/Users/Usuario/.gemini/antigravity/brain/5ddf19b0-8a25-41b2-89fb-baa317f28720/mapa_navegacion.jpg)

### 11.1 Permisos por Página y Rol

| Página | Rol 1 (Admin) | Rol 2 (Gestor) | Rol 3 (Dependencia) |
|---|---|---|---|
| Dashboard | ✅ | ✅ | ✅ |
| Quiénes Somos | ✅ | ✅ | ✅ |
| Usuarios | ✅ | ❌ | ❌ |
| Registrar Usuario | ✅ | ❌ | ❌ |
| Documentos | ✅ | ✅ | ❌ |
| Comunicaciones | ✅ | ✅ | ❌ |
| Chat Interno | ✅ | ✅ | ✅ |
| Consultas | ✅ | ✅ | ✅ |
| API Colombia | ✅ | ✅ | ✅ |
| Reportes | ✅ | ✅ | ❌ |
| Auditoría | ✅ | ❌ | ❌ |
| Documentos Registrados | ✅ | ✅ | ✅ |

---

## 12. Patrones de Diseño Aplicados

| Patrón | Ubicación | Descripción |
|---|---|---|
| **MVC (Model-View-Controller)** | Toda la aplicación | Modelo (POJOs) → Vista (JSP) → Controlador (Servlets) |
| **DAO (Data Access Object)** | Paquete `com.sadu.dao` | Encapsula el acceso a la base de datos en clases especializadas |
| **Singleton** | `Conexion.java` | Métodos estáticos para obtener conexión a BD |
| **Facade** | `Auditoria.java` | Simplifica el registro de logs con un solo método estático |
| **Template Method** | Todos los DAOs | Método `cerrarRecursos()` reutilizado en `finally` |
| **Strategy** | `EnvioCorreo.java` | Detecta automáticamente el servidor SMTP según el dominio |

---

## 13. Metodología de Desarrollo

Se siguió una metodología **iterativa e incremental** basada en los lineamientos del SENA:

1. **Análisis de requerimientos** — Identificación de módulos y funcionalidades
2. **Diseño** — Diagramas de clases, paquetes, componentes y capas
3. **Codificación por módulos** — Desarrollo independiente de cada módulo
4. **Integración** — Conexión entre módulos mediante arquitectura por capas
5. **Pruebas** — Pruebas funcionales manuales + pruebas API con Postman
6. **Despliegue** — Configuración en Railway con MySQL
7. **Documentación** — Generación de evidencias y documentación técnica

---

> **Nota:** Este documento fue generado a partir del análisis completo del código fuente del proyecto SADU. Todos los fragmentos de código, diagramas y tablas corresponden a la implementación real del sistema.
