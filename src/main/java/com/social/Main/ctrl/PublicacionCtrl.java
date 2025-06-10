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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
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
        try {
            // Recuperar la publicación
            Publicacion publicacion = publisrv.recuperarPorId(ID);
            if (publicacion == null) {
                model.addAttribute("error", "Publicación no encontrada");
                return "error";
            }

            // Agregar la publicación al modelo
            model.addAttribute("publicacion", publicacion);

            // Recuperar el autor
            Usuario autor = ususrv.RecuperarUsuarioPorId(publicacion.getAutor());
            model.addAttribute("autor", autor);

            // Verificar si el usuario actual es el autor o es administrador
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            boolean esAutor = false;
            boolean esAdmin = false;

            if (usuarioActual != null) {
                esAutor = publicacion.getAutor() == usuarioActual.getId();
                esAdmin = usuarioActual.isAdmin();
            }

            model.addAttribute("esAutor", esAutor);
            model.addAttribute("esAdmin", esAdmin);
            model.addAttribute("puedeEditar", esAutor || esAdmin);

            // Recuperar comentarios
            logger.debug("Recuperando comentarios para la publicación con ID: {}", publicacion.getId());
            List<Comentario> comentarios = comsrv.recuperarPorPublicacion(publicacion.getId());
            // Crear un mapa para almacenar los nombres de usuario por ID
            Map<Integer, Usuario> autoresComentarios = new HashMap<>();

            // Recuperar información de cada autor de comentario
            if (comentarios != null && !comentarios.isEmpty()) {
                for (Comentario comentario : comentarios) {
                    int autorId = comentario.getAutor();
                    // Evitar duplicados en la búsqueda de la base de datos
                    if (!autoresComentarios.containsKey(autorId)) {
                        Usuario autorComentario = ususrv.RecuperarUsuarioPorId(autorId);
                        if (autorComentario != null) {
                            autoresComentarios.put(autorId, autorComentario);
                        }
                    }
                }
            }

            logger.info("Se encontraron {} comentarios para la publicación",
                    comentarios != null ? comentarios.size() : 0);

            model.addAttribute("publicacion", publicacion);
            model.addAttribute("autor", autor);

            model.addAttribute("comentarios", comentarios);
            model.addAttribute("autoresComentarios", autoresComentarios);
            return "verpublicacion";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar la publicación: " + e.getMessage());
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

    @GetMapping("/publicacionlike")
    @ResponseBody
    public Map<String, Object> darlike(@RequestParam Integer idpublicacion,
                                       @RequestParam Integer idusuario,
                                       HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Verificar que el usuario está autenticado
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null || usuarioActual.getId() != idusuario) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }

            // Llamar al servicio para dar like
            boolean resultado = publisrv.darlike(idpublicacion, idusuario);

            if (resultado) {
                // Si fue exitoso, obtener la publicación actualizada para devolver el nuevo contador
                Publicacion publicacionActualizada = publisrv.recuperarPorId(idpublicacion);
                int totalLikes = (publicacionActualizada.getLikes() != null) ?
                        publicacionActualizada.getLikes().length : 0;

                response.put("success", true);
                response.put("totalLikes", totalLikes);
                response.put("message", "Like añadido correctamente");
            } else {
                response.put("success", false);
                response.put("message", "Ya has dado like a esta publicación");
            }
        } catch (Exception e) {
            logger.error("Error al procesar el like: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "Error al procesar la solicitud");
        }

        return response;
    }

    @RequestMapping("/publicacion/comentar")
    public String agregarComentario(@RequestParam Integer idPublicacion,
                                    @RequestParam String contenidoComentario,
                                    HttpSession session,
                                    Model model) {
        // Obtener el logger para esta clase
        Logger logger = LoggerFactory.getLogger(this.getClass());

        try {
            // Verificar que el usuario esté en sesión
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                logger.warn("Intento de comentar sin usuario en sesión");
                model.addAttribute("error", "Debes iniciar sesión para comentar");
                return "redirect:/publicacion?ID=" + idPublicacion;
            }

            // Verificar que la publicación existe
            Publicacion publicacion = publisrv.recuperarPorId(idPublicacion);
            if (publicacion == null) {
                logger.warn("Intento de comentar en una publicación inexistente: {}", idPublicacion);
                model.addAttribute("error", "La publicación no existe");
                return "redirect:/main";
            }

            // Validar el contenido del comentario
            if (contenidoComentario == null || contenidoComentario.trim().isEmpty()) {
                logger.warn("Intento de comentar con contenido vacío");
                model.addAttribute("error", "El comentario no puede estar vacío");
                return "redirect:/publicacion?ID=" + idPublicacion;
            }

            // Crear el objeto Comentario con los datos necesarios
            Comentario nuevoComentario = new Comentario(
                    0, // El ID se generará automáticamente en la base de datos
                    usuarioActual.getId(), // ID del autor (usuario en sesión)
                    idPublicacion, // ID de la publicación
                    null,
                    contenidoComentario, // Contenido del comentario
                    null, // Inicialmente no tiene respuestas
                    null  // Inicialmente no tiene likes
            );

            // Llamar al servicio para guardar el comentario
            boolean comentarioCreado = comsrv.Comentar(idPublicacion, nuevoComentario);

            if (comentarioCreado) {
                logger.info("Comentario creado exitosamente por el usuario ID: {} en la publicación ID: {}",
                        usuarioActual.getId(), idPublicacion);
                model.addAttribute("mensaje", "Comentario agregado con éxito");
            } else {
                logger.error("Error al crear el comentario en la publicación ID: {}", idPublicacion);
                model.addAttribute("error", "No se pudo agregar el comentario");
            }

            // Redirigir a la página de la publicación
            return "redirect:/publicacion?ID=" + idPublicacion;

        } catch (Exception e) {
            logger.error("Error al procesar el comentario: {}", e.getMessage(), e);
            model.addAttribute("error", "Error al procesar el comentario: " + e.getMessage());
            return "redirect:/publicacion?ID=" + idPublicacion;
        }
    }

    /**
     * Méthod para procesar la actualización de una publicación
     */
    @PostMapping("/publicacion/actualizar")
    public String actualizarPublicacion(
            @RequestParam Integer idPublicacion,
            @RequestParam String nuevoContenido,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        logger.info("Iniciando actualización de publicación ID: {}", idPublicacion);

        try {
            // Verificar que el usuario esté autenticado
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                logger.warn("Intento de actualizar publicación sin sesión iniciada");
                redirectAttributes.addFlashAttribute("error", "Debes iniciar sesión para realizar esta acción");
                return "redirect:/login";
            }

            // Recuperar la publicación
            Publicacion publicacion = publisrv.recuperarPorId(idPublicacion);
            if (publicacion == null) {
                logger.warn("Publicación no encontrada: {}", idPublicacion);
                redirectAttributes.addFlashAttribute("error", "La publicación no existe");
                return "redirect:/main";
            }

            // Verificar si el usuario es el autor o es administrador
            boolean esAutor = publicacion.getAutor() == usuarioActual.getId();
            boolean esAdmin = usuarioActual.isAdmin();

            if (!esAutor && !esAdmin) {
                logger.warn("Usuario {} sin permisos para editar publicación {}", usuarioActual.getUsername(), idPublicacion);
                redirectAttributes.addFlashAttribute("error", "No tienes permisos para modificar esta publicación");
                return "redirect:/publicacion?ID=" + idPublicacion;
            }

            // Validar el contenido
            if (nuevoContenido == null || nuevoContenido.trim().isEmpty()) {
                logger.warn("Contenido vacío en actualización de publicación {}", idPublicacion);
                redirectAttributes.addFlashAttribute("error", "El contenido no puede estar vacío");
                return "redirect:/publicacion?ID=" + idPublicacion;
            }

            // Actualizar la publicación
            boolean actualizado = publisrv.actualizarContenidoPublicacion(idPublicacion, nuevoContenido);

            if (actualizado) {
                logger.info("Publicación {} actualizada correctamente por usuario {}", idPublicacion, usuarioActual.getUsername());
                redirectAttributes.addFlashAttribute("mensaje", "Publicación actualizada correctamente");
            } else {
                logger.error("Error al actualizar publicación {}", idPublicacion);
                redirectAttributes.addFlashAttribute("error", "No se pudo actualizar la publicación");
            }

            return "redirect:/publicacion?ID=" + idPublicacion;

        } catch (Exception e) {
            logger.error("Error al actualizar publicación: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Error al actualizar la publicación: " + e.getMessage());
            return "redirect:/publicacion?ID=" + idPublicacion;
        }
    }

    /**
     * Método para eliminar una publicación
     *
     * @param idPublicacion      ID de la publicación a eliminar
     * @param session            Sesión del usuario
     * @param redirectAttributes Para enviar mensajes de éxito o error
     * @return Redirección a la página principal
     */
    @GetMapping("/publicacion/eliminar")
    public String borrarPublicacion(
            @RequestParam Integer idPublicacion,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        logger.info("Iniciando proceso de eliminación de publicación ID: {}", idPublicacion);

        try {
            // Verificar que el usuario esté autenticado
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                logger.warn("Intento de eliminar publicación sin sesión iniciada");
                redirectAttributes.addFlashAttribute("error", "Debes iniciar sesión para realizar esta acción");
                return "redirect:/login";
            }

            // Recuperar la publicación
            Publicacion publicacion = publisrv.recuperarPorId(idPublicacion);
            if (publicacion == null) {
                logger.warn("Publicación no encontrada: {}", idPublicacion);
                redirectAttributes.addFlashAttribute("error", "La publicación no existe");
                return "redirect:/main";
            }

            // Verificar si el usuario es el autor o es administrador
            boolean esAutor = publicacion.getAutor() == usuarioActual.getId();
            boolean esAdmin = usuarioActual.isAdmin();

            if (!esAutor && !esAdmin) {
                logger.warn("Usuario {} sin permisos para eliminar publicación {}", usuarioActual.getUsername(), idPublicacion);
                redirectAttributes.addFlashAttribute("error", "No tienes permisos para eliminar esta publicación");
                return "redirect:/publicacion?ID=" + idPublicacion;
            }

            // Llamar al método borrarPublicacion del servicio
            boolean eliminado = PublicacionSrv.borrarPublicacion(idPublicacion);

            if (eliminado) {
                logger.info("Publicación {} eliminada correctamente por usuario {}", idPublicacion, usuarioActual.getUsername());
                redirectAttributes.addFlashAttribute("mensaje", "Publicación eliminada correctamente");
                return "redirect:/main"; // Redirigir a la página principal
            } else {
                logger.error("Error al eliminar publicación {}", idPublicacion);
                redirectAttributes.addFlashAttribute("error", "No se pudo eliminar la publicación");
                return "redirect:/publicacion?ID=" + idPublicacion;
            }

        } catch (Exception e) {
            logger.error("Error al eliminar publicación: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Error al eliminar la publicación: " + e.getMessage());
            return "redirect:/main";
        }
    }
}