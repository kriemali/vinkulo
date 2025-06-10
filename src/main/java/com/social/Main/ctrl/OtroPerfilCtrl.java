package com.social.Main.ctrl;

import com.social.Main.bo.Usuario;
import com.social.Main.srv.ImagenSrv;
import com.social.Main.srv.UsuarioSrv;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class OtroPerfilCtrl {
    @Autowired
    ImagenSrv imsrv;

    @Autowired
    UsuarioSrv ususrv;
    @RequestMapping("/otroperfil")
    public String index(@RequestParam int id, HttpSession session, Model model) {
        try {
            // Obtener usuario a mostrar
            Usuario usuario = ususrv.RecuperarUsuarioPorId(id);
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
            } else {
                model.addAttribute("yaSigue", false);
                model.addAttribute("esMiPerfil", false);
            }

            return "otroperfil";
        } catch (Exception e) {
            model.addAttribute("error", "Error al recuperar el perfil: " + e.getMessage());
            return "error";
        }
    }

    @RequestMapping("/otroperfil/seguir")
    public String seguir(@RequestParam Integer idASeguir, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        try {
            // Verificar que el usuario esté autenticado
            Usuario usuarioActual = (Usuario) session.getAttribute("UsuarioActual");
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
            redirectAttributes.addFlashAttribute("error", "Error al seguir al usuario: " + e.getMessage());
            return "redirect:/main";
        }
    }
}
