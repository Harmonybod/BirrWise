/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.service;

import birrwise.model.Storable;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Reads and writes the CSV files in the data folder. */
public class FileManager {
    private final Path folder;

    public FileManager(String folder) {
        this.folder = Path.of(folder);
    }

    /** Writes one line per item. Works for every class that implements Storable. */
    public void save(String fileName, List<? extends Storable> items) {
        try {
            Files.createDirectories(folder);
            try (BufferedWriter writer = Files.newBufferedWriter(folder.resolve(fileName))) {
                for (Storable item : items) {
                    writer.write(item.toCsvLine());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not save " + fileName + ".", e);
        }
    }

    /** Reads a file; the parser turns each line into an object. */
    public <T> List<T> load(String fileName, Function<String, T> parser) {
        List<T> items = new ArrayList<>();
        Path file = folder.resolve(fileName);
        if (!Files.exists(file)) {
            return items; // nothing saved yet
        }
        boolean damaged = false;
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    items.add(parser.apply(line));
                } catch (RuntimeException e) {
                    damaged = true; // skip a line we cannot understand
                }
            }
            if (damaged) {
                // Keep a copy, because the next save will not contain the skipped lines.
                Files.copy(file, folder.resolve(fileName + ".bak"), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + fileName + ".", e);
        }
        return items;
    }
}
