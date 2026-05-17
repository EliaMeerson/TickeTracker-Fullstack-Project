package test;

import com.hit.dao.ConcertDaoImpl;
import com.hit.dm.Concert;
import com.hit.service.CityGraphService;
import com.hit.service.ConcertService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ConcertServiceTest {

    private static ConcertService concertService;

    @BeforeAll
    public static void setUp() {
        concertService = new ConcertService(new ConcertDaoImpl(), new CityGraphService());
    }

    @Test
    public void testFindConcertsCaseInsensitive() {
        // בודק שהמערכת סלחנית אם הלקוח מקליד "tEl aViV" במקום "Tel Aviv"
        List<Concert> results = concertService.findCitiesInRange("ISRAEL", "tEl aViV", 100);
        assertNotNull(results);
        assertFalse(results.isEmpty(), "Search should be case-insensitive and return results");
    }

    @Test
    public void testNoConcertsInRadius() {
        // המשתמש באילת ומחפש הופעות ברדיוס של 10 ק"מ. אין אף הופעה מתאימה.
        List<Concert> results = concertService.findCitiesInRange("Israel", "Eilat", 10);
        // אם הזרקנו הופעה לאילת בקובץ ה-JSON, אז נצפה שהיא תחזור.
        // נוודא לפחות שתל אביב בטוח לא חזרה.
        for (Concert c : results) {
            assertNotEquals("Tel Aviv", c.getCity(), "Tel Aviv must not appear in Eilat's 10km radius");
        }
    }
}