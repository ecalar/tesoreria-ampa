package com.ampa.tesoreria.config;

import com.ampa.tesoreria.service.DemoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class DemoControllerAdvice {

    private final DemoService demoService;

    @ModelAttribute("demoActivada")
    public boolean demoActivada() {
        System.out.println("DemoControllerAdvice: demoActivada = " + demoService.isDemoActivada());
        return demoService.isDemoActivada() && !demoService.isDemoExpirada();
    }

    @ModelAttribute("demoDiasRestantes")
    public long demoDiasRestantes() {
        return demoService.getDiasRestantes();
    }

}