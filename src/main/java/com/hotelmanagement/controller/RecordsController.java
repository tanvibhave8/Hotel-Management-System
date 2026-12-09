package com.hotelmanagement.controller;

import com.hotelmanagement.dashboard.DashboardStore;
import com.hotelmanagement.dashboard.Module;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("split-backend")
@RequestMapping("/records")
class RecordsController {
    record FieldInfo(String name, String label, String type, int maxLength, boolean required) {}
    record ModuleInfo(String slug, String member, String initials, String title, String id, List<FieldInfo> fields) {}
    record Detail(Map<String, Object> row, List<DashboardStore.LinkedRows> groups) {}
    private final DashboardStore store;
    private final byte[] token;

    RecordsController(DashboardStore store, @Value("${HOTEL_API_TOKEN:}") String token) {
        if (token.length() < 24) {
            throw new IllegalArgumentException("Set HOTEL_API_TOKEN to a shared value of at least 24 characters.");
        }
        this.store = store;
        this.token = token.getBytes(StandardCharsets.UTF_8);
    }

    @ModelAttribute
    void authorize(@RequestHeader(name = "X-Hotel-Token", defaultValue = "") String supplied) {
        if (!MessageDigest.isEqual(token, supplied.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Backend credentials were rejected.");
        }
    }

    @GetMapping
    List<ModuleInfo> modules() {
        return Module.ALL.stream().map(module -> new ModuleInfo(module.slug(), module.member(), module.initials(),
            module.title(), module.id(), module.fields().stream().map(field -> new FieldInfo(
                field.name(), field.label(), field.type(), field.maxLength(), field.required())).toList())).toList();
    }

    @GetMapping("/{slug}")
    DashboardStore.Results list(@PathVariable String slug, @RequestParam(defaultValue = "") String q,
                                @RequestParam(defaultValue = "1") int page) {
        if (q.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search is limited to 255 characters.");
        }
        return store.list(module(slug), q.strip(), page);
    }

    @GetMapping("/{slug}/options")
    Map<String, List<Map<String, Object>>> options(@PathVariable String slug) {
        return store.options(module(slug));
    }

    @GetMapping("/{slug}/{id}")
    Detail detail(@PathVariable String slug, @PathVariable int id) {
        Module module = module(slug);
        return new Detail(store.find(module, id), store.linked(module, id));
    }

    @PostMapping("/{slug}")
    @ResponseStatus(HttpStatus.CREATED)
    void create(@PathVariable String slug, @RequestBody Map<String, String> fields) {
        save(module(slug), null, fields);
    }

    @PutMapping("/{slug}/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void update(@PathVariable String slug, @PathVariable int id, @RequestBody Map<String, String> fields) {
        save(module(slug), id, fields);
    }

    @DeleteMapping("/{slug}/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable String slug, @PathVariable int id) {
        try {
            store.delete(module(slug), id);
        } catch (DataIntegrityViolationException error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This record is referenced by other records.");
        }
    }

    private void save(Module module, Integer id, Map<String, String> fields) {
        if (fields.containsValue(null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use an empty string for blank fields.");
        }
        try {
            store.save(module, id, fields);
        } catch (IllegalArgumentException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, error.getMessage());
        } catch (DataIntegrityViolationException error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Check that the linked records still exist.");
        }
    }

    private Module module(String slug) {
        return Module.ALL.stream().filter(item -> item.slug().equals(slug)).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Module not found."));
    }
}
