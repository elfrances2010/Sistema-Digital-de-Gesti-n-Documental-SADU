package com.sadu.util;

import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

/**
 * ═══════════════════════════════════════════════════════════════════
 * Clase utilitaria para envío de correos electrónicos - Sistema SADU
 * ═══════════════════════════════════════════════════════════════════
 *
 * Detecta automáticamente el servidor SMTP según el dominio del correo
 * remitente. No necesitas cambiar nada más que tu correo y contraseña.
 *
 * Proveedores soportados:
 *   ✅ Gmail          (@gmail.com)
 *   ✅ Outlook        (@outlook.com)
 *   ✅ Hotmail        (@hotmail.com / @hotmail.es)
 *   ✅ Yahoo          (@yahoo.com / @yahoo.es)
 *   ✅ MISENA         (@misena.edu.co)
 *   ✅ SENA           (@sena.edu.co)
 *
 * ═══════════════════════════════════════════════════════════════════
 * INSTRUCCIONES DE CONFIGURACIÓN
 * ═══════════════════════════════════════════════════════════════════
 *
 * PASO 1 — Cambia CORREO_REMITENTE con tu correo real.
 *
 * PASO 2 — Cambia PASSWORD_REMITENTE con tu contraseña:
 *
 *   Para GMAIL:
 *     No uses tu contraseña normal. Debes crear una "Contraseña de aplicación":
 *     1. Ve a: myaccount.google.com
 *     2. Seguridad → Verificación en dos pasos → ACTÍVALA
 *     3. Regresa a Seguridad → Contraseñas de aplicación
 *     4. Selecciona "Correo" → Generar
 *     5. Te dan 16 dígitos (ej: abcd efgh ijkl mnop)
 *     6. Pégalos SIN espacios: "abcdefghijklmnop"
 *
 *   Para OUTLOOK / HOTMAIL:
 *     Usa tu contraseña normal de cuenta Microsoft.
 *
 *   Para YAHOO:
 *     1. Ve a: login.yahoo.com → Seguridad de la cuenta
 *     2. Activa "Verificación en dos pasos"
 *     3. Genera una "Contraseña de aplicación"
 *     4. Úsala en PASSWORD_REMITENTE
 *
 *   Para MISENA (@misena.edu.co):
 *     Usa tu contraseña normal del correo institucional SENA.
 *     El sistema usará el servidor SMTP de Google (misena usa Gmail).
 *
 *   Para SENA (@sena.edu.co):
 *     Usa tu contraseña normal del correo institucional SENA.
 *     El sistema usará el servidor SMTP de Google (sena.edu.co usa Gmail).
 *
 * ═══════════════════════════════════════════════════════════════════
 */
public class EnvioCorreo {

    // ═══════════════════════════════════════════════════════════════
    // ↓↓↓  CAMBIA ÚNICAMENTE ESTAS DOS LÍNEAS CON TUS DATOS  ↓↓↓
    // ═══════════════════════════════════════════════════════════════

    /**
     * Correo desde el cual se enviarán los mensajes de recuperación.
     * Ejemplos válidos:
     *   "miusuario@gmail.com"
     *   "miusuario@outlook.com"
     *   "miusuario@hotmail.com"
     *   "miusuario@hotmail.es"
     *   "miusuario@yahoo.com"
     *   "miusuario@misena.edu.co"
     *   "miusuario@sena.edu.co"
     */
    private static final String CORREO_REMITENTE = "TU_CORREO@gmail.com";

    /**
     * Contraseña del correo remitente.
     * Para Gmail, MISENA y SENA: usa la contraseña de aplicación de 16 dígitos sin espacios.
     * Para Outlook, Hotmail: usa tu contraseña normal de Microsoft.
     * Para Yahoo: usa la contraseña de aplicación generada en Yahoo.
     */
    private static final String PASSWORD_REMITENTE = "TU_PASSWORD_AQUI";

