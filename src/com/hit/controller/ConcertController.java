package com.hit.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hit.dao.UserDaoImpl;
import com.hit.dm.Concert;
import com.hit.dm.User;
import com.hit.server.Request;
import com.hit.server.Response;
import com.hit.service.ConcertService;
import com.hit.service.UserService;

import java.util.List;

public class ConcertController implements Controller {
    private final ConcertService concertService;
    private final UserService userService;
    private final Gson gson;

    public ConcertController(ConcertService concertService) {
        this.concertService = concertService;
        this.userService = new UserService(new UserDaoImpl());
        this.gson = new Gson();
    }

    @Override
    public Response processRequest(Request request) {
        String action = request.getAction();
        String bodyStr = gson.toJson(request.getBody());

        try {
            switch (action) {
                case "login":
                    JsonObject loginJson = JsonParser.parseString(bodyStr).getAsJsonObject();
                    String email = loginJson.get("email").getAsString();
                    String pass = loginJson.get("password").getAsString();

                    User loggedInUser = userService.login(email, pass);

                    if (loggedInUser != null) {
                        return new Response(true, gson.toJson(loggedInUser));
                    } else {
                        return new Response(false, "Email or password is incorrect, please try again");
                    }

                case "register":
                    JsonObject regJson = JsonParser.parseString(bodyStr).getAsJsonObject();
                    String newEmail = regJson.get("email").getAsString();
                    String newPass = regJson.get("password").getAsString();
                    String fName = regJson.get("firstName").getAsString();
                    String lName = regJson.get("lastName").getAsString();

                    boolean registered = userService.register(newEmail, newPass, fName, lName);

                    if (registered) {
                        return new Response(true, "Registration successful!");
                    } else {
                        return new Response(false, "This user already exists, please try again");
                    }

                case "get_all_concerts":
                    return new Response(true, gson.toJson(concertService.getAllConcerts()));

                case "add_concert":
                    Concert newConcert = gson.fromJson(bodyStr, Concert.class);
                    boolean added = concertService.addConcert(newConcert);
                    return new Response(added, added ? "Concert added successfully" : "Failed to add concert");

                case "delete_concert":
                    JsonObject deleteJson = JsonParser.parseString(bodyStr).getAsJsonObject();
                    boolean deleted = concertService.deleteConcert(deleteJson.get("id").getAsLong());
                    return new Response(deleted, deleted ? "Concert deleted successfully" : "Concert not found");

                case "find_in_range":
                    JsonObject searchJson = JsonParser.parseString(bodyStr).getAsJsonObject();
                    List<Concert> nearby = concertService.findCitiesInRange(
                            searchJson.get("country").getAsString(),
                            searchJson.get("city").getAsString(),
                            searchJson.get("range").getAsInt());
                    return new Response(true, gson.toJson(nearby));

                case "update_concert":
                    Concert updatedConcert = gson.fromJson(bodyStr, Concert.class);
                    boolean updated = concertService.updateConcert(updatedConcert);
                    return new Response(updated, updated ? "Concert updated successfully" : "Failed to update concert");

                default:
                    return new Response(false, "Unknown action: " + action);
            }
        } catch (Exception e) {
            return new Response(false, "Error processing request: " + e.getMessage());
        }
    }
}