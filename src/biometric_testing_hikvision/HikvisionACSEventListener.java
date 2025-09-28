/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biometric_testing_hikvision;

/**
 *
 * @author dilip
 */
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HikvisionACSEventListener {

    public static void main(String[] args) throws Exception {
        // Start local listener on port 8080
        HttpServer server = HttpServer.create(new java.net.InetSocketAddress(8080), 0);
        server.createContext("/ISAPI/Event/notification/alertStream", new ACSEventHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("ACSEvent listener started at http://172.20.10.4:8080/ISAPI/Event/notification/alertStream");
    }

    static class ACSEventHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // Java 8 safe way to read request body
            java.io.InputStream in = exchange.getRequestBody();
            java.util.Scanner s = new java.util.Scanner(in, "UTF-8").useDelimiter("\\A");
            String body = s.hasNext() ? s.next() : "";
            s.close();

            System.out.println("Event Received:\n" + body);

            // Example: extract userID and time from XML
            String userId = extractTagValue(body, "employeeNoString");
            String eventTime = extractTagValue(body, "dateTime");

            if (userId != null && eventTime != null) {
                System.out.println("UserID: " + userId);
                System.out.println("Event Time: " + eventTime);
            }

            String response = "OK";
            exchange.sendResponseHeaders(200, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes(StandardCharsets.UTF_8));
            os.close();
        }

        private String extractTagValue(String xml, String tag) {
            Pattern pattern = Pattern.compile("<" + tag + ">(.*?)</" + tag + ">");
            Matcher matcher = pattern.matcher(xml);
            return matcher.find() ? matcher.group(1) : null;
        }
    }
}