    // ═══════════════════════════════════════════════════════════════
    // ↑↑↑  HASTA AQUÍ LOS CAMBIOS — LO DEMÁS ES AUTOMÁTICO  ↑↑↑
    // ═══════════════════════════════════════════════════════════════

    /**
     * Detecta automáticamente el servidor SMTP y el puerto
     * según el dominio del correo remitente configurado arriba.
     *
     * Tabla de servidores:
     *   gmail.com                → smtp.gmail.com:587
     *   outlook.com              → smtp-mail.outlook.com:587
     *   hotmail.com / hotmail.es → smtp-mail.outlook.com:587
     *   yahoo.com / yahoo.es     → smtp.mail.yahoo.com:587
     *   misena.edu.co            → smtp.gmail.com:587 (usa infraestructura Google)
     *   sena.edu.co              → smtp.gmail.com:587 (usa infraestructura Google)
     *   cualquier otro           → smtp.gmail.com:587 (valor por defecto)
     *
     * @return arreglo con [host, puerto]
     */
    private static String[] detectarServidorSmtp() {

        // Extraer el dominio del correo remitente (lo que viene después del @)
        String dominio = "";
        if (CORREO_REMITENTE.contains("@")) {
            dominio = CORREO_REMITENTE.substring(CORREO_REMITENTE.indexOf("@") + 1)
                                      .toLowerCase()
                                      .trim();
        }

        // Determinar servidor SMTP según el dominio detectado
        switch (dominio) {

            // ── Gmail ──────────────────────────────────────────────
            case "gmail.com":
                return new String[]{"smtp.gmail.com", "587"};

            // ── Outlook ────────────────────────────────────────────
            case "outlook.com":
            case "outlook.es":
                return new String[]{"smtp-mail.outlook.com", "587"};

            // ── Hotmail ────────────────────────────────────────────
            case "hotmail.com":
            case "hotmail.es":
            case "hotmail.com.co":
                return new String[]{"smtp-mail.outlook.com", "587"};

            // ── Yahoo ──────────────────────────────────────────────
            case "yahoo.com":
            case "yahoo.es":
            case "yahoo.com.ar":
            case "yahoo.com.mx":
                return new String[]{"smtp.mail.yahoo.com", "587"};

            // ── MISENA — correo institucional SENA ─────────────────
            // misena.edu.co está hospedado en Google Workspace,
            // por eso usa el mismo servidor SMTP que Gmail
            case "misena.edu.co":
                return new String[]{"smtp.gmail.com", "587"};

            // ── SENA institucional ─────────────────────────────────
            // sena.edu.co también usa infraestructura Google
            case "sena.edu.co":
                return new String[]{"smtp.gmail.com", "587"};

            // ── Cualquier otro dominio desconocido ─────────────────
            // Intenta con Gmail como fallback
            default:
                System.out.println("[EnvioCorreo] Dominio '" + dominio +
                        "' no reconocido. Usando smtp.gmail.com por defecto.");
                return new String[]{"smtp.gmail.com", "587"};
        }
    }

