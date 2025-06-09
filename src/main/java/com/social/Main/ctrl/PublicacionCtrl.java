package com.social.Main.ctrl;

import com.social.Main.bo.*;
import com.social.Main.srv.*;
import com.social.Main.dao.*;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.RedirectView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class PublicacionCtrl {

    private static final Logger logger = LoggerFactory.getLogger(PublicacionCtrl.class);

    @Autowired
    UsuarioSrv ususrv;

    @Autowired
    PublicacionSrv publisrv;

    @Autowired
    ImagenSrv imsrv;

    @Autowired
    ComentarioSrv comsrv;

    @GetMapping("/publicacion")
    public String index(@RequestParam(required = true) Integer ID,
                        HttpSession session,
                        Model model) {
        logger.info("Accediendo a la página de publicación con ID: {}", ID);

        try {
            // Recuperar el usuario de la sesión
            Integer usuarioId = (Integer) session.getAttribute("usuarioId");
            logger.debug("Usuario en sesión: {}", usuarioId);

            // Intentar recuperar la publicación
            logger.debug("Intentando recuperar la publicación con ID: {}", ID);
            Publicacion publicacion = publisrv.recuperarPorId(ID);

            if (publicacion != null) {
                logger.info("Publicación encontrada con ID: {}", ID);

                // Registrar detalles de la publicación
                logPublicacionDetails(publicacion);

                // La publicación existe, mostrarla
                logger.debug("Recuperando comentarios para la publicación con ID: {}", publicacion.getId());
                List<Comentario> comentarios = comsrv.recuperarPorPublicacion(publicacion.getId());
                logger.info("Se encontraron {} comentarios para la publicación",
                        comentarios != null ? comentarios.size() : 0);

                model.addAttribute("publicacion", publicacion);
                model.addAttribute("comentarios", comentarios);

                // Verificar si el usuario actual es el autor para mostrar/ocultar opciones de edición
                boolean esAutor = usuarioId != null && usuarioId.equals(publicacion.getAutor());
                logger.debug("¿El usuario actual es el autor de la publicación?: {}", esAutor);
                model.addAttribute("esAutor", esAutor);

                return "verPublicacion.html"; // Asegúrate de que este nombre coincida exactamente con el nombre del archivo HTML
            } else {
                // La publicación no existe
                logger.warn("No se encontró ninguna publicación con ID: {}", ID);
                model.addAttribute("error", "La publicación solicitada no existe");
                return "redirect:/main";
            }
        } catch (Exception e) {
            logger.error("Error al procesar la solicitud de publicación: {}", e.getMessage(), e);
            model.addAttribute("error", "Ocurrió un error al procesar la solicitud");
            return "redirect:/main";
        }
    }


    // Método auxiliar para registrar los detalles de la publicación (útil para depuración)
    private void logPublicacionDetails(Publicacion publicacion) {
        if (publicacion != null) {
            logger.debug("Detalles de la publicación:");
            logger.debug("ID: {}", publicacion.getId());
            logger.debug("Autor: {}", publicacion.getAutor());
            logger.debug("Fecha de creación: {}", publicacion.getF_creacion());
            logger.debug("Longitud del contenido: {} caracteres",
                    publicacion.getContent() != null ? publicacion.getContent().length() : 0);
        }
    }
}