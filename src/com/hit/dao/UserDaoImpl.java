package com.hit.dao;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.hit.dm.User;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class UserDaoImpl {
    private final String FILE_PATH = "src/database/users_data.json";
    private final Gson gson;

    public UserDaoImpl() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    public List<User> readFromFile() {
        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (Reader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<User>>(){}.getType();
            List<User> list = gson.fromJson(reader, listType);

            return list != null ? list : new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();

            return new ArrayList<>();
        }
    }

    public void writeToFile(List<User> users) {
        try (Writer writer = new FileWriter(FILE_PATH)) {
            gson.toJson(users, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}