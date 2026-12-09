package com.hotelmanagement.dashboard;

import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class DashboardController {
    private final DashboardStore store;

    DashboardController(DashboardStore store) {
        this.store = store;
    }

    @GetMapping("/")
    String home(Model model) {
        model.addAttribute("modules", Module.ALL);
        return "dashboard/home";
    }

    @GetMapping("/modules/{slug}")
    String list(@PathVariable String slug, @RequestParam(defaultValue = "") String q,
                @RequestParam(defaultValue = "1") int page, Model model) {
        Module module = module(slug, model);
        String search = q.strip();
        if (search.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search is limited to 255 characters.");
        }
        model.addAttribute("q", search);
        model.addAttribute("results", store.list(module, search, page));
        return "dashboard/list";
    }

    @GetMapping("/modules/{slug}/{id}")
    String detail(@PathVariable String slug, @PathVariable int id, Model model) {
        Module module = module(slug, model);
        model.addAttribute("row", store.find(module, id));
        model.addAttribute("id", id);
        model.addAttribute("groups", store.linked(module, id));
        return "dashboard/detail";
    }

    @GetMapping("/modules/{slug}/new")
    String add(@PathVariable String slug, Model model) {
        return form(module(slug, model), null, Map.of(), model);
    }

    @GetMapping("/modules/{slug}/{id}/edit")
    String edit(@PathVariable String slug, @PathVariable int id, Model model) {
        Module module = module(slug, model);
        return form(module, id, store.find(module, id), model);
    }

    @PostMapping({"/modules/{slug}/new", "/modules/{slug}/{id}/edit"})
    String save(@PathVariable String slug, @PathVariable(required = false) Integer id,
                @RequestParam Map<String, String> values, Model model, RedirectAttributes redirect) {
        Module module = module(slug, model);
        try {
            store.save(module, id, values);
        } catch (IllegalArgumentException error) {
            model.addAttribute("error", error.getMessage());
            return form(module, id, values, model);
        } catch (DataIntegrityViolationException error) {
            model.addAttribute("error", "The record could not be saved. Check that the selected linked record still exists.");
            return form(module, id, values, model);
        }
        redirect.addFlashAttribute("status", id == null ? "Record added." : "Record updated.");
        return "redirect:/modules/" + slug;
    }

    @PostMapping("/modules/{slug}/{id}/delete")
    String delete(@PathVariable String slug, @PathVariable int id, Model model, RedirectAttributes redirect) {
        Module module = module(slug, model);
        try {
            store.delete(module, id);
        } catch (DataIntegrityViolationException error) {
            redirect.addFlashAttribute("error", "This record is still referenced by other records.");
            return "redirect:/modules/" + slug + "/" + id;
        }
        redirect.addFlashAttribute("status", "Record deleted.");
        return "redirect:/modules/" + slug;
    }

    private Module module(String slug, Model model) {
        Module module = Module.ALL.stream().filter(item -> item.slug().equals(slug)).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("module", module);
        return module;
    }

    private String form(Module module, Integer id, Map<String, ?> values, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("values", values);
        model.addAttribute("options", store.options(module));
        return "dashboard/form";
    }
}
