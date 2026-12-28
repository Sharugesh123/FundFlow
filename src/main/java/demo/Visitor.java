package demo;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.regex.Pattern;

// Read-only, fictional records are separate from every signed-in user's data.
final class Visitor {
    private static final Pattern DAY = Pattern.compile("DAY(-?[0-9]+)");

    static String records() throws IOException {
        try (var file = Visitor.class.getResourceAsStream("/visitor.json")) {
            String template = new String(file.readAllBytes(), StandardCharsets.UTF_8);
            LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
            return DAY.matcher(template).replaceAll(m -> today.plusDays(Integer.parseInt(m.group(1))).toString());
        }
    }
}