    /**
     * Envía un correo electrónico con el código de recuperación de contraseña.
     * Detecta automáticamente el servidor SMTP según el correo configurado.
     *
     * @param destinatario  Correo del usuario que solicita recuperar su contraseña
     * @param nombreUsuario Nombre completo del usuario para personalizar el mensaje
     * @param codigo        Código de 6 dígitos generado para la recuperación
     * @return true si el correo se envió correctamente, false si ocurrió un error
     */
    public static boolean enviarCodigoRecuperacion(
            String destinatario,
            String nombreUsuario,
            String codigo) {

        // ───────────────────────────────────────────────────────────
        // 1. Detectar automáticamente el servidor SMTP del remitente
        // ───────────────────────────────────────────────────────────
        String[] servidor  = detectarServidorSmtp();
        String   smtpHost  = servidor[0];
        String   smtpPort  = servidor[1];

        System.out.println("[EnvioCorreo] Usando servidor: " + smtpHost + ":" + smtpPort);
        System.out.println("[EnvioCorreo] Enviando código a: " + destinatario);

        // ───────────────────────────────────────────────────────────
        // 2. Configurar propiedades del servidor SMTP
        // ───────────────────────────────────────────────────────────
        Properties props = new Properties();
        props.put("mail.smtp.auth",              "true");    // Requiere usuario y contraseña
        props.put("mail.smtp.starttls.enable",   "true");    // Cifrado TLS obligatorio
        props.put("mail.smtp.host",              smtpHost);  // Servidor detectado automáticamente
        props.put("mail.smtp.port",              smtpPort);  // Puerto 587 (TLS estándar)
        props.put("mail.smtp.ssl.trust",         smtpHost);  // Confiar en el certificado del host
        props.put("mail.smtp.connectiontimeout", "10000");   // Timeout de conexión: 10 segundos
        props.put("mail.smtp.timeout",           "10000");   // Timeout de lectura: 10 segundos
        props.put("mail.smtp.writetimeout",      "10000");   // Timeout de escritura: 10 segundos

        // ───────────────────────────────────────────────────────────
        // 3. Crear sesión de correo con autenticación
        // ───────────────────────────────────────────────────────────
        Session sesionCorreo = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                // Credenciales del correo remitente configurado arriba
                return new PasswordAuthentication(CORREO_REMITENTE, PASSWORD_REMITENTE);
            }
        });

        try {
            // ───────────────────────────────────────────────────────
            // 4. Construir el mensaje de correo
            // ───────────────────────────────────────────────────────
            Message mensaje = new MimeMessage(sesionCorreo);

            // Remitente con nombre visible en el cliente de correo del destinatario
            mensaje.setFrom(new InternetAddress(CORREO_REMITENTE, "SADU - Sistema Documental"));

            // Destinatario (correo del usuario que solicitó recuperar su contraseña)
            mensaje.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));

            // Asunto del correo
            mensaje.setSubject("Codigo de recuperacion de contrasena - SADU");

            // ───────────────────────────────────────────────────────
            // 5. Diseño HTML del correo
            //    Se construye como una cadena de texto en Java
            //    con estilos CSS en línea para compatibilidad
            //    con todos los clientes de correo
            // ───────────────────────────────────────────────────────
            String cuerpoHtml =

                "<!DOCTYPE html>" +
                "<html lang='es'>" +
                "<head><meta charset='UTF-8'></head>" +
                "<body style='margin:0; padding:0; background-color:#f4f6f9;'>" +

                // ── Contenedor principal centrado ──────────────────
                "<div style='font-family:Arial,sans-serif; max-width:520px; " +
                "     margin:30px auto; padding:0;'>" +

                // ── Encabezado con gradiente azul del sistema SADU ──
                "<div style='background:linear-gradient(135deg, #1f3b57 0%, #2f5579 100%); " +
                "     border-radius:14px 14px 0 0; padding:32px; text-align:center;'>" +
                "  <p style='color:rgba(255,255,255,0.7); margin:0 0 4px; font-size:12px; " +
                "       letter-spacing:3px; text-transform:uppercase;'>Sistema de Administración Documental</p>" +
                "  <h1 style='color:white; margin:0; font-size:30px; letter-spacing:4px; " +
                "       font-weight:bold;'>SADU</h1>" +
                "  <p style='color:rgba(255,255,255,0.6); margin:6px 0 0; font-size:12px;'>" +
                "     SENA — Ficha 3186583</p>" +
                "</div>" +

                // ── Cuerpo blanco con el contenido del mensaje ──────
                "<div style='background:white; padding:36px; " +
                "     border-radius:0 0 14px 14px; " +
                "     box-shadow:0 6px 20px rgba(0,0,0,0.1);'>" +

                // Saludo personalizado con el nombre del usuario
                "<p style='font-size:16px; color:#374151; margin:0 0 14px; font-weight:bold;'>" +
                "   Hola, " + nombreUsuario + ":</p>" +

                // Texto explicativo
                "<p style='font-size:14px; color:#6b7280; line-height:1.7; margin:0 0 26px;'>" +
                "   Recibimos una solicitud para restablecer la contraseña de tu cuenta " +
                "   en el sistema SADU. Usa el siguiente código de verificación para " +
                "   continuar con el proceso:</p>" +

                // ── Caja destacada con el código ───────────────────
                "<div style='background:#f0fdf4; border:2px dashed #10b981; " +
                "     border-radius:14px; text-align:center; padding:30px; margin:0 0 26px;'>" +
                "  <p style='margin:0 0 12px; font-size:13px; color:#6b7280;'>" +
                "     Tu código de recuperación es:</p>" +

                // Código en tipografía monoespaciada grande y llamativa
                "  <span style='font-size:48px; font-weight:bold; color:#1f3b57; " +
                "         letter-spacing:14px; font-family:Courier New, monospace;'>" +
                         codigo +
                "  </span>" +

                // Advertencia de expiración en rojo
                "  <p style='margin:16px 0 0; font-size:13px; color:#ef4444; font-weight:bold;'>" +
                "     Este código expira en 15 minutos.</p>" +
                "</div>" +

                // ── Aviso de seguridad en amarillo ─────────────────
                "<div style='background:#fffbeb; border-left:4px solid #f59e0b; " +
                "     border-radius:0 8px 8px 0; padding:14px 18px; margin:0 0 22px;'>" +
                "  <p style='margin:0; font-size:13px; color:#92400e; line-height:1.6;'>" +
                "     Si NO solicitaste este código, ignora este correo. " +
                "     Tu contraseña actual permanecerá sin cambios y tu cuenta " +
                "     seguirá siendo segura.</p>" +
                "</div>" +

                // Nota final
                "<p style='font-size:12px; color:#9ca3af; margin:0; text-align:center;'>" +
                "   Este es un mensaje automático, por favor no respondas a este correo.</p>" +

                "</div>" + // Cierre cuerpo blanco

                // ── Pie de página ──────────────────────────────────
                "<p style='text-align:center; font-size:11px; color:#9ca3af; " +
                "   margin:16px 0 0; line-height:1.8;'>" +
                "   © 2026 SADU — SENA<br>" +
                "   Tecnólogo en Análisis y Desarrollo de Software<br>" +
                "   Desarrollado con fines educativos</p>" +

                "</div>" + // Cierre contenedor principal
                "</body></html>";

            // Establecer el contenido del mensaje como HTML con codificación UTF-8
            mensaje.setContent(cuerpoHtml, "text/html; charset=UTF-8");

            // ───────────────────────────────────────────────────────
            // 6. Enviar el correo al servidor SMTP
            // ───────────────────────────────────────────────────────
            Transport.send(mensaje);

            // Confirmar en consola de NetBeans que el envío fue exitoso
            System.out.println("[EnvioCorreo] Correo enviado correctamente a: " + destinatario);
            return true;

        } catch (AuthenticationFailedException e) {
            // Error de autenticación — credenciales incorrectas o no configuradas
            System.err.println("[EnvioCorreo] ERROR de autenticación: " + e.getMessage());
            System.err.println("[EnvioCorreo] Verifica CORREO_REMITENTE y PASSWORD_REMITENTE.");
            System.err.println("[EnvioCorreo] Para Gmail usa la contraseña de aplicación de 16 dígitos.");
            e.printStackTrace();
            return false;

        } catch (MessagingException e) {
            // Error de mensajería — problema de red, servidor no disponible, etc.
            System.err.println("[EnvioCorreo] ERROR de mensajería al enviar a " + destinatario + ": " + e.getMessage());
            e.printStackTrace();
            return false;

        } catch (Exception e) {
            // Cualquier otro error inesperado
            System.err.println("[EnvioCorreo] ERROR inesperado: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
