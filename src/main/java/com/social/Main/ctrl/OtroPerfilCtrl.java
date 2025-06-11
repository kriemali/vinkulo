package com.social.Main.ctrl;

import com.social.Main.bo.Publicacion;
import com.social.Main.bo.Usuario;
import com.social.Main.srv.ImagenSrv;
import com.social.Main.srv.PublicacionSrv;
import com.social.Main.srv.UsuarioSrv;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class OtroPerfilCtrl {
    @Autowired
    ImagenSrv imsrv;

    @Autowired
    UsuarioSrv ususrv;
    
    @Autowired
    PublicacionSrv publisrv;
    
    private static final Logger logger = LoggerFactory.getLogger(OtroPerfilCtrl.class);
    
    @RequestMapping("/otroperfil")
    public String index(@RequestParam int id, HttpSession session, Model model) {
        try {
            // Obtener usuario a mostrar
            Usuario usuario = ususrv.RecuperarUsuarioPorId(id);
            if (usuario == null) {
                model.addAttribute("error", "Usuario no encontrado");
                return "error";
            }
            
            model.addAttribute("usuario", usuario);

            // Verificar si el usuario actual está autenticado
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual != null) {
                // Verificar si ya sigue al usuario
                Long[] listaAmigos = usuarioActual.getFriendlist();
                boolean yaSigue = false;

                if (listaAmigos != null) {
                    for (Long idAmigo : listaAmigos) {
                        if (idAmigo != null && idAmigo.equals(Long.valueOf(id))) {
                            yaSigue = true;
                            break;
                        }
                    }
                }

                model.addAttribute("yaSigue", yaSigue);
                model.addAttribute("esMiPerfil", usuarioActual.getId() == id);
                
                // Verificar si el usuario actual es administrador
                boolean esAdmin = usuarioActual.isAdmin();
                model.addAttribute("esAdmin", esAdmin);
            } else {
                model.addAttribute("yaSigue", false);
                model.addAttribute("esMiPerfil", false);
                model.addAttribute("esAdmin", false);
            }
            
            // Recuperar las publicaciones del usuario
            List<Publicacion> publicacionesUsuario = publisrv.RecuperarPorAutor(id);
            
            // Ordenar las publicaciones por fecha de creación (más recientes primero)
            if (publicacionesUsuario != null && !publicacionesUsuario.isEmpty()) {
                publicacionesUsuario.sort((p1, p2) -> {
                    if (p1.getF_creacion() == null) return 1;
                    if (p2.getF_creacion() == null) return -1;
                    return p2.getF_creacion().compareTo(p1.getF_creacion());
                });
                
                logger.info("Se encontraron {} publicaciones para el usuario ID: {}", 
                        publicacionesUsuario.size(), id);
            } else {
                logger.info("No se encontraron publicaciones para el usuario ID: {}", id);
            }
            
            model.addAttribute("publicaciones", publicacionesUsuario);
            
            /*// Recuperar seguidores
            List<Usuario> seguidores = ususrv.obtenerSeguidores(id);
            model.addAttribute("seguidores", seguidores);*/

            return "otroperfil";
        } catch (Exception e) {
            logger.error("Error al recuperar el perfil: {}", e.getMessage(), e);
            model.addAttribute("error", "Error al recuperar el perfil: " + e.getMessage());
            return "error";
        }
    }

    @RequestMapping("/otroperfil/seguir")
    public String seguir(@RequestParam Integer idASeguir, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        try {
            // Verificar que el usuario esté autenticado
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                redirectAttributes.addFlashAttribute("error", "Debes iniciar sesión para seguir a un usuario");
                return "redirect:/login";
            }
            
            int idUsuarioActual = usuarioActual.getId();

            // Verificar que no intente seguirse a sí mismo
            if (idUsuarioActual == idASeguir) {
                redirectAttributes.addFlashAttribute("error", "No puedes seguirte a ti mismo");
                return "redirect:/otroperfil?id=" + idASeguir;
            }

            // Verificar si ya sigue al usuario
            Long[] listaAmigos = usuarioActual.getFriendlist();
            boolean yaSigue = false;

            if (listaAmigos != null) {
                for (Long idAmigo : listaAmigos) {
                    if (idAmigo != null && idAmigo.equals(Long.valueOf(idASeguir))) {
                        yaSigue = true;
                        break;
                    }
                }
            }

            if (yaSigue) {
                redirectAttributes.addFlashAttribute("error", "Ya sigues a este usuario");
            } else {
                // Seguir al usuario
                ususrv.SeguirPersona(idUsuarioActual, idASeguir);
                redirectAttributes.addFlashAttribute("mensaje", "Ahora sigues a este usuario");
                Usuario usuarioActualizado = ususrv.RecuperarUsuarioPorId(usuarioActual.getId());
                session.setAttribute("UsuarioActual",usuarioActualizado);
            }

            return "redirect:/otroperfil?id=" + idASeguir;

        } catch (Exception e) {
            logger.error("Error al seguir al usuario: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Error al seguir al usuario: " + e.getMessage());
            return "redirect:/main";
        }
    }

    @PostMapping("/otroperfil/eliminar")
    public String eliminarUsuario(
            @RequestParam("userId") int userId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {
            // Verificar que el usuario actual es administrador
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null || !usuarioActual.isAdmin()) {
                redirectAttributes.addFlashAttribute("error", "No tienes permisos para realizar esta acción");
                return "redirect:/main";
            }

            // Obtener el usuario a eliminar
            Usuario usuarioEliminar = ususrv.RecuperarUsuarioPorId(userId);
            if (usuarioEliminar == null) {
                redirectAttributes.addFlashAttribute("error", "Usuario no encontrado");
                return "redirect:/main";
            }

            // Impedir eliminar al usuario actual
            if (usuarioEliminar.getId() == usuarioActual.getId()) {
                redirectAttributes.addFlashAttribute("error", "No puedes eliminar tu propia cuenta desde esta sección");
                return "redirect:/otroperfil?id=" + userId;
            }

            // Eliminar usuario
            ususrv.BorrarUsuario(userId);

            redirectAttributes.addFlashAttribute("mensaje", "Usuario eliminado correctamente");
            return "redirect:/main";

        } catch (Exception e) {
            logger.error("Error al eliminar el usuario: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Error al eliminar el usuario: " + e.getMessage());
            return "redirect:/otroperfil?id=" + userId;
        }
    }

    @PostMapping("/otroperfil/editar")
    public String editarPerfil(
            @RequestParam(required = true) Integer userId,
            @RequestParam(required = false) String fullname,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String password,
            @RequestParam(required = false) String confirmPassword,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        logger.info("Iniciando proceso de edición de perfil de otro usuario");

        try {
            // Obtener el usuario actual (administrador)
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                logger.error("Intento de editar perfil sin sesión iniciada");
                redirectAttributes.addFlashAttribute("error", "Debes iniciar sesión para editar perfiles");
                return "redirect:/login";
            }

            // Verificar que el usuario actual es administrador
            if (!usuarioActual.isAdmin()) {
                logger.error("Usuario sin privilegios intentando editar perfil ajeno: {}", usuarioActual.getId());
                redirectAttributes.addFlashAttribute("error", "No tienes permisos para editar este perfil");
                return "redirect:/otroperfil?id=" + userId;
            }

            // Obtener el usuario a editar
            Usuario usuarioEditar = ususrv.RecuperarUsuarioPorId(userId);
            if (usuarioEditar == null) {
                logger.error("Usuario a editar no encontrado: {}", userId);
                redirectAttributes.addFlashAttribute("error", "Usuario no encontrado");
                return "redirect:/main";
            }

            // Crear mapa para almacenar los campos a actualizar
            Map<String, Object> camposActualizar = new HashMap<>();

            // Validar y añadir campos al mapa
            if (fullname != null && !fullname.trim().isEmpty()) {
                logger.debug("Actualizando nombre completo a: {}", fullname);
                camposActualizar.put("fullname", fullname.trim());
            }

            if (username != null && !username.trim().isEmpty()) {
                // Validar que el username no contenga espacios
                if (username.contains(" ")) {
                    logger.warn("Nombre de usuario con espacios no permitido: {}", username);
                    redirectAttributes.addFlashAttribute("error", "El nombre de usuario no puede contener espacios");
                    return "redirect:/otroperfil?id=" + userId;
                }
                
                // Verificar que el username no esté en uso por otro usuario
                Usuario usuarioExistente = ususrv.RecuperarPorUsuario(username.trim());
                if (usuarioExistente != null && usuarioExistente.getId() != userId) {
                    logger.warn("Nombre de usuario ya en uso: {}", username);
                    redirectAttributes.addFlashAttribute("error", "El nombre de usuario ya está en uso");
                    return "redirect:/otroperfil?id=" + userId;
                }
                
                logger.debug("Actualizando nombre de usuario a: {}", username);
                camposActualizar.put("username", username.trim());
            }

            if (email != null && !email.trim().isEmpty()) {
                // Validar formato de email básico
                if (!email.contains("@") || !email.contains(".")) {
                    logger.warn("Formato de email inválido: {}", email);
                    redirectAttributes.addFlashAttribute("error", "El formato del email no es válido");
                    return "redirect:/otroperfil?id=" + userId;
                }

                logger.debug("Actualizando email a: {}", email);
                camposActualizar.put("email", email.trim());
            }

            // Verificar si se desea cambiar la contraseña
            if (password != null && !password.trim().isEmpty()) {
                // Validar que la contraseña de confirmación coincida
                if (confirmPassword == null || !password.equals(confirmPassword)) {
                    logger.warn("Las contraseñas no coinciden");
                    redirectAttributes.addFlashAttribute("error", "Las contraseñas no coinciden");
                    return "redirect:/otroperfil?id=" + userId;
                }

                // Validar longitud mínima de contraseña
                if (password.length() < 6) {
                    logger.warn("Contraseña demasiado corta");
                    redirectAttributes.addFlashAttribute("error", "La contraseña debe tener al menos 6 caracteres");
                    return "redirect:/otroperfil?id=" + userId;
                }

                logger.debug("Actualizando contraseña");
                camposActualizar.put("password", password);
            }

            // Verificar que haya al menos un campo para actualizar
            if (camposActualizar.isEmpty()) {
                logger.warn("No se proporcionaron datos para actualizar");
                redirectAttributes.addFlashAttribute("error", "No se ha realizado ningún cambio");
                return "redirect:/otroperfil?id=" + userId;
            }

            // Actualizar el perfil del usuario
            boolean actualizado = ususrv.actualizarPerfil(userId, camposActualizar);

            if (actualizado) {
                logger.info("Perfil actualizado correctamente para el usuario ID: {} por administrador: {}", 
                    userId, usuarioActual.getId());
            redirectAttributes.addFlashAttribute("mensaje", "Perfil actualizado correctamente");
        } else {
            logger.error("Error al actualizar el perfil del usuario ID: {}", userId);
            redirectAttributes.addFlashAttribute("error", "No se pudo actualizar el perfil");
        }

        return "redirect:/otroperfil?id=" + userId;

    } catch (Exception e) {
        logger.error("Error al procesar la edición del perfil: {}", e.getMessage(), e);
        redirectAttributes.addFlashAttribute("error", "Error al actualizar el perfil: " + e.getMessage());
        return "redirect:/otroperfil?id=" + userId;
    }
}
}