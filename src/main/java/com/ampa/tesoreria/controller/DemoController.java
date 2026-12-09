package com.ampa.tesoreria.controller;

import com.ampa.tesoreria.service.DemoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DemoController {

    private final DemoService demoService;

    @GetMapping("/demo-expirada")
    public String demoExpirada(Model model) {
        model.addAttribute("diasDemo", demoService.getDiasRestantes());
        return "demo-expirada";
    }
}