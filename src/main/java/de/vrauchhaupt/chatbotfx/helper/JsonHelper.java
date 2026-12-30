package de.vrauchhaupt.chatbotfx.helper;

import jakarta.validation.constraints.NotNull;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectWriter;

import java.nio.file.Files;
import java.nio.file.Path;

public class JsonHelper {
    private static ObjectMapper objectMapper;

    @NotNull
    public static ObjectMapper objectMapper() {
        if (objectMapper == null) {
            objectMapper = new ObjectMapper();
        }

        return objectMapper;
    }

    @NotNull
    public static ObjectWriter objectWriter() {
        return objectMapper()
                .writerWithDefaultPrettyPrinter();
    }

    @NotNull
    public static String serialize(@NotNull Object object) {
        return objectWriter().writeValueAsString(object);
    }

    public static <T> T loadFromFile(Path path, Class<T> clazz) {
        if (!Files.exists(path))
            return null;
        return objectMapper().readValue(path.toFile(), clazz);
    }
}
