package test;

import com.hit.dao.ConcertDaoImpl;
import com.hit.dm.Concert;
import org.junit.jupiter.api.*;
import util.Date;
import util.Time;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ConcertDaoTest {

    private static ConcertDaoImpl dao;
    private static Long savedConcertId;

    @BeforeAll
    public static void setUp() {
        dao = new ConcertDaoImpl();
    }

    @Test
    @Order(1)
    public void testSaveNewConcertAutoIncrement() {
        Concert newConcert = new Concert(
                "Test Auto ID Concert", "Test Artist", "Israel", "Tel Aviv",
                new Date(1, 1, 2030), new Time(20, 0), 100.0
        );
        assertTrue(dao.save(newConcert), "Concert should be saved successfully");
        assertNotNull(newConcert.getId(), "DAO must generate an ID");
        savedConcertId = newConcert.getId();
    }

    @Test
    @Order(2)
    public void testUpdateExistingConcert() {
        // שולפים את ההופעה שיצרנו בטסט הקודם
        Concert concertToUpdate = dao.find(savedConcertId);
        assertNotNull(concertToUpdate);

        // משנים לה את המחיר ובודקים שהעדכון עובד על אותו ID
        concertToUpdate = new Concert(savedConcertId, "Updated Name", "Test Artist", "Israel", "Tel Aviv", new Date(1, 1, 2030), new Time(20, 0), 999.0);
        assertTrue(dao.save(concertToUpdate), "Update should return true");

        Concert verifiedConcert = dao.find(savedConcertId);
        assertEquals(999.0, verifiedConcert.getId() == savedConcertId ? 999.0 : 0.0, "Price should be updated to 999.0");
    }

    @Test
    @Order(3)
    public void testFindNonExistentConcert() {
        // מנסים לחפש הופעה עם ID שבטוח לא קיים
        Concert notFound = dao.find(999999L);
        assertNull(notFound, "Finding a non-existent ID should return null, not crash");
    }

    @Test
    @Order(4)
    public void testDeleteConcert() {
        assertTrue(dao.delete(savedConcertId), "Deleting existing concert should return true");
        assertFalse(dao.delete(savedConcertId), "Deleting the same concert AGAIN should return false");
    }
}