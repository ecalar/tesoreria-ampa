package com.ampa.tesoreria.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class DemoService {

    @Value("${demo.activada:false}")
    private boolean demoActivada;

    @Value("${demo.dias:7}")
    private int diasDemo;

    private static final String FICHERO_INSTALACION = "data/demo-instalacion.txt";

    /** ¿Está activada la demo? */
    public boolean isDemoActivada() {
        return demoActivada;
    }

    /** ¿Ha expirado la demo? */
    public boolean isDemoExpirada() {
        if (!demoActivada) return false;
        LocalDateTime instalacion = getFechaInstalacion();
        if (instalacion == null) return false;
        return LocalDateTime.now().isAfter(instalacion.plusDays(diasDemo));
    }

    /** Días que quedan de demo (0 si expirada) */
    public long getDiasRestantes() {
        if (!demoActivada) return 0;
        LocalDateTime instalacion = getFechaInstalacion();
        if (instalacion == null) return diasDemo;
        long dias = ChronoUnit.DAYS.between(LocalDateTime.now(), instalacion.plusDays(diasDemo));
        return Math.max(0, dias);
    }

    /** Devuelve la fecha de instalación o null si no existe */
    public LocalDateTime getFechaInstalacion() {
        try {
            Path path = Paths.get(FICHERO_INSTALACION);
            if (!Files.exists(path)) return null;
            String contenido = Files.readString(path).trim();
            return LocalDateTime.parse(contenido);
        } catch (Exception e) {
            log.warn("No se pudo leer la fecha de instalación: {}", e.getMessage());
            return null;
        }
    }

    /** Guarda la fecha de instalación (solo la primera vez) */
    public void inicializarSiNecesario() {
        if (!demoActivada) return;
        try {
            Path path = Paths.get(FICHERO_INSTALACION);
            if (Files.exists(path)) return;
            Files.createDirectories(path.getParent());
            Files.writeString(path, LocalDateTime.now().toString());
            log.info("Fecha de instalación de la demo guardada: {}", LocalDateTime.now());
        } catch (IOException e) {
            log.error("No se pudo guardar la fecha de instalación: {}", e.getMessage());
        }
    }
}