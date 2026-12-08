package org.example.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class JsonStorage<T> {

    private final File file;
    private final TypeReference<List<T>> typeReference;
    private final ObjectMapper mapper;

    public JsonStorage(String filePath,
                       TypeReference<List<T>> typeReference) {

        this.file = new File(filePath);
        this.typeReference = typeReference;

        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public List<T> readAll() throws IOException {

        if (!file.exists()) {
            return new ArrayList<>();
        }

        return mapper.readValue(file, typeReference);
    }

    public void writeAll(List<T> items) throws IOException {

        File parent = file.getParentFile();

        if (parent != null) {
            parent.mkdirs();
        }

        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(file, items);
    }
}
