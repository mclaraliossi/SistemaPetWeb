package br.com.petweb.petweb.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
@Controller
@RequestMapping("/area-usuarios")
public class AreaUsuarioController {

    @GetMapping("/area")
    public String areaUsuario() {
        return "usuario/areaUsuario";
    }
}

