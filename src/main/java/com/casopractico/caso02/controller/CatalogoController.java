package com.casopractico.caso02.controller;

import com.casopractico.caso02.service.CategoriaPostreService;
import com.casopractico.caso02.service.PostreService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

@Controller
@RequiredArgsConstructor
public class CatalogoController {

    private final PostreService postreService;
    private final CategoriaPostreService categoriaPostreService;
    private final MessageSource messageSource;

    @GetMapping("/postres/catalogo")
    public String catalogo(@RequestParam(required = false) Integer idCategoria, Model model) {
        var postres = idCategoria == null
                ? postreService.listarPostres(true)
                : postreService.consultarActivosPorCategoria(idCategoria);
        model.addAttribute("postres", postres);
        model.addAttribute("idCategoriaActual", idCategoria);
        model.addAttribute("categorias", categoriaPostreService.listarCategorias(true));
        model.addAttribute("tituloPagina", messageSource.getMessage("plantilla.catalogo", null, Locale.getDefault()));
        return "/catalogo/listado";
    }


    @GetMapping("/consultas/postres")
    public String consultarPorPrecio(@RequestParam BigDecimal precioMinimo,
                                     @RequestParam BigDecimal precioMaximo, Model model) {
        try {
            model.addAttribute("postres", postreService.consultarDisponiblesPorRangoPrecio(precioMinimo, precioMaximo));
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorConsulta", true);
            model.addAttribute("error", messageSource.getMessage("consulta.error01", null, Locale.getDefault()));
        }
        model.addAttribute("precioMinimo", precioMinimo);
        model.addAttribute("precioMaximo", precioMaximo);
        model.addAttribute("categorias", categoriaPostreService.listarCategorias(true));
        model.addAttribute("tituloPagina", messageSource.getMessage("plantilla.catalogo", null, Locale.getDefault()));
        return "/catalogo/listado";
    }


    @GetMapping("/consultas/reporte")
    public String reporteVentas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            Model model) {
        if (fechaInicio != null && fechaFin != null) {
            try {
                model.addAttribute("reporte", postreService.generarReporteVentas(fechaInicio, fechaFin));
            } catch (IllegalArgumentException e) {
                model.addAttribute("error", messageSource.getMessage("consulta.error02", null, Locale.getDefault()));
            }
        }
        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);
        model.addAttribute("tituloPagina", messageSource.getMessage("plantilla.reporte", null, Locale.getDefault()));
        return "/catalogo/reporte";
    }
}
