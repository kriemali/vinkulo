package com.social.Main.ctrl;

import com.social.Main.bo.Comentario;
import com.social.Main.bo.Respuesta;
import com.social.Main.bo.Usuario;
import com.social.Main.dao.ComentarioDAO;
import com.social.Main.dao.RespuestaDAO;
import com.social.Main.srv.ComentarioSrv;
import com.social.Main.srv.RespuestaSrv;
import com.social.Main.srv.UsuarioSrv;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ComentarioCtrl {
    
    private static final Logger logger = LoggerFactory.getLogger(ComentarioCtrl.class);
    
    @Autowired
    private UsuarioSrv usuarioSrv;
    
    @Autowired
    private ComentarioSrv comentarioSrv;
    
    /**
     * Muestra la página de detalle de un comentario con sus respuestas
     */
    @GetMapping("/comentario")
    public String verComentario(@RequestParam Integer id, Model model, HttpSession session) {
        try {
            // Verificar que el usuario esté autenticado
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                model.addAttribute("error", "Debes iniciar sesión para ver el comentario");
                return "error";
            }
            
            // Recuperar el comentario
            Comentario comentario = ComentarioDAO.getbyId(id);
            if (comentario == null) {
                model.addAttribute("error", "El comentario solicitado no existe");
                return "error";
            }
            
            // Recuperar información del autor del comentario
            Usuario autorComentario = usuarioSrv.RecuperarUsuarioPorId(comentario.getAutor());
            
            // Recuperar respuestas del comentario
            List<Respuesta> respuestas = recuperarRespuestas(comentario);
            
            // Crear mapa para almacenar información de los autores de las respuestas
            Map<Integer, Usuario> autoresRespuestas = new HashMap<>();
            
            // Recuperar información de cada autor de respuesta
            if (respuestas != null && !respuestas.isEmpty()) {
                for (Respuesta respuesta : respuestas) {
                    int autorId = respuesta.getAutor();
                    // Evitar duplicados en la búsqueda de la base de datos
                    if (!autoresRespuestas.containsKey(autorId)) {
                        Usuario autorRespuesta = usuarioSrv.RecuperarUsuarioPorId(autorId);
                        if (autorRespuesta != null) {
                            autoresRespuestas.put(autorId, autorRespuesta);
                        }
                    }
                }
            }
            
            // Añadir toda la información al modelo
            model.addAttribute("comentario", comentario);
            model.addAttribute("autorComentario", autorComentario);
            model.addAttribute("respuestas", respuestas);
            model.addAttribute("autoresRespuestas", autoresRespuestas);
            model.addAttribute("idPublicacion", comentario.getPublicacion());
            
            return "comentario";
        } catch (Exception e) {
            logger.error("Error al procesar la solicitud de comentario: {}", e.getMessage(), e);
            model.addAttribute("error", "Ocurrió un error al procesar la solicitud: " + e.getMessage());
            return "error";
        }
    }
    
    /**
     * Procesa una nueva respuesta a un comentario
     */
    @PostMapping("/comentario/responder")
    public String responderComentario(@RequestParam Integer idComentario, 
                                     @RequestParam String contenidoRespuesta,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        try {
            // Verificar que el usuario esté autenticado
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                redirectAttributes.addFlashAttribute("error", "Debes iniciar sesión para responder al comentario");
                return "redirect:/comentario?id=" + idComentario;
            }
            
            // Verificar que el comentario existe
            Comentario comentario = ComentarioDAO.getbyId(idComentario);
            if (comentario == null) {
                redirectAttributes.addFlashAttribute("error", "El comentario al que intentas responder no existe");
                return "redirect:/main";
            }
            
            // Validar el contenido de la respuesta
            if (contenidoRespuesta == null || contenidoRespuesta.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "La respuesta no puede estar vacía");
                return "redirect:/comentario?id=" + idComentario;
            }
            
            // Crear el objeto Respuesta
            Respuesta nuevaRespuesta = new Respuesta(0,usuarioActual.getId(),idComentario,contenidoRespuesta,null);
            
            // Llamar al servicio para guardar la respuesta
            boolean respuestaCreada = RespuestaSrv.Responder(idComentario, nuevaRespuesta);
            
            if (respuestaCreada) {
                logger.info("Respuesta creada exitosamente por el usuario ID: {} al comentario ID: {}",
                        usuarioActual.getId(), idComentario);
                redirectAttributes.addFlashAttribute("mensaje", "Respuesta agregada con éxito");
            } else {
                logger.error("Error al crear la respuesta al comentario ID: {}", idComentario);
                redirectAttributes.addFlashAttribute("error", "No se pudo agregar la respuesta");
            }
            
            return "redirect:/comentario?id=" + idComentario;
            
        } catch (Exception e) {
            logger.error("Error al procesar la respuesta: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Error al procesar la respuesta: " + e.getMessage());
            return "redirect:/comentario?id=" + idComentario;
        }
    }
    
    /**
     * Método auxiliar para recuperar las respuestas de un comentario
     */
    private List<Respuesta> recuperarRespuestas(Comentario comentario) {
        List<Respuesta> respuestas = new ArrayList<>();
        
        if (comentario.getRespuestas() != null && comentario.getRespuestas().length > 0) {
            for (Long idRespuesta : comentario.getRespuestas()) {
                if (idRespuesta != null) {
                    Respuesta respuesta = RespuestaDAO.getbyId(idRespuesta.intValue());
                    if (respuesta != null) {
                        respuestas.add(respuesta);
                    }
                }
            }
        }
        
        return respuestas;
    }
    
    /**
     * Procesa la solicitud para borrar un comentario
     */
    @PostMapping("/comentario/borrar")
    public String borrarComentario(@RequestParam Integer idComentario,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        try {
            // Verificar que el usuario esté autenticado
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                redirectAttributes.addFlashAttribute("error", "Debes iniciar sesión para realizar esta acción");
                return "redirect:/main";
            }
            
            // Verificar que el comentario existe
            Comentario comentario = ComentarioDAO.getbyId(idComentario);
            if (comentario == null) {
                redirectAttributes.addFlashAttribute("error", "El comentario que intentas borrar no existe");
                return "redirect:/main";
            }
            
            // Verificar que el usuario actual es el autor del comentario
            if (usuarioActual.getId() != comentario.getAutor() && !usuarioActual.isAdmin()) {
                redirectAttributes.addFlashAttribute("error", "Solo el autor puede borrar este comentario");
                return "redirect:/comentario?id=" + idComentario;
            }
            
            // Guardar el ID de la publicación antes de borrar para redireccionar después
            int idPublicacion = comentario.getPublicacion();
            
            // Llamar al servicio para borrar el comentario y todas sus respuestas
            boolean comentarioBorrado = ComentarioSrv.borrarComentario(idComentario);
            
            if (comentarioBorrado) {
                logger.info("Comentario ID: {} borrado exitosamente por el usuario ID: {}", 
                        idComentario, usuarioActual.getId());
                redirectAttributes.addFlashAttribute("mensaje", "Comentario borrado con éxito");
            } else {
                logger.error("Error al borrar el comentario ID: {}", idComentario);
                redirectAttributes.addFlashAttribute("error", "No se pudo borrar el comentario");
                return "redirect:/comentario?id=" + idComentario;
            }
            
            // Redireccionar a la publicación después de borrar el comentario
            return "redirect:/publicacion?ID=" + idPublicacion;
            
        } catch (Exception e) {
            logger.error("Error al procesar la solicitud de borrado: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Error al procesar la solicitud: " + e.getMessage());
            return "redirect:/main";
        }
    }
}