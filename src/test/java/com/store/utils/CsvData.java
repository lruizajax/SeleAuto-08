package com.store.utils;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Reads delimited test data from the classpath or from the filesystem. */
public final class CsvData {

    private static final String SEPARATOR = ",";

    private CsvData() {
    }

    public static Object[][] getDataFromCsv(String path) throws IOException {
        List<Object[]> rows = new ArrayList<>();
        try (BufferedReader reader = open(path)) {
            reader.readLine(); // header
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] values = line.split(SEPARATOR, -1);
                if (values.length < 2) {
                    throw new IOException("Invalid CSV row " + lineNumber + " in " + path
                            + ": at least two columns are required");
                }
                rows.add(Arrays.stream(values).map(String::trim).toArray());
            }
        }
        if (rows.isEmpty()) {
            throw new IOException("CSV contains no data rows: " + path);
        }
        return rows.toArray(new Object[0][]);
    }

    private static BufferedReader open(String path) throws IOException {
        InputStream in = CsvData.class.getClassLoader().getResourceAsStream(path);
        if (in != null) {
            return new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        Path file = Path.of(path);
        if (Files.isRegularFile(file)) {
            return Files.newBufferedReader(file, StandardCharsets.UTF_8);
        }
        throw new FileNotFoundException("CSV not found on classpath or filesystem: " + path);
    }
}
