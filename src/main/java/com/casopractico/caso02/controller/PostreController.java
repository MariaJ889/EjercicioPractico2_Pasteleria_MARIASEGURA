package com.casopractico.caso02.controller;

import com.casopractico.caso02.domain.Postre;
import com.casopractico.caso02.service.CategoriaPostreService;
import com.casopractico.caso02.service.PostreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@RequiredArgsConstructor
@RequestMapping("/postres")
public class PostreController {

    private final PostreService postreService;
    private final MessageSource messageSource;
    private final CategoriaPostreService categoriaPostreService;

    @GetMapping("/listado")
    public String listado(Model model) {
        var postres = postreService.listarPostres(false);
        model.addAttribute("postres", postres);
        model.addAttribute("totalPostres", postres.size());
        var categorias = categoriaPostreService.listarCategorias(true);
        model.addAttribute("categorias", categorias);
        return "/postres/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Postre postre, BindingResult bindingResult,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("postre.error04",null, Locale.getDefault()));
            return "redirect:/postres/listado";
        }
        try {
            postreService.guardarPostre(postre);
            redirectAttributes.addFlashAttribute("todoOk",messageSource.getMessage("mensaje.actualizado",null,Locale.getDefault()));
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",messageSource.getMessage("postre.error05",null,Locale.getDefault()));
        }
        return "redirect:/postres/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idPostre, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";
        try {
            postreService.eliminarPostre(idPostre);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            detalle = "postre.error01";
        } catch (IllegalStateException e) {
            titulo = "error";
            detalle = "postre.error02";
        } catch (Exception e) {
            titulo = "error";
            detalle = "postre.error03";
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(detalle, null, Locale.getDefault()));
        return "redirect:/postres/listado";
    }

}
