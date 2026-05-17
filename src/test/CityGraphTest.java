package test;

import com.hit.service.CityGraphService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CityGraphTest {

    private static CityGraphService graphService;

    @BeforeAll
    public static void setUp() {
        graphService = new CityGraphService();
    }

    @Test
    public void testRadiusZeroContainsOnlyStartCity() {
        List<String> concertCities = Arrays.asList("Tel Aviv", "Jerusalem");
        // רדיוס 0 ק"מ: אמור להחזיר רק את העיר שבה אני נמצא (אם יש בה הופעה)
        List<String> citiesInRange = graphService.findCitiesInRange("Tel Aviv", concertCities, 0);

        assertEquals(1, citiesInRange.size(), "Only 1 city should be exactly at 0 distance");
        assertTrue(citiesInRange.contains("Tel Aviv"), "Should contain Tel Aviv");
    }

    @Test
    public void testCityNotInGraphGracefulHandling() {
        List<String> concertCities = Arrays.asList("Tel Aviv", "Jerusalem");
        // המשתמש הקליד שם של עיר שלא מוגדרת ב-JSON שלנו (שגיאת כתיב)
        List<String> citiesInRange = graphService.findCitiesInRange("Atlantis", concertCities, 100);

        assertNotNull(citiesInRange, "Should return an empty list, not null");
        assertTrue(citiesInRange.isEmpty(), "Should be empty since Atlantis doesn't exist");
    }
}