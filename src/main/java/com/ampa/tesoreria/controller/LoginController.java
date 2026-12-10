package com.ampa.tesoreria.controller;

import com.ampa.tesoreria.dto.MovimientoCaja;
import com.ampa.tesoreria.model.Socio;
import com.ampa.tesoreria.model.enums.TipoActividad;
import com.ampa.tesoreria.repository.ActividadRepository;
import com.ampa.tesoreria.repository.SocioRepository;
import com.ampa.tesoreria.service.ContabilidadService;
import com.ampa.tesoreria.service.CursoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class LoginController {

    private final CursoService cursoService;
    private final SocioRepository socioRepository;
    private final ActividadRepository actividadRepository;
    private final ContabilidadService contabilidadService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String index(Model model) {
        try {
            var curso = cursoService.getCursoActivo();
            model.addAttribute("cursoActivo", curso);
            Long cursoId = curso.getId();

            // --- Socios ---
            List<Socio> socios = socioRepository.findByCursoId(cursoId);
            long numSocios = socios.size();
            BigDecimal totalSocios = socios.stream()
                    .map(s -> s.getCuotaImporte() != null ? s.getCuotaImporte() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            model.addAttribute("numSocios", numSocios);
            model.addAttribute("totalSocios", totalSocios);

            // --- Contabilidad (libro de caja del curso activo) ---
            List<MovimientoCaja> movimientos = contabilidadService.libroDeCaja(null, null);
            BigDecimal totalIngresos = contabilidadService.totalIngresos(movimientos);
            BigDecimal totalGastos = contabilidadService.totalGastos(movimientos);
            BigDecimal saldo = contabilidadService.saldoFinal(movimientos);
            model.addAttribute("totalIngresos", totalIngresos);
            model.addAttribute("totalGastos", totalGastos);
            model.addAttribute("saldo", saldo);

            // --- Actividades ---
            long numExtraescolares = actividadRepository
                    .findByCursoIdAndTipo(cursoId, TipoActividad.EXTRAESCOLAR).size();
            long numEscuelas = actividadRepository
                    .findByCursoIdAndTipo(cursoId, TipoActividad.ESCUELA).size();
            long numExtras = actividadRepository
                    .findByCursoIdAndTipo(cursoId, TipoActividad.EXTRA_ACTIVIDAD).size();
            model.addAttribute("numExtraescolares", numExtraescolares);
            model.addAttribute("numEscuelas", numEscuelas);
            model.addAttribute("numExtras", numExtras);

        } catch (IllegalStateException e) {
            model.addAttribute("cursoActivo", null);
            model.addAttribute("sinCurso", true);
        }
        return "index";
    }
}