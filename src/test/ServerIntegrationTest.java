package test;

import com.google.gson.Gson;
import com.hit.server.Response;
import com.hit.server.Server;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class ServerIntegrationTest {

    private static Server server;
    private static Thread serverThread;
    private static final int TEST_PORT = 12345;
    private final Gson gson = new Gson();

    @BeforeAll
    public static void startServer() throws InterruptedException {
        server = new Server(TEST_PORT);
        serverThread = new Thread(server);
        serverThread.start();
        Thread.sleep(500);
    }

    @AfterAll
    public static void stopServer() {
        if (server != null) server.stop();
    }

    // מתודה עזר לשליחת בקשות ב-Socket ולמניעת שכפול קוד בטסטים
    private Response sendRequestToServer(String jsonRequest) {
        try (
                Socket socket = new Socket("127.0.0.1", TEST_PORT);
                PrintWriter writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
                Scanner reader = new Scanner(new InputStreamReader(socket.getInputStream()))
        ) {
            writer.println(jsonRequest);
            if (reader.hasNextLine()) {
                return gson.fromJson(reader.nextLine(), Response.class);
            }
        } catch (Exception e) {
            fail("Socket communication failed");
        }
        return null;
    }

    @Test
    public void testValidFindInRadius() {
        String jsonRequest = "{\"headers\":{\"action\":\"find_in_radius\"},\"body\":{\"country\":\"Israel\",\"city\":\"Tel Aviv\",\"radius\":70}}";
        Response response = sendRequestToServer(jsonRequest);

        assertNotNull(response);
        assertTrue(response.isSuccess(), "Server should process valid request");
        assertNotNull(response.getData(), "Server should return JSON data payload");
    }

    @Test
    public void testUnknownActionGracefulHandling() {
        // שולחים לשרת פקודה מומצאת שנקראת "destroy_the_matrix"
        String jsonRequest = "{\"headers\":{\"action\":\"destroy_the_matrix\"},\"body\":{}}";
        Response response = sendRequestToServer(jsonRequest);

        assertNotNull(response);
        assertFalse(response.isSuccess(), "Server should return success = false for unknown actions");
        assertTrue(response.getData().toString().contains("Unknown action"), "Error message should mention unknown action");
    }
}