/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.service;

import birrwise.model.Storable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * A list of items that is saved to its file after every change.
 * T can be Transaction, SpendingLimit or UserProfile.
 */
public class DataStore<T extends Storable> {
    private final FileManager files;
    private final String fileName;
    private List<T> items;

    public DataStore(FileManager files, String fileName, Function<String, T> parser) {
        this.files = files;
        this.fileName = fileName;
        this.items = files.load(fileName, parser);
    }

    public void add(T item) {
        List<T> changed = new ArrayList<>(items);
        changed.add(item);
        saveAndKeep(changed);
    }

    public void remove(T item) {
        List<T> changed = new ArrayList<>(items);
        changed.remove(item);
        saveAndKeep(changed);
    }

    public void replace(T oldItem, T newItem) {
        List<T> changed = new ArrayList<>(items);
        changed.set(changed.indexOf(oldItem), newItem);
        saveAndKeep(changed);
    }

    /** Read-only, so other classes cannot change the list without saving it. */
    public List<T> getAll() {
        return Collections.unmodifiableList(items);
    }

    /** Saves first: if saving fails, the list in memory stays as it was. */
    private void saveAndKeep(List<T> changed) {
        files.save(fileName, changed);
        items = changed;
    }
}
