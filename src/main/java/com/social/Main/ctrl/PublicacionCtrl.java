package com.social.Main.ctrl;

import com.social.Main.bo.*;
import com.social.Main.srv.*;
import com.social.Main.dao.*;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.RedirectView;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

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
            Usuario usuario = (Usuario) session.getAttribute("UsuarioActual");
            Integer usuarioId = usuario.getId();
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
                Usuario autor = ususrv.RecuperarUsuarioPorId(publicacion.getAutor());
                model.addAttribute("autor",autor);

                model.addAttribute("comentarios", comentarios);

                // Verificar si el usuario actual es el autor para mostrar/ocultar opciones de edición
                boolean esAutor = usuarioId != null && usuarioId.equals(publicacion.getAutor());
                logger.debug("¿El usuario actual es el autor de la publicación?: {}", esAutor);
                model.addAttribute("esAutor", esAutor);

                return "verpublicacion"; // Asegúrate de que este nombre coincida exactamente con el nombre del archivo HTML
            } else {
                // La publicación no existe
                Map<String,Object> PublicacionMap = new HashMap<>();
                PublicacionMap.put("id", publicacion.getId());
                PublicacionMap.put("autor", publicacion.getAutor());
                PublicacionMap.put("content", publicacion.getAutor());
                PublicacionMap.put("imagen", publicacion.getImagen());
                PublicacionMap.put("f_creacion", publicacion.getF_creacion());
                PublicacionMap.put("likes",publicacion.getLikes());
                PublicacionMap.put("comentarios", publicacion.getComentarios());
                model.addAttribute("PublicacionMap", PublicacionMap);
                logger.warn("No se encontró ninguna publicación con ID: {}", ID);
                model.addAttribute("error", "La publicación solicitada no existe");
                return "error";
            }
        } catch (Exception e) {
            logger.error("Error al procesar la solicitud de publicación: {}", e.getMessage(), e);
            model.addAttribute("error", "Ocurrió un error al procesar la solicitud");
            return "error";
        }
    }

    @PostMapping("/publicacion/crear")
    public String crear(String contenido, String imagen64, HttpSession session, Model model) {
        logger.info("Iniciando proceso de creación de publicación");
        
        try {
            // Log información sobre la sesión y el contenido
            Usuario autor = (Usuario) session.getAttribute("UsuarioActual");
            if (autor == null) {
                logger.error("No se pudo crear la publicación: Usuario no autenticado");
                model.addAttribute("error", "Debes iniciar sesión para crear una publicación");
                return "error";
            }
            
            Integer idAutor = autor.getId();
            logger.info("Usuario autor: ID={}, Nombre={}", idAutor, autor.getFullname());
            
            // Log sobre el contenido de la publicación
            logger.info("Contenido de la publicación: {} caracteres", 
                    contenido != null ? contenido.length() : 0);
            
            // Log sobre la imagen
            if (imagen64 != null && !imagen64.isEmpty()) {
                logger.info("Imagen recibida: {} caracteres en base64", imagen64.length());
            } else {
                logger.info("No se recibió imagen para la publicación");
            }
            
            // Procesar la imagen si existe
            int idimagen = 0;
            if (imagen64 != null && !imagen64.isEmpty()) {
                logger.debug("Procesando imagen para la publicación...");
                Imagen imagen = imsrv.procesarImagen(imagen64);
                logger.debug("Imagen procesada correctamente");
                
                logger.debug("Insertando imagen en la base de datos...");
                idimagen = imsrv.InsertarImagen(imagen.getContenido());
                logger.info("Imagen insertada con ID: {}", idimagen);
            } else {
                logger.info("No se insertará imagen (campo vacío)");
            }
            
            // Crear la publicación
            logger.debug("Creando objeto de publicación...");
            Publicacion publicacion = new Publicacion(0, idAutor, contenido, idimagen > 0 ? idimagen : null, null, null, null);
            
            logger.debug("Guardando publicación en la base de datos...");
            int idnuevapublicacion = PublicacionSrv.crearPublicacion(publicacion);
            
            if (idnuevapublicacion != 0) {
                logger.info("Publicación creada exitosamente con ID: {}", idnuevapublicacion);
                return "redirect:/publicacion?ID=" + idnuevapublicacion;
            } else {
                logger.error("Error al crear la publicación: ID generado es 0");
                model.addAttribute("error", "No se pudo crear la publicación");
                return "error";
            }
        } catch (Exception e) {
            logger.error("Error al procesar la solicitud de creación de publicación: {}", e.getMessage(), e);
            model.addAttribute("error", "Ocurrió un error al procesar la solicitud: " + e.getMessage());
            return "error";
        }
    }

    @GetMapping("/crearpublicacion")
    public String showErrorPage() {
        return "crearpublicacion";
    }


    // Method auxiliar para registrar los detalles de la publicación (útil para depuración)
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