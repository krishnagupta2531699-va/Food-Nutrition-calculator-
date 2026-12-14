import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.Console;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

// Local web companion to Main.java. No changes to the console program or schema.
public class ApiServer {
    private static String user, password;
    private static final String URL = "jdbc:mysql://localhost:3306/nutrition_eval2?connectTimeout=5000&socketTimeout=10000";
    private static final String[] NUTRIENTS = {"calories", "protein", "carbs", "fats"};

    public static void main(String[] args) throws Exception {
        user = System.getenv("DB_USER");
        password = System.getenv("DB_PASSWORD");
        Console console = System.console();
        if (user == null || user.isBlank()) {
            user = console == null ? "root" : console.readLine("MySQL user [root]: ").trim();
            if (user.isEmpty()) user = "root";
        }
        if (password == null && console != null)
            password = new String(console.readPassword("MySQL password (hidden): "));
        if (password == null) throw new IllegalStateException("Set DB_PASSWORD or launch in a terminal.");
        try (Connection db = connect()) {
            System.out.println("Connected to " + db.getCatalog());
        }
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        server.createContext("/api/", ApiServer::handle);
        server.start();
        System.out.println("NutriTrack API ready at http://127.0.0.1:8080/api/foods");
    }

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, user, password);
    }

    private static void handle(HttpExchange request) throws IOException {
        String method = request.getRequestMethod();
        String path = request.getRequestURI().getPath();
        // Browser writes must come through the local app, never a cross-site form.
        String origin = request.getRequestHeaders().getFirst("Origin");
        if (origin != null && !origin.matches("http://(localhost|127[.]0[.]0[.]1):[0-9]+")) {
            send(request, 403, error("Use the local Vite address."));
            return;
        }
        if (!method.equals("GET") && !"1".equals(request.getRequestHeaders().getFirst("X-NutriTrack"))) {
            send(request, 403, error("Missing app header."));
            return;
        }
        int status = 200;
        String result;
        try (Connection db = connect()) {
            if (method.equals("GET")) {
                result = read(db, path, fields(request.getRequestURI().getRawQuery()));
            } else {
                byte[] body = request.getRequestBody().readNBytes(4097);
                if (body.length > 4096) throw new IllegalArgumentException();
                Map<String,String> form = fields(new String(body, StandardCharsets.UTF_8));
                int affected = write(db, method, path, form);
                if (affected == 0) {
                    status = 404;
                    result = error("Meal no longer exists. Refresh the page.");
                } else {
                    status = method.equals("POST") && !path.endsWith("targets") ? 201 : 200;
                    result = "{\"saved\":true}";
                }
            }
        } catch (IllegalArgumentException | DateTimeParseException ex) {
            status = 400;
            result = error("Check the date, food name, portion and nutrition values.");
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
            if (ex.getErrorCode() == 1062) {
                status = 409;
                result = error("This food already exists.");
            } else if (ex.getErrorCode() == 1452) {
                status = 409;
                result = error("Food unavailable. Refresh the food library.");
            } else {
                status = 500;
                result = error("MySQL operation failed. Check the Java terminal.");
            }
        }
        send(request, status, result);
    }

    // URLSearchParams from React sends form-encoded UTF-8 values.
    private static Map<String,String> fields(String input) {
        Map<String,String> map = new HashMap<>();
        if (input != null) for (String pair : input.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) map.put(parts[0], URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
        }
        return map;
    }

    private static String date(Map<String,String> form) {
        LocalDate d = LocalDate.parse(form.getOrDefault("date", ""));
        if (d.getYear() < 1000 || d.getYear() > 9999) throw new IllegalArgumentException();
        return d.toString();
    }

    private static double number(Map<String,String> form, String key, double min, double max) {
        double value = Double.parseDouble(form.getOrDefault(key, ""));
        if (!Double.isFinite(value) || value < min || value > max) throw new IllegalArgumentException();
        return value;
    }

    private static int write(Connection db, String method, String path, Map<String,String> form) throws SQLException {
        boolean mealId = path.matches("/api/meals/[1-9][0-9]*");
        if (method.equals("DELETE") && mealId)
            return execute(db, "DELETE FROM meals WHERE id=?", Integer.parseInt(path.substring(11)));

        if (method.equals("POST") && path.equals("/api/targets")) {
            return execute(db, "INSERT INTO targets(target_date,calories,protein,carbs,fats) VALUES(?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE calories=VALUES(calories),protein=VALUES(protein),"
                + "carbs=VALUES(carbs),fats=VALUES(fats)", date(form),
                number(form,"calories",0.01,100000), number(form,"protein",0.01,100000),
                number(form,"carbs",0.01,100000), number(form,"fats",0.01,100000));
        }
        String name = form.getOrDefault("name", "").trim();
        if (name.isBlank() || name.length() > 80) throw new IllegalArgumentException();
        if (method.equals("POST") && path.equals("/api/foods"))
            return execute(db, "INSERT INTO foods(name,calories,protein,carbs,fats) VALUES(?,?,?,?,?)",
                name, number(form,"calories",0,1000), number(form,"protein",0,100),
                number(form,"carbs",0,100), number(form,"fats",0,100));
        double grams = number(form,"grams",0.01,100000);
        if (method.equals("POST") && path.equals("/api/meals"))
            return execute(db, "INSERT INTO meals(meal_date,food_name,grams) VALUES(?,?,?)", date(form), name, grams);
        if (method.equals("PUT") && mealId)
            return execute(db, "UPDATE meals SET food_name=?,grams=? WHERE id=?",
                name, grams, Integer.parseInt(path.substring(11)));
        throw new IllegalArgumentException();
    }

    private static int execute(Connection db, String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = db.prepareStatement(sql)) {
            for (int i=0; i<values.length; i++) statement.setObject(i+1, values[i]);
            return statement.executeUpdate();
        }
    }

    // Return all dates for history, or just one day when ?date= is supplied.
    private static String read(Connection db, String path, Map<String,String> query) throws SQLException {
        boolean filter = query.containsKey("date") && !path.equals("/api/foods");
        String sql;
        switch (path) {
            case "/api/foods":
                sql = "SELECT * FROM foods ORDER BY name";
                break;
            case "/api/meals":
                sql = "SELECT m.id,m.meal_date,f.name,m.grams FROM meals m JOIN foods f ON f.name=m.food_name"
                    + (filter ? " WHERE m.meal_date=?" : "") + " ORDER BY m.id DESC";
                break;
            case "/api/targets":
                sql = "SELECT * FROM targets" + (filter ? " WHERE target_date=?" : "");
                break;
            default: throw new IllegalArgumentException();
        }
        StringJoiner rows = new StringJoiner(",", "[", "]");
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            if (filter) ps.setString(1, date(query));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StringJoiner row = new StringJoiner(",", "{", "}");
                    if (!path.equals("/api/targets")) row.add("\"name\":" + quote(rs.getString("name")));
                    if (path.equals("/api/meals")) {
                        row.add("\"id\":" + rs.getInt("id"));
                        row.add("\"date\":" + quote(rs.getString("meal_date")));
                        row.add("\"grams\":" + rs.getDouble("grams"));
                    } else {
                        if (path.equals("/api/targets")) row.add("\"date\":" + quote(rs.getString("target_date")));
                        for (String key : NUTRIENTS) row.add(quote(key) + ":" + rs.getDouble(key));
                    }
                    rows.add(row.toString());
                }
            }
        }
        return rows.toString();
    }

    private static String quote(String text) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : text.toCharArray()) {
            if (c == '"' || c == '\\') out.append('\\');
            if (c < 32) out.append(String.format("\\u%04x", (int)c));
            else out.append(c);
        }
        return out.append('"').toString();
    }

    private static String error(String text) { return "{\"error\":" + quote(text) + "}"; }

    private static void send(HttpExchange request, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        request.getResponseHeaders().set("Content-Type","application/json; charset=utf-8");
        request.getResponseHeaders().set("Cache-Control","no-store");
        request.sendResponseHeaders(status, bytes.length);
        try (var stream = request.getResponseBody()) { stream.write(bytes); }
    }
}
