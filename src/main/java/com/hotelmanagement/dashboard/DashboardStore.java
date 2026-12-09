package com.hotelmanagement.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
public class DashboardStore {
    static final int PAGE_SIZE = 10;

    public record Results(List<Map<String, Object>> rows, long count, int page, int pages) {}
    public record LinkedRows(String title, List<Map<String, Object>> rows) {}

    private final JdbcTemplate jdbc;

    DashboardStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Results list(Module module, String search, int requestedPage) {
        List<String> columns = Stream.concat(Stream.of(module.id()),
            module.fields().stream().map(Module.Field::name)).toList();
        String where = "";
        List<Object> parameters = new ArrayList<>();
        if (!search.isBlank()) {
            String pattern = "%" + search.toLowerCase(Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
            where = " WHERE " + columns.stream()
                .map(column -> "LOWER(CAST(" + column + " AS CHAR(16000))) LIKE ? ESCAPE '!'")
                .collect(Collectors.joining(" OR "));
            columns.forEach(column -> parameters.add(pattern));
        }
        String from = " FROM " + module.table() + where;
        long count = jdbc.queryForObject("SELECT COUNT(*)" + from, Long.class, parameters.toArray());
        int pages = (int) Math.max(1, (count + PAGE_SIZE - 1) / PAGE_SIZE);
        int page = Math.clamp(requestedPage, 1, pages);
        parameters.add(PAGE_SIZE);
        parameters.add((long) (page - 1) * PAGE_SIZE);
        return new Results(jdbc.queryForList("SELECT " + String.join(", ", columns) + from
            + " ORDER BY " + module.id() + " LIMIT ? OFFSET ?", parameters.toArray()), count, page, pages);
    }

    public Map<String, Object> find(Module module, int id) {
        return jdbc.queryForList("SELECT * FROM " + module.table() + " WHERE " + module.id() + " = ?", id)
            .stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public List<LinkedRows> linked(Module module, int id) {
        return module.related().stream()
            .map(group -> new LinkedRows(group.title(), jdbc.queryForList(group.query(), id))).toList();
    }

    public Map<String, List<Map<String, Object>>> options(Module module) {
        Map<String, List<Map<String, Object>>> options = new LinkedHashMap<>();
        for (Module.Field field : module.fields()) {
            if (field.referenceTable() != null) {
                options.put(field.name(), jdbc.queryForList("SELECT " + field.name() + " AS option_id, "
                    + field.referenceLabel() + " AS option_label FROM " + field.referenceTable()
                    + " ORDER BY " + field.referenceLabel() + ", " + field.name()));
            }
        }
        return options;
    }

    public void save(Module module, Integer id, Map<String, String> input) {
        Map<String, Object> values = new LinkedHashMap<>();
        for (Module.Field field : module.fields()) {
            values.put(field.name(), parse(field, input.getOrDefault(field.name(), "").strip()));
        }
        if (values.get("check_in_date") instanceof LocalDate checkIn
            && values.get("check_out_date") instanceof LocalDate checkOut && !checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }
        if (id == null) {
            String placeholders = values.keySet().stream().map(name -> "?").collect(Collectors.joining(", "));
            jdbc.update("INSERT INTO " + module.table() + " (" + String.join(", ", values.keySet())
                + ") VALUES (" + placeholders + ")", values.values().toArray());
            return;
        }
        String assignments = values.keySet().stream().map(name -> name + " = ?").collect(Collectors.joining(", "));
        List<Object> parameters = new ArrayList<>(values.values());
        parameters.add(id);
        int updated = jdbc.update("UPDATE " + module.table() + " SET " + assignments
            + " WHERE " + module.id() + " = ?", parameters.toArray());
        if (updated == 0) {
            find(module, id);
        }
    }

    public void delete(Module module, int id) {
        if (jdbc.update("DELETE FROM " + module.table() + " WHERE " + module.id() + " = ?", id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    private Object parse(Module.Field field, String value) {
        if (value.isEmpty()) {
            if (field.required()) {
                throw new IllegalArgumentException(field.label() + " is required.");
            }
            return null;
        }
        try {
            return switch (field.type()) {
                case "number", "reference" -> {
                    int number = Integer.parseInt(value);
                    if (number < 1) throw new IllegalArgumentException();
                    yield number;
                }
                case "date" -> LocalDate.parse(value);
                case "decimal" -> {
                    BigDecimal price = new BigDecimal(value).setScale(2, java.math.RoundingMode.UNNECESSARY);
                    if (price.signum() < 0 || price.precision() > 10) throw new IllegalArgumentException();
                    yield price;
                }
                case "boolean" -> switch (value) {
                    case "true" -> true;
                    case "false" -> false;
                    default -> throw new IllegalArgumentException();
                };
                default -> {
                    if (value.length() > field.maxLength()
                        || (field.type().equals("email") && !value.matches("[^\\s@]+@[^\\s@]+"))) {
                        throw new IllegalArgumentException();
                    }
                    yield value;
                }
            };
        } catch (IllegalArgumentException | java.time.DateTimeException | ArithmeticException error) {
            throw new IllegalArgumentException("Enter a valid value for " + field.label() + ".");
        }
    }
}
