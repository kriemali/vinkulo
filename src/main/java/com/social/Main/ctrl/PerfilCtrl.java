package com.social.Main.ctrl;

import com.social.Main.bo.*;
import com.social.Main.srv.*;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class PerfilCtrl {

    @Autowired
    ImagenSrv imsrv;
    
    @Autowired
    PublicacionSrv publisrv;
    
    @Autowired
    UsuarioSrv ususrv;

    private static final Logger logger = LoggerFactory.getLogger(PerfilCtrl.class);

    @RequestMapping("/perfil")
    public String index(HttpSession session, Model model){
        Usuario usuarioarecuperar = (Usuario) session.getAttribute("UsuarioActual");
        Usuario usuario = ususrv.RecuperarUsuarioPorId(usuarioarecuperar.getId());
        model.addAttribute("usuario", usuario);
        // Recuperar las publicaciones del usuario utilizando RecuperarPorAutor
        List<Publicacion> publicacionesUsuario = publisrv.RecuperarPorAutor(usuario.getId());

        // Ordenar las publicaciones por fecha de creación (más recientes primero)
        if (publicacionesUsuario != null && !publicacionesUsuario.isEmpty()) {
            publicacionesUsuario.sort((p1, p2) -> {
                if (p1.getF_creacion() == null) return 1;
                if (p2.getF_creacion() == null) return -1;
                return p2.getF_creacion().compareTo(p1.getF_creacion());
            });

            logger.info("Se encontraron {} publicaciones para el usuario ID: {}",
                    publicacionesUsuario.size(), usuario.getId());
        } else {
            logger.info("No se encontraron publicaciones para el usuario ID: {}",
                    usuario.getId());
        }

        model.addAttribute("publicaciones", publicacionesUsuario);

        /*// Recuperar los seguidores del usuario
        List<Usuario> seguidores = ususrv.obtenerSeguidores(usuario.getId());
        model.addAttribute("seguidores", seguidores);*/

        return "perfil";
    }
    
    @PostMapping("/perfil/editar")
    public String editarPerfil(
            @RequestParam(required = false) String fullname,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String password,
            @RequestParam(required = false) String confirmPassword,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        
        logger.info("Iniciando proceso de edición de perfil");
        
        try {
            // Obtener el usuario actual
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                logger.error("Intento de editar perfil sin sesión iniciada");
                redirectAttributes.addFlashAttribute("error", "Debes iniciar sesión para editar tu perfil");
                return "redirect:/login";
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
                    return "redirect:/perfil";
                }
                logger.debug("Actualizando nombre de usuario a: {}", username);
                camposActualizar.put("username", username.trim());
            }
            
            if (email != null && !email.trim().isEmpty()) {
                // Validar formato de email básico
                if (!email.contains("@") || !email.contains(".")) {
                    logger.warn("Formato de email inválido: {}", email);
                    redirectAttributes.addFlashAttribute("error", "El formato del email no es válido");
                    return "redirect:/perfil";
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
                    return "redirect:/perfil";
                }
                
                // Validar longitud mínima de contraseña
                if (password.length() < 6) {
                    logger.warn("Contraseña demasiado corta");
                    redirectAttributes.addFlashAttribute("error", "La contraseña debe tener al menos 6 caracteres");
                    return "redirect:/perfil";
                }
                
                logger.debug("Actualizando contraseña");
                camposActualizar.put("password", password);
            }
            
            // Verificar que haya al menos un campo para actualizar
            if (camposActualizar.isEmpty()) {
                logger.warn("No se proporcionaron datos para actualizar");
                redirectAttributes.addFlashAttribute("error", "No se ha realizado ningún cambio");
                return "redirect:/perfil";
            }
            
            // Actualizar el perfil del usuario
            boolean actualizado = ususrv.actualizarPerfil(usuarioActual.getId(), camposActualizar);
            
            if (actualizado) {
                logger.info("Perfil actualizado correctamente para el usuario ID: {}", usuarioActual.getId());
                
                // Actualizar la sesión con los nuevos datos del usuario
                Usuario usuarioActualizado = ususrv.RecuperarUsuarioPorId(usuarioActual.getId());
                session.setAttribute("UsuarioActual", usuarioActualizado);
                
                redirectAttributes.addFlashAttribute("mensaje", "Perfil actualizado correctamente");
            } else {
                logger.error("Error al actualizar el perfil del usuario ID: {}", usuarioActual.getId());
                redirectAttributes.addFlashAttribute("error", "No se pudo actualizar el perfil");
            }
            
            return "redirect:/perfil";
            
        } catch (Exception e) {
            logger.error("Error al procesar la edición del perfil: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el perfil: " + e.getMessage());
            return "redirect:/perfil";
        }
    }
    
    @PostMapping("/perfil/cambiarfoto")
    public String cambiarFotoPerfil(
            @RequestParam("nuevaFoto") MultipartFile nuevaFoto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        
        logger.info("Iniciando proceso de cambio de foto de perfil");
        
        try {
            // Obtener el usuario actual
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            if (usuarioActual == null) {
                logger.error("Intento de cambiar foto sin sesión iniciada");
                redirectAttributes.addFlashAttribute("error", "Debes iniciar sesión para cambiar tu foto de perfil");
                return "redirect:/login";
            }
            
            // Validar la imagen
            if (nuevaFoto.isEmpty()) {
                logger.warn("No se ha seleccionado ninguna imagen");
                redirectAttributes.addFlashAttribute("error", "Debes seleccionar una imagen");
                return "redirect:/perfil";
            }
            
            // Comprobar el tipo de archivo
            String contentType = nuevaFoto.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                logger.warn("Tipo de archivo no permitido: {}", contentType);
                redirectAttributes.addFlashAttribute("error", "Solo se permiten archivos de imagen");
                return "redirect:/perfil";
            }
            
            // Comprobar el tamaño del archivo (máximo 5MB)
            if (nuevaFoto.getSize() > 5 * 1024 * 1024) {
                logger.warn("Archivo demasiado grande: {} bytes", nuevaFoto.getSize());
                redirectAttributes.addFlashAttribute("error", "La imagen no puede superar los 5MB");
                return "redirect:/perfil";
            }
            
            // Convertir la imagen a base64
            byte[] bytes = nuevaFoto.getBytes();
            String base64 = Base64.getEncoder().encodeToString(bytes);
            
            // Crear objeto Imagen
            Imagen imagen = new Imagen(0,bytes);
            
            // Actualizar la foto de perfil
            boolean actualizado = ususrv.cambiarFotoPerfil(usuarioActual.getId(), imagen);
            
            if (actualizado) {
                logger.info("Foto de perfil actualizada correctamente para el usuario ID: {}", usuarioActual.getId());
                
                // Actualizar la sesión con los nuevos datos del usuario
                Usuario usuarioActualizado = ususrv.RecuperarUsuarioPorId(usuarioActual.getId());
                session.setAttribute("UsuarioActual", usuarioActualizado);
                
                redirectAttributes.addFlashAttribute("mensaje", "Foto de perfil actualizada correctamente");
            } else {
                logger.error("Error al actualizar la foto de perfil del usuario ID: {}", usuarioActual.getId());
                redirectAttributes.addFlashAttribute("error", "No se pudo actualizar la foto de perfil");
            }
            
            return "redirect:/perfil";
            
        } catch (IOException e) {
            logger.error("Error al procesar la imagen: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Error al procesar la imagen: " + e.getMessage());
            return "redirect:/perfil";
        } catch (Exception e) {
            logger.error("Error al cambiar la foto de perfil: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Error al cambiar la foto de perfil: " + e.getMessage());
            return "redirect:/perfil";
        }
    }
    
    @PostMapping("/perfil/eliminar")
    public String eliminarCuenta(HttpSession session, RedirectAttributes redirectAttributes) {
        logger.info("Iniciando proceso de eliminación de cuenta");
        
        try {
            // Obtener el usuario actual
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
            int idUsuario = usuarioActual.getId();
            logger.warn("Eliminando cuenta del usuario ID: {}, username: {}", idUsuario, usuarioActual.getUsername());
            
            // Llamar al servicio para eliminar el usuario
            boolean eliminado = ususrv.BorrarUsuario(idUsuario);
            
            if (eliminado) {
                logger.info("Cuenta eliminada correctamente para el usuario ID: {}", idUsuario);
                
                // Redirigir al login con mensaje
                redirectAttributes.addFlashAttribute("mensaje", "Tu cuenta ha sido eliminada correctamente");
                return "redirect:/logout";
            } else {
                logger.error("Error al eliminar la cuenta del usuario ID: {}", idUsuario);
                redirectAttributes.addFlashAttribute("error", "No se pudo eliminar la cuenta. Inténtalo de nuevo más tarde.");
                return "redirect:/perfil";
            }
            
        } catch (Exception e) {
            logger.error("Error al procesar la eliminación de la cuenta: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Error al eliminar la cuenta: " + e.getMessage());
            return "redirect:/perfil";
        }
    }
}