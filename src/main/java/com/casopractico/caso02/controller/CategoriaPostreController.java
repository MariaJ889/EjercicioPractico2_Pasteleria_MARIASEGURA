package com.casopractico.caso02.controller;

import com.casopractico.caso02.domain.CategoriaPostre;
import com.casopractico.caso02.service.CategoriaPostreService;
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
@RequestMapping("/categorias")
public class CategoriaPostreController {

    private final CategoriaPostreService categoriaPostreService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(Model model) {
        var categorias = categoriaPostreService.listarCategorias(false);
        model.addAttribute("categorias", categorias);
        model.addAttribute("totalCategorias", categorias.size());
        return "/categorias/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid CategoriaPostre categoriaPostre, BindingResult bindingResult,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("categoria.error04",null, Locale.getDefault()));
            return "redirect:/categorias/listado";
        }
        try {
            categoriaPostreService.guardarCategoria(categoriaPostre);
            redirectAttributes.addFlashAttribute("todoOk",messageSource.getMessage("mensaje.actualizado",null,Locale.getDefault()));
        } catch (DataIntegrityViolationException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error",messageSource.getMessage("categoria.error05",null,Locale.getDefault()));
        }
        return "redirect:/categorias/listado";
    }


    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idCategoria, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";
        try {
            categoriaPostreService.eliminarCategoria(idCategoria);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            detalle = "categoria.error01";
        } catch (IllegalStateException e) {
            titulo = "error";
            detalle = "categoria.error02";
        } catch (Exception e) {
            titulo = "error";
            detalle = "categoria.error03";
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(detalle, null, Locale.getDefault()));
        return "redirect:/categorias/listado";
    }

}
