package com.ampa.tesoreria.config;

import com.ampa.tesoreria.service.DemoService;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class DemoFilter implements Filter {

    private final DemoService demoService;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String uri = req.getRequestURI();

        // Excluir recursos estáticos y la propia página de demo expirada
        boolean esRecursoEstatico = uri.startsWith("/css") || uri.startsWith("/js")
                || uri.startsWith("/webjars") || uri.equals("/favicon.ico")
                || uri.startsWith("/demo-expirada") || uri.startsWith("/login");

        if (!esRecursoEstatico && demoService.isDemoActivada() && demoService.isDemoExpirada()) {
            res.sendRedirect(req.getContextPath() + "/demo-expirada");
            return;
        }

        chain.doFilter(request, response);
    }
}