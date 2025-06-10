package com.social.Main.ctrl;

import org.springframework.ui.Model;
import com.social.Main.srv.*;
import com.social.Main.bo.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.view.RedirectView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



@Controller
public class LoginCtrl {

    @Autowired
    private UsuarioSrv ususrv;

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, HttpSession session, Model model) {
        // Crear una instancia del logger para esta clase
        Logger logger = LoggerFactory.getLogger(this.getClass());

        logger.info("Intento de login para usuario: {}", username);

        boolean valido = ususrv.validarUsuario(username, password);

        if (valido) {
            Usuario usuario = ususrv.RecuperarPorUsuario(username);
            session.setAttribute("UsuarioActual", usuario);
            logger.info("Login exitoso para usuario: {}, ID: {}", usuario.getUsername(), usuario.getId());
            logger.info("Redirigiendo a la página de publicación");
            return "redirect:/main";
        } else {
            logger.warn("Intento de login fallido para usuario: {}", username);
            model.addAttribute("Error", "Usuario o clave invalidos");
            logger.info("Redirigiendo de nuevo a la página de login");
            return "index";
        }
    }

    @RequestMapping("/logout")
    public String logout(HttpSession session, Model model) {
        // Crear una instancia del logger para esta clase
        Logger logger = LoggerFactory.getLogger(this.getClass());

        // Obtener el usuario antes de eliminar la sesión para poder registrarlo
        Usuario usuario = (Usuario) session.getAttribute("UsuarioActual");

        if (usuario != null) {
            logger.info("Cierre de sesión para usuario: {}, ID: {}", usuario.getUsername(), usuario.getId());
        } else {
            logger.warn("Intento de cierre de sesión sin usuario en sesión");
        }

        // Eliminar usuario de la sesión
        session.removeAttribute("UsuarioActual");
        logger.info("Sesión finalizada correctamente");

        return "index";
    }
}

