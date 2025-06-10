package com.social.Main.ctrl;

import com.social.Main.bo.*;
import com.social.Main.srv.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class MainCtrl {

    @Autowired
    private PublicacionSrv publicacionSrv;
    
    @Autowired
    private UsuarioSrv usuarioSrv;

    /**
     * Method que muestra la página principal con las publicaciones más recientes
     * @param model el modelo para pasar datos a la vista
     * @return la vista principal con las publicaciones
     */
    @RequestMapping("/main")
    public String mostrarPublicaciones(Model model) {
        try {
            // Obtener las publicaciones más recientes
            List<Publicacion> publicaciones = publicacionSrv.recuperarPublicaciones();
            
            // Crear un mapa para almacenar la información de los autores
            Map<Integer, Usuario> autoresInfo = new HashMap<>();
            
            // Recuperar la información de cada autor
            for (Publicacion publicacion : publicaciones) {
                int idAutor = publicacion.getAutor();
                
                // Solo recuperar el autor si no lo tenemos ya en el mapa
                if (!autoresInfo.containsKey(idAutor)) {
                    Usuario autor = usuarioSrv.RecuperarUsuarioPorId(idAutor);
                    if (autor != null) {
                        autoresInfo.put(idAutor, autor);
                    }
                }
            }
            
            // Añadir al modelo tanto las publicaciones como la información de los autores
            model.addAttribute("publicaciones", publicaciones);
            model.addAttribute("autoresInfo", autoresInfo);
            
            return "main";
        } catch (Exception e) {
            model.addAttribute("error", "Error al recuperar las publicaciones: " + e.getMessage());
            return "error"; // Página de error
        }
    }
}