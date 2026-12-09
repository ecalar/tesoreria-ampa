package com.ampa.tesoreria.controller;

import com.ampa.tesoreria.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class RootController {

    private final UsuarioService usuarioService;

    @GetMapping("/root")
    @PreAuthorize("hasRole('ROOT')")
    public String panelRoot(Model model) {
        model.addAttribute("usuarios", usuarioService.listarUsuariosNoRoot());
        return "root/panel";
    }

    @PostMapping("/root/resetear-password")
    @PreAuthorize("hasRole('ROOT')")
    public String resetearPassword(@RequestParam String username,
                                   @RequestParam String nuevaPassword,
                                   RedirectAttributes redirectAttributes) {
        try {
            usuarioService.cambiarPassword(username, nuevaPassword);
            redirectAttributes.addFlashAttribute("mensaje",
                    "Contraseña de " + username + " actualizada correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/root";
    }
}