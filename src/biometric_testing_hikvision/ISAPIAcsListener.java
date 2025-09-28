package biometric_testing_hikvision;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.json.JSONObject;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.util.stream.Collectors;

public class ISAPIAcsListener {

    public static void main(String[] args) throws Exception {
        int port = 60045; // Your local listener port
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/acsListener", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) {
                try (InputStream is = exchange.getRequestBody()) {
                    String body = new BufferedReader(new InputStreamReader(is))
                            .lines().collect(Collectors.joining("\n"));

                    // Trim multipart headers and boundaries
                    String jsonString = extractJson(body);

//                    System.out.println("Received Event JSON:\n" + jsonString);

                    // Parse JSON
                    JSONObject json = new JSONObject(jsonString);
                    String dateTime = json.optString("dateTime");
                    String userId = null;

                    if (json.has("AccessControllerEvent")) {
                        JSONObject ace = json.getJSONObject("AccessControllerEvent");
                        userId = ace.optString("employeeNoString", null);
                    }

                    if (userId != null && dateTime != null) {
                        System.out.println(userId);
//                        System.out.println("Event Time: " + dateTime);
                    }

                    // Respond OK
                    String response = "OK";
                    exchange.sendResponseHeaders(200, response.length());
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(response.getBytes());
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    try {
                        exchange.sendResponseHeaders(500, 0);
                        exchange.getResponseBody().close();
                    } catch (Exception ignored) {}
                }
            }
        });

        server.setExecutor(null);
        server.start();
//        System.out.println("ISAPI ACS Listener started on port " + port);
//        System.out.println("Device should send events to: http://172.20.10.3:" + port + "/acsListener");
    }

    // Helper: extract JSON portion from multipart body
    private static String extractJson(String body) {
        // Look for first '{' and last '}'
        int start = body.indexOf("{");
        int end = body.lastIndexOf("}");
        if (start >= 0 && end > start) {
            return body.substring(start, end + 1);
        }
        return body; // fallback
    }
}
