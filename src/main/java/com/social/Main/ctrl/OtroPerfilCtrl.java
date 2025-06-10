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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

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
            }

            return "redirect:/otroperfil?id=" + idASeguir;

        } catch (Exception e) {
            logger.error("Error al seguir al usuario: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Error al seguir al usuario: " + e.getMessage());
            return "redirect:/main";
        }
    }
}