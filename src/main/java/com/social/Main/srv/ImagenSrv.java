package com.social.Main.srv;

import com.social.Main.dao.ImagenDAO;
import com.social.Main.bo.*;

public class ImagenSrv {
    public static int InsertarImagen(byte[] imagen){ //Para añadir imagen a la base de datos
        int id = ImagenDAO.insertarImagen(imagen);
        return id;
    }

    public byte[] RecuperarImagenPorId(int id){
        byte[] imagen = ImagenDAO.getbyId(id);
        return imagen;
    }
}
