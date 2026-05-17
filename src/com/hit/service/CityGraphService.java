package com.hit.service;

import algo.DijkstraAlgo;
import algo.IAlgoShortestPath;
import com.google.gson.Gson;
import graph.Edge;
import graph.Graph;

import java.io.FileReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CityGraphService {
    private Graph graph;
    private final Map<String, Integer> cityToNode;
    private final Map<Integer, String> nodeToCity;
    private final IAlgoShortestPath shortestPathAlgo;

    private static class CountryData { String name; List<String> cities; List<RouteData> routes; }
    private static class GraphData { List<CountryData> countries; }
    private static class RouteData { String from; String to; int distance; }

    public CityGraphService() {
        this.cityToNode = new HashMap<>();
        this.nodeToCity = new HashMap<>();
        this.shortestPathAlgo = new DijkstraAlgo();

        loadGraphFromJson();
    }

   // Build a graph from a city file
    private void loadGraphFromJson() {
        try (Reader reader = new FileReader("src/database/cities_graph.json")) {
            Gson gson = new Gson();
            GraphData data = gson.fromJson(reader, GraphData.class);

            if (data == null || data.countries == null) return;

            // Count total cities
            int totalCities = 0;
            for (CountryData country : data.countries) {
                totalCities += country.cities.size();
            }
            this.graph = new Graph(totalCities);

            // Assign ID to all cities
            int nodeId = 0;
            for (CountryData country : data.countries) {
                for (String city : country.cities) {
                    String key = city.toLowerCase();
                    cityToNode.put(key, nodeId);
                    nodeToCity.put(nodeId, key);
                    nodeId++;
                }
            }

            // Connect the graph with distance
            for (CountryData country : data.countries) {
                if (country.routes == null) continue;
                for (RouteData route : country.routes) {
                    int from = cityToNode.get(route.from.toLowerCase());
                    int to = cityToNode.get(route.to.toLowerCase());
                    graph.addEdge(from, to, route.distance);
                }
            }

        } catch (Exception e) {
            System.err.println("Failed to load the city graph from the file");
            e.printStackTrace();
        }
    }

    // Find all concert within a range
    public List<String> findCitiesInRange (String startCity, List<String> concertCities, int maxKm) {
        List<String> citiesInRange = new ArrayList<>();
        String startCityKey = startCity.toLowerCase();

        // Check that city exist
        if (!cityToNode.containsKey(startCityKey) || concertCities == null) return citiesInRange;

        int startNode = cityToNode.get(startCityKey);

        //
        for (String targetCity : concertCities) {
            String targetCityKey = targetCity.toLowerCase();
            if (!cityToNode.containsKey(targetCityKey)) continue;

            int targetNode = cityToNode.get(targetCityKey);

            if (startNode == targetNode) {
                citiesInRange.add(targetCity);
                continue;
            }

            List<Integer> path = shortestPathAlgo.findShortestPath(graph, startNode, targetNode);

            if (path != null && !path.isEmpty()) {
                int distance = calculatePathDistance(path);

                if (distance <= maxKm) {
                    citiesInRange.add(targetCity);
                }
            }
        }

        return citiesInRange;
    }


    private int calculatePathDistance(List<Integer> path) {
        int totalDistance = 0;

        for (int i = 0; i < path.size() - 1; i++) {
            totalDistance += getEdgeWeight(path.get(i), path.get(i + 1));
        }

        return totalDistance;
    }

    private int getEdgeWeight(int u, int v) {
        List<Edge> edgesFromU = graph.getAdj().get(u);

        for (Edge edge : edgesFromU) {
            if (edge.getTo() == v) {
                return edge.getWeight();
            }
        }

        return Integer.MAX_VALUE;
    }
}