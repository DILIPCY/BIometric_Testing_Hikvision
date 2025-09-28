/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biometric_testing_hikvision;

/**
 *
 * @author dilip
 */
// AttendanceServer.java (Java 17+)
import java.io.*;
import java.net.*;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.concurrent.*;

public class AttendanceServer {
    private static final int PORT = 9099;

    // TODO: set your connection details
//    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/your_db?useSSL=false&serverTimezone=UTC";
//    private static final String DB_USER = "your_user";
//    private static final String DB_PASS = "your_pass";

    public static void main(String[] args) throws Exception {
        // Load driver (for some environments this is implicit)
//        Class.forName("com.mysql.cj.jdbc.Driver");

        ExecutorService pool = Executors.newFixedThreadPool(8);
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("AttendanceServer listening on " + PORT);
            while (true) {
                Socket client = server.accept();
                pool.submit(() -> handleClient(client));
            }
        }
    }

    private static void handleClient(Socket client) {
        String remote = client.getRemoteSocketAddress().toString();
        System.out.println("Client connected: " + remote);
        try (BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), "UTF-8"))) {
            String line;
            while ((line = in.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                try {
                    Event evt = parseJsonLine(line);  // minimal parser below
                    if (evt != null) {
                        saveAttendance(evt);
                        System.out.println("Saved: " + evt.employeeNo + " @ " + evt.time + " (" + evt.event + ")");
                    }
                } catch (Exception ex) {
                    System.err.println("Failed to handle line: " + line);
                    ex.printStackTrace();
                }
            }
        } catch (IOException e) {
            System.err.println("Client IO error: " + remote + " -> " + e.getMessage());
        } finally {
            try { client.close(); } catch (IOException ignored) {}
            System.out.println("Client disconnected: " + remote);
        }
    }

    // Tiny JSON extractor for flat keys (expects {"k":"v",...})
    private static Event parseJsonLine(String json) {
        // super-lightweight parse: remove braces, split on ,"key":
        // This assumes no embedded quotes/newlines; fine for our controlled payloads.
        String s = json.trim();
        if (!s.startsWith("{") || !s.endsWith("}")) return null;
        s = s.substring(1, s.length()-1).trim();

        String employeeNo = null, event = null, time = null, deviceId = null;

        // split on commas that separate pairs
        for (String pair : s.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1)) {
            String[] kv = pair.split(":(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", 2);
            if (kv.length != 2) continue;
            String key = kv[0].trim().replaceAll("^\"|\"$", "");
            String val = kv[1].trim();
            if (val.startsWith("\"") && val.endsWith("\"")) val = val.substring(1, val.length()-1);

            switch (key) {
                case "employeeNo": employeeNo = val; break;
                case "event":      event = val; break;
                case "time":       time = val; break;
                case "deviceId":   deviceId = val; break;
            }
        }
        if (employeeNo == null || time == null) return null;
        return new Event(employeeNo, event, time, deviceId);
    }

    private static void saveAttendance(Event evt) throws SQLException {
        // You can map evt.event if you want; here we only save essential fields
//        try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS)) {
//            try (PreparedStatement ps = conn.prepareStatement(
//                "INSERT INTO attendance(device_user_id, checkin_time, event_type, device_id) VALUES (?,?,?,?)")) {
//                ps.setString(1, evt.employeeNo);
//                // Convert ISO string to Timestamp
//                Timestamp ts = Timestamp.from(Instant.parse(evt.time + "Z")); // time is local-like; append Z or convert properly
//                ps.setTimestamp(2, ts);
//                ps.setString(3, evt.event);
//                ps.setString(4, evt.deviceId);
//                ps.executeUpdate();
//            }
//        }
    }

    // simple holder
    static class Event {
        final String employeeNo, event, time, deviceId;
        Event(String e, String ev, String t, String d) { employeeNo=e; event=ev; time=t; deviceId=d; }
    }
}
