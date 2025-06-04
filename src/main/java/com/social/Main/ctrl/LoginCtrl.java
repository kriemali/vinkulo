package com.social.Main.ctrl;

import org.springframework.ui.Model;
import com.social.Main.srv.*;
import com.social.Main.bo.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;


@Controller
@RequestMapping("/login")
public class LoginCtrl {

    @Autowired
    private UsuarioSrv ususrv;

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, HttpSession session, Model model) {
        boolean valido = ususrv.validarUsuario(username,password);
        if (valido){
            Usuario usuario = ususrv.RecuperarPorUsuario(username);
            session.setAttribute("UsuarioActual",usuario);
            return "Usuario : " + usuario.getUsername() + " ,ID: " + usuario.getId();
        }
        else{
            model.addAttribute("Error", "Usuario o clave invalidos");
            return "Usuario o clave invalidos.";
        }
    }
}
