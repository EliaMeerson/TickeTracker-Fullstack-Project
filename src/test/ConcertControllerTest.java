package test;

import com.hit.dao.ConcertDaoImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.hit.controller.ConcertController;
import com.hit.server.Request;
import com.hit.server.Response;
import com.hit.service.CityGraphService;
import com.hit.service.ConcertService;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ConcertControllerTest {

    private ConcertController controller;
    private ConcertDaoImpl dao;
    private final Long TEST_CONCERT_ID = 7777L;

    @BeforeEach
    public void setUp() {
        // אתחול המערכת האמיתית
        dao = new ConcertDaoImpl();
        CityGraphService graphService = new CityGraphService();
        ConcertService concertService = new ConcertService(dao, graphService);
        controller = new ConcertController(concertService);
    }

    @AfterEach
    public void tearDown() {
        // ניקוי הקבצים שנוצרו בזמן הטסט
        dao.delete(TEST_CONCERT_ID);
    }

    @Test
    public void testProcessRequest_UnknownAction() {
        // יצירת בקשה עם פעולה שלא קיימת
        Map<String, String> headers = new HashMap<>();
        headers.put("action", "fly_to_moon");
        Request req = new Request(headers, new HashMap<>());

        Response res = controller.processRequest(req);

        // נוודא שהשרת מחזיר כישלון ולא קורס
        assertFalse(res.isSuccess());
        assertTrue(res.getData().toString().contains("Unknown action"));
    }

    @Test
    public void testProcessRequest_MissingAction() {
        // יצירת בקשה בלי Header בכלל
        Request req = new Request(new HashMap<>(), new HashMap<>());

        Response res = controller.processRequest(req);

        assertFalse(res.isSuccess());
        assertTrue(res.getData().toString().contains("No action specified"));
    }

    @Test
    public void testProcessRequest_GetAllConcerts() {
        Map<String, String> headers = new HashMap<>();
        headers.put("action", "get_all_concerts");
        Request req = new Request(headers, new HashMap<>());

        Response res = controller.processRequest(req);

        assertTrue(res.isSuccess());
        assertNotNull(res.getData());
        // התשובה אמורה להיות רשימה (List)
        assertTrue(res.getData() instanceof java.util.List);
    }
}