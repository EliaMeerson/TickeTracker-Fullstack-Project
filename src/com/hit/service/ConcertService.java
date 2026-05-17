package com.hit.service;

import com.hit.dao.IDao;
import com.hit.dm.Concert;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ConcertService {
    private final IDao<Long, Concert> concertDao;
    private final CityGraphService graphService;

    public ConcertService(IDao<Long, Concert> concertDao, CityGraphService graphService) {
        this.concertDao = concertDao;
        this.graphService = graphService;
    }

    public boolean addConcert(Concert concert) {
        return concertDao.save(concert);
    }

    public boolean deleteConcert(Long id) {
        return concertDao.delete(id);
    }

    public Concert getConcert(Long id) {
        return concertDao.find(id);
    }

    public List<Concert> getAllConcerts() {
        return concertDao.getAll();
    }

    // Find city in range
    public List<Concert> findCitiesInRange (String userCountry, String userCity, int maxKm) {
        List<Concert> allConcerts = concertDao.getAll();

        if (allConcerts == null || allConcerts.isEmpty()) {
            return new ArrayList<>();
        }

        // Filter only concert in country
        List<Concert> concertsInCountry = allConcerts.stream()
                .filter(c -> c.getCountry().equalsIgnoreCase(userCountry))
                .collect(Collectors.toList());

        if (concertsInCountry.isEmpty()) {
            return new ArrayList<>();
        }

        // Filter cities in a desire country with a concert
        List<String> citiesWithConcerts = concertsInCountry.stream()
                .map(Concert::getCity)
                .distinct()
                .collect(Collectors.toList());

        List<String> validCities = graphService.findCitiesInRange(userCity, citiesWithConcerts, maxKm);

        return concertsInCountry.stream()
                .filter(c -> validCities.contains(c.getCity()))
                .collect(Collectors.toList());
    }

    // Update a concert
    public boolean updateConcert(Concert updatedConcert) {
        return concertDao.update(updatedConcert);
    }
}