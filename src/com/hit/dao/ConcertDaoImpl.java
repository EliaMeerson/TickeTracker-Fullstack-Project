package com.hit.dao;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.hit.dm.Concert;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ConcertDaoImpl implements IDao<Long, Concert> {

    // DB path for a file that contains all the concerts
    private final String FILE_PATH = "src/database/concerts_data.json";
    private final Gson gson;
    private Long currentMaxId = 0L;

    public ConcertDaoImpl() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();

        initIdCounter();
    }


    // Opens the file and return list of all concerts
    private List<Concert> readFromFile() {
        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return new ArrayList<>();
        }
        try (Reader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<Concert>>(){}.getType();
            List<Concert> list = gson.fromJson(reader, listType);

            return list != null ? list : new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Write the concerts from a list to a file
    private void writeToFile(List<Concert> concerts) {
        try (Writer writer = new FileWriter(FILE_PATH)) {
            gson.toJson(concerts, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Find the biggest concert ID
    private void initIdCounter() {
        List<Concert> concerts = readFromFile();
        for (Concert c : concerts) {
            if (c.getId() != null && c.getId() > currentMaxId) {
                currentMaxId = c.getId();
            }
        }
    }

    // Save a concert to a file
    @Override
    public boolean save(Concert concert) {
        List<Concert> concerts = readFromFile();

        // Check if the concert already exist
        if (concert.getId() != null) {
            for (int i = 0; i < concerts.size(); i++) {
                if (concerts.get(i).getId().equals(concert.getId())) {
                    concerts.set(i, concert);
                    writeToFile(concerts);
                    return true;
                }
            }
        }

        // Set ID to the concert
        if (concert.getId() == null || concert.getId() == 0) {
            currentMaxId++;
            concert.setId(currentMaxId);
        }

        // Save the concert to the file
        concerts.add(concert);
        writeToFile(concerts);
        return true;
    }

    // Delete concert from a file
    @Override
    public boolean delete(Long id) {
        List<Concert> concerts = readFromFile();
        boolean removed = concerts.removeIf(c -> c.getId().equals(id));

        if (removed) {
            writeToFile(concerts);
        }

        return removed;
    }

    // Find a concert in a file
    @Override
    public Concert find(Long id) {
        return readFromFile().stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    // Update a concert in a file
    @Override
    public boolean update(Concert updatedConcert) {
        List<Concert> concerts = readFromFile();

        for (int i = 0; i < concerts.size(); i++) {
            if (concerts.get(i).getId().equals(updatedConcert.getId())) {
                concerts.set(i, updatedConcert);
                writeToFile(concerts);

                return true;
            }
        }

        return false;
    }

    // Get all concerts
    @Override
    public List<Concert> getAll() {
        return readFromFile();
    }
}