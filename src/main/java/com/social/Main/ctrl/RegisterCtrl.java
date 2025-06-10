package com.social.Main.ctrl;

import com.social.Main.bo.*;
import com.social.Main.dao.ImagenDAO;
import com.social.Main.srv.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;

@Controller
public class RegisterCtrl {

    @Autowired
    private UsuarioSrv ususrv;

    @PostMapping("/register")
    public String RegistrarUsuario(String username, String password, String fullname, String email,
                                   String profileImage, HttpSession session, Model model){
        Long[] friendlistVacia = new Long[0];
        Usuario usuario = new Usuario(0,username,password,fullname,email,friendlistVacia,null,false);
        int nuevoUsuarioId = ususrv.crearUsuario(usuario);

        if (nuevoUsuarioId != 0){
            usuario = ususrv.RecuperarUsuarioPorId(nuevoUsuarioId);
            session.setAttribute("UsuarioActual", usuario);

            // Procesamos la imagen utilizando nuestra nueva función
            Imagen imagen = ImagenSrv.procesarImagen(profileImage);

            if (imagen != null) {
                boolean fotoperfil = ususrv.cambiarFotoPerfil(usuario.getId(), imagen);

                if (fotoperfil) {
                    System.out.println("Foto de perfil actualizada correctamente");
                } else {
                    System.out.println("No se pudo actualizar la foto de perfil");
                }
            }

            return "redirect:/main";
        }
        else{
            return "error";
        }
    }

    @RequestMapping("/registrarvista")
    public String showErrorPage() {
        return "register";
    }
}