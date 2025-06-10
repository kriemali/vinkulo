package com.social.Main.ctrl;

import com.social.Main.bo.Mensaje;
import com.social.Main.bo.Usuario;
import com.social.Main.srv.MensajeSrv;
import com.social.Main.srv.UsuarioSrv;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class MensajeriaCtrl {

    private static final Logger logger = LoggerFactory.getLogger(MensajeriaCtrl.class);

    @Autowired
    private UsuarioSrv usuarioSrv;

    /**
     * Method que muestra la página de mensajería con todos los mensajes del usuario
     * @param model El modelo para pasar datos a la vista
     * @param session La sesión HTTP del usuario
     * @return La vista de mensajería o error si no hay sesión
     */
    @GetMapping("/mensajeria")
    public String index(Model model, HttpSession session) {
        logger.info("Accediendo a la página de mensajería");

        try {
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            Integer idUsuario = usuarioActual.getId();
            logger.info("Recuperando mensajes para el usuario ID: {}", idUsuario);

            // Obtener todos los mensajes del usuario
            List<Mensaje> mensajes = MensajeSrv.Mensajeria(idUsuario);
            logger.info("Se encontraron {} mensajes para el usuario", mensajes.size());

            // Crear un mapa para almacenar los nombres de usuario por ID
            Map<Integer, Usuario> usuariosInfo = new HashMap<>();

            // Añadir al mapa todos los usuarios involucrados en los mensajes (emisores y receptores)
            for (Mensaje mensaje : mensajes) {
                int idEmisor = mensaje.getEmisor();
                int idReceptor = mensaje.getReceptor();
                // Añadir emisor si no está ya en el mapa
                if (!usuariosInfo.containsKey(idEmisor) && idEmisor != idUsuario) {
                    Usuario emisor = usuarioSrv.RecuperarUsuarioPorId(idEmisor);
                    if (emisor != null) {
                        usuariosInfo.put(idEmisor, emisor);
                    }
                }
                // Añadir receptor si no está ya en el mapa
                if (!usuariosInfo.containsKey(idReceptor) && idReceptor != idUsuario) {
                    Usuario receptor = usuarioSrv.RecuperarUsuarioPorId(idReceptor);
                    if (receptor != null) {
                        usuariosInfo.put(idReceptor, receptor);
                    }
                }
            }
            // Añadir al modelo todos los datos necesarios
            model.addAttribute("mensajes", mensajes);
            model.addAttribute("usuariosInfo", usuariosInfo);
            model.addAttribute("usuarioActual", usuarioActual);

            return "mensajeria"; // La vista de mensajería

        } catch (Exception e) {
            logger.error("Error al procesar la solicitud de mensajería: {}", e.getMessage(), e);
            model.addAttribute("error", "Ocurrió un error al recuperar tus mensajes: " + e.getMessage());
            return "error";
        }
    }

    /**
     * Método que muestra la conversación con un usuario específico
     * @param idDestinatario ID del usuario con quien se está conversando
     * @param model El modelo para pasar datos a la vista
     * @param session La sesión HTTP del usuario
     * @return La vista de conversación o error si no hay sesión
     */
    @GetMapping("/conversacion")
    public String verConversacion(
            @RequestParam Integer idDestinatario,
            Model model,
            HttpSession session) {

        logger.info("Accediendo a la conversación con el usuario ID: {}", idDestinatario);

        try {
            // Verificar que el usuario esté autenticado
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                logger.warn("Intento de acceso a conversación sin sesión de usuario");
                model.addAttribute("error", "Debes iniciar sesión para ver tus mensajes");
                return "error";
            }

            Integer idUsuario = usuarioActual.getId();

            // Verificar que el destinatario existe
            Usuario destinatario = usuarioSrv.RecuperarUsuarioPorId(idDestinatario);
            if (destinatario == null) {
                logger.warn("Intento de acceso a conversación con usuario inexistente ID: {}", idDestinatario);
                model.addAttribute("error", "El usuario con quien intentas conversar no existe");
                return "error";
            }

            // Obtener la conversación entre los dos usuarios
            List<Mensaje> conversacion = MensajeSrv.RecuperarConversacion(idUsuario, idDestinatario);
            logger.info("Se encontraron {} mensajes en la conversación", conversacion.size());

            // Ordenar la conversación por fecha de envío
            conversacion.sort(Comparator.comparing(Mensaje::getF_enviado));
            logger.info("Mensajes ordenados cronológicamente");


            // Crear un mapa para almacenar la información de usuarios
            Map<Integer, Usuario> usuariosInfo = new HashMap<>();

            // Añadir el destinatario al mapa
            usuariosInfo.put(idDestinatario, destinatario);

            // También añadimos otros usuarios si están en la conversación (por ejemplo, mensajes reenviados)
            for (Mensaje mensaje : conversacion) {
                int idEmisor = mensaje.getEmisor();
                int idReceptor = mensaje.getReceptor();

                // Añadir emisor si no está ya en el mapa
                if (!usuariosInfo.containsKey(idEmisor) && idEmisor != idUsuario) {
                    Usuario emisor = usuarioSrv.RecuperarUsuarioPorId(idEmisor);
                    if (emisor != null) {
                        usuariosInfo.put(idEmisor, emisor);
                    }
                }

                // Añadir receptor si no está ya en el mapa
                if (!usuariosInfo.containsKey(idReceptor) && idReceptor != idUsuario) {
                    Usuario receptor = usuarioSrv.RecuperarUsuarioPorId(idReceptor);
                    if (receptor != null) {
                        usuariosInfo.put(idReceptor, receptor);
                    }
                }
            }

            // Añadir al modelo todos los datos necesarios
            model.addAttribute("mensajes", conversacion);
            model.addAttribute("usuariosInfo", usuariosInfo);
            model.addAttribute("destinatario", destinatario);
            model.addAttribute("usuarioActual", usuarioActual);

            return "mensajeria"; // La vista de conversación

        } catch (Exception e) {
            logger.error("Error al procesar la solicitud de conversación: {}", e.getMessage(), e);
            model.addAttribute("error", "Ocurrió un error al recuperar la conversación: " + e.getMessage());
            return "error";
        }
    }

    /**
     * Método para enviar un mensaje a otro usuario
     * @param idDestinatario ID del usuario destinatario
     * @param contenido Contenido del mensaje
     * @param session La sesión HTTP del usuario
     * @return Redirección a la conversación
     */
    @PostMapping("/enviar-mensaje")
    public String enviarMensaje(
            @RequestParam Integer idDestinatario,
            @RequestParam String contenido,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        logger.info("Intentando enviar mensaje al usuario ID: {}", idDestinatario);

        try {
            // Verificar que el usuario esté autenticado
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                logger.warn("Intento de envío de mensaje sin sesión de usuario");
                redirectAttributes.addFlashAttribute("error", "Debes iniciar sesión para enviar mensajes");
                return "redirect:/login";
            }

            Integer idEmisor = usuarioActual.getId();

            // Verificar que el destinatario existe
            Usuario destinatario = usuarioSrv.RecuperarUsuarioPorId(idDestinatario);
            if (destinatario == null) {
                logger.warn("Intento de envío de mensaje a usuario inexistente ID: {}", idDestinatario);
                redirectAttributes.addFlashAttribute("error", "El usuario al que intentas enviar el mensaje no existe");
                return "redirect:/mensajeria";
            }

            // Verificar que el contenido no esté vacío
            if (contenido == null || contenido.trim().isEmpty()) {
                logger.warn("Intento de envío de mensaje con contenido vacío");
                redirectAttributes.addFlashAttribute("error", "El mensaje no puede estar vacío");
                return "redirect:/conversacion?idDestinatario=" + idDestinatario;
            }

            // Crear y guardar el mensaje
            Mensaje nuevoMensaje = new Mensaje(0,idEmisor,idDestinatario,contenido,null);

            // Llamar al servicio para guardar el mensaje
            Integer nuevomensaje = MensajeSrv.crearMensaje(nuevoMensaje);

            if (nuevomensaje != null) {
                logger.error("Error al enviar el mensaje al usuario ID: {}", idDestinatario);
                redirectAttributes.addFlashAttribute("error", "No se pudo enviar el mensaje. Inténtalo de nuevo más tarde.");
                return "redirect:/conversacion?idDestinatario=" + idDestinatario;
            }

            logger.info("Mensaje enviado con éxito al usuario ID: {}", idDestinatario);

            // Redirigir a la conversación para ver el mensaje enviado
            return "redirect:/conversacion?idDestinatario=" + idDestinatario;

        } catch (Exception e) {
            logger.error("Error al procesar el envío del mensaje: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Ocurrió un error al enviar el mensaje: " + e.getMessage());
            return "redirect:/mensajeria";
        }
    }
}