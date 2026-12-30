package src.web;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.UploadedFile;
import src.model.Complaint;
import src.model.Complaint.Status;
import src.model.Complaint.ValidationStatus;
import src.model.LostFoundItem;
import src.model.Suggestion;
import src.model.User;
import src.model.User.Role;
import src.util.ExcelUtil;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Javalin web application for the Public Park & Garden Maintenance Complaint Tracker.
 * Uses the shared MS Excel database (data/park_tracker.xlsx) alongside the Swing desktop app.
 */
public class WebMain {
    private static final String SESSION_COOKIE = "PARK_SESSION";
    private static final Map<String, User> SESSIONS = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        ExcelUtil.initializeDatabase();

        int port = 8080;
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isBlank()) {
            try {
                port = Integer.parseInt(envPort.trim());
            } catch (NumberFormatException ignored) {}
        }

        Javalin app = Javalin.create();

        app.get("/", WebMain::handleRoot);
        app.get("/health", ctx -> ctx.result("OK"));

        app.get("/login", ctx -> ctx.html(HtmlViews.loginPage(ctx.queryParam("msg"), ctx.queryParam("err"))));
        app.post("/login", WebMain::handleLogin);

        app.get("/register", ctx -> ctx.html(HtmlViews.registerPage(ctx.queryParam("err"))));
        app.post("/register", WebMain::handleRegister);
        app.get("/logout", WebMain::handleLogout);

        app.get("/citizen", WebMain::handleCitizenDashboard);
        app.post("/citizen/complaint", WebMain::handleCitizenComplaint);
        app.post("/citizen/feedback", WebMain::handleCitizenFeedback);
        app.post("/citizen/suggestion", WebMain::handleCitizenSuggestion);

        app.get("/admin", WebMain::handleAdminDashboard);
        app.post("/admin/assign", WebMain::handleAdminAssign);
        app.post("/admin/validate", WebMain::handleAdminValidate);
        app.post("/admin/status", WebMain::handleAdminStatus);
        app.post("/admin/suggestion", WebMain::handleAdminSuggestion);
        app.post("/admin/lostfound", WebMain::handleAdminLostFound);

        app.get("/staff", WebMain::handleStaffDashboard);
        app.post("/staff/update", WebMain::handleStaffUpdate);

        app.post("/lostfound/add", WebMain::handleLostFoundAdd);
        app.post("/lostfound/claim", WebMain::handleLostFoundClaim);

        app.get("/complaint", WebMain::handleComplaintDetails);
        app.get("/images/{file}", WebMain::handleImage);

        app.start("0.0.0.0", port);

        System.out.println("============================================================");
        System.out.println("  GreenSpace Park Care (Javalin Web App) Started");
        System.out.println("  Host/Port: http://0.0.0.0:" + port + " (http://localhost:" + port + ")");
        System.out.println("  Excel DB : " + new File(ExcelUtil.DB_FILE).getAbsolutePath());
        System.out.println("============================================================");
    }

    private static void handleRoot(Context ctx) throws IOException {
        User user = getCurrentUser(ctx);
        ctx.html(HtmlViews.welcomePage(
                ExcelUtil.loadComplaints(),
                ExcelUtil.loadSuggestions(),
                ExcelUtil.loadLostFoundItems(),
                user));
    }

    private static void handleLogin(Context ctx) throws IOException {
        String username = param(ctx, "username");
        String password = paramRaw(ctx, "password");
        for (User u : ExcelUtil.loadUsers()) {
            if (u.getUsername().equalsIgnoreCase(username) && u.getPassword().equals(password)) {
                String token = UUID.randomUUID().toString();
                SESSIONS.put(token, u);
                ctx.cookie(SESSION_COOKIE, token);
                ctx.redirect(HtmlViews.dashboardPath(u));
                return;
            }
        }
        ctx.redirect("/login?err=" + urlEnc("Invalid username or password."));
    }

    private static void handleRegister(Context ctx) throws IOException {
        String fullName = param(ctx, "fullName");
        String username = param(ctx, "username");
        String contact = param(ctx, "contact");
        String password = paramRaw(ctx, "password");
        String confirm = paramRaw(ctx, "confirm");
        String roleStr = param(ctx, "role");

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            ctx.redirect("/register?err=" + urlEnc("Full Name, Username, and Password are required."));
            return;
        }
        if (!password.equals(confirm)) {
            ctx.redirect("/register?err=" + urlEnc("Passwords do not match."));
            return;
        }
        Role role;
        try {
            role = Role.valueOf(roleStr.toUpperCase());
        } catch (Exception e) {
            role = Role.CITIZEN;
        }

        List<User> users = ExcelUtil.loadUsers();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                ctx.redirect("/register?err=" + urlEnc("Username already exists."));
                return;
            }
        }
        users.add(new User(username, password, fullName, contact, role));
        ExcelUtil.saveUsers(users);
        ctx.redirect("/login?msg=" + urlEnc("Account created! Sign in as " + username + "."));
    }

    private static void handleLogout(Context ctx) {
        String token = ctx.cookie(SESSION_COOKIE);
        if (token != null) SESSIONS.remove(token);
        ctx.removeCookie(SESSION_COOKIE);
        ctx.redirect("/login?msg=" + urlEnc("Logged out successfully."));
    }

    // ---------- Citizen ----------
    private static void handleCitizenDashboard(Context ctx) throws IOException {
        User user = requireRole(ctx, Role.CITIZEN);
        if (user == null) return;
        String status = ctx.queryParam("status");
        if (status == null || status.isBlank()) status = "ALL";
        ctx.html(HtmlViews.citizenDashboard(
                user,
                ExcelUtil.loadComplaints(),
                ExcelUtil.loadSuggestions(),
                ExcelUtil.loadLostFoundItems(),
                status,
                ctx.queryParam("msg"),
                ctx.queryParam("err")));
    }

    private static void handleCitizenComplaint(Context ctx) throws IOException {
        User user = requireRole(ctx, Role.CITIZEN);
        if (user == null) return;
        String park = param(ctx, "parkName");
        String loc = param(ctx, "location");
        String cat = param(ctx, "category");
        String desc = param(ctx, "description");
        boolean emergency = "true".equalsIgnoreCase(param(ctx, "emergency"));

        if (park.isEmpty() || loc.isEmpty() || desc.isEmpty()) {
            ctx.redirect("/citizen?err=" + urlEnc("Park Name, Location, and Description are required."));
            return;
        }

        String storedPath = "";
        UploadedFile uploaded = ctx.uploadedFile("image");
        if (uploaded != null && uploaded.size() > 0 && uploaded.filename() != null && !uploaded.filename().isBlank()) {
            new File(ExcelUtil.IMAGES_DIR).mkdirs();
            String safeName = new File(uploaded.filename()).getName().replaceAll("[^a-zA-Z0-9._-]", "_");
            Path dest = Path.of(ExcelUtil.IMAGES_DIR, System.currentTimeMillis() + "_" + safeName);
            try (InputStream in = uploaded.content()) {
                Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
            }
            storedPath = dest.toString().replace("\\", "/");
        }

        List<Complaint> list = ExcelUtil.loadComplaints();
        int nextId = list.stream().mapToInt(Complaint::getId).max().orElse(0) + 1;
        list.add(new Complaint(nextId, user.getUsername(), park, loc, cat, desc, storedPath, emergency));
        ExcelUtil.saveComplaints(list);
        ctx.redirect("/citizen?msg=" + urlEnc("Complaint #" + nextId + " submitted successfully."));
    }

    private static void handleCitizenFeedback(Context ctx) throws IOException {
        User user = requireRole(ctx, Role.CITIZEN);
        if (user == null) return;
        int id = parseInt(param(ctx, "id"), 0);
        int rating = Math.max(1, Math.min(5, parseInt(param(ctx, "rating"), 5)));
        String feedback = param(ctx, "feedback");

        List<Complaint> list = ExcelUtil.loadComplaints();
        boolean updated = false;
        for (Complaint c : list) {
            if (c.getId() == id && c.getCitizenUsername().equalsIgnoreCase(user.getUsername())) {
                c.setRating(rating);
                c.setFeedback(feedback);
                updated = true;
                break;
            }
        }
        if (updated) {
            ExcelUtil.saveComplaints(list);
            ctx.redirect("/citizen?msg=" + urlEnc("Feedback saved for Complaint #" + id + "."));
        } else {
            ctx.redirect("/citizen?err=" + urlEnc("Complaint not found."));
        }
    }

    private static void handleCitizenSuggestion(Context ctx) throws IOException {
        User user = requireRole(ctx, Role.CITIZEN);
        if (user == null) return;
        String park = param(ctx, "parkName");
        String title = param(ctx, "title");
        String desc = param(ctx, "description");
        if (park.isEmpty() || title.isEmpty() || desc.isEmpty()) {
            ctx.redirect("/citizen?err=" + urlEnc("All suggestion fields are required."));
            return;
        }
        List<Suggestion> list = ExcelUtil.loadSuggestions();
        int nextId = list.stream().mapToInt(Suggestion::getId).max().orElse(0) + 1;
        list.add(new Suggestion(nextId, user.getUsername(), park, title, desc));
        ExcelUtil.saveSuggestions(list);
        ctx.redirect("/citizen?msg=" + urlEnc("Suggestion #" + nextId + " submitted."));
    }

    // ---------- Admin ----------
    private static void handleAdminDashboard(Context ctx) throws IOException {
        User admin = requireRole(ctx, Role.ADMIN);
        if (admin == null) return;
        String status = ctx.queryParam("status");
        if (status == null || status.isBlank()) status = "ALL";
        String emerg = ctx.queryParam("emerg");
        if (emerg == null) emerg = "";
        String q = ctx.queryParam("q");
        if (q == null) q = "";

        ctx.html(HtmlViews.adminDashboard(
                admin,
                ExcelUtil.loadComplaints(),
                ExcelUtil.loadUsers(),
                ExcelUtil.loadSuggestions(),
                ExcelUtil.loadLostFoundItems(),
                status, emerg, q,
                ctx.queryParam("msg"),
                ctx.queryParam("err")));
    }

    private static void handleAdminAssign(Context ctx) throws IOException {
        if (requireRole(ctx, Role.ADMIN) == null) return;
        int id = parseInt(param(ctx, "id"), 0);
        String staff = param(ctx, "staff");
        List<Complaint> list = ExcelUtil.loadComplaints();
        for (Complaint c : list) {
            if (c.getId() == id) {
                c.setAssignedStaff(staff);
                c.setValidationStatus(ValidationStatus.VALIDATED);
                if (c.getStatus() == Status.PENDING) {
                    c.setStatus(Status.ASSIGNED);
                }
                break;
            }
        }
        ExcelUtil.saveComplaints(list);
        ctx.redirect("/admin?msg=" + urlEnc("Complaint #" + id + " assigned to " + staff + "."));
    }

    private static void handleAdminValidate(Context ctx) throws IOException {
        if (requireRole(ctx, Role.ADMIN) == null) return;
        int id = parseInt(param(ctx, "id"), 0);
        ValidationStatus vs = ValidationStatus.valueOf(param(ctx, "validation"));
        List<Complaint> list = ExcelUtil.loadComplaints();
        for (Complaint c : list) {
            if (c.getId() == id) {
                c.setValidationStatus(vs);
                if (vs == ValidationStatus.INVALID) {
                    c.setStatus(Status.REJECTED);
                }
                break;
            }
        }
        ExcelUtil.saveComplaints(list);
        ctx.redirect("/admin?msg=" + urlEnc("Complaint #" + id + " validation set to " + vs + "."));
    }

    private static void handleAdminStatus(Context ctx) throws IOException {
        if (requireRole(ctx, Role.ADMIN) == null) return;
        int id = parseInt(param(ctx, "id"), 0);
        Status st = Status.valueOf(param(ctx, "status"));
        List<Complaint> list = ExcelUtil.loadComplaints();
        for (Complaint c : list) {
            if (c.getId() == id) {
                c.setStatus(st);
                break;
            }
        }
        ExcelUtil.saveComplaints(list);
        ctx.redirect("/admin?msg=" + urlEnc("Complaint #" + id + " status updated to " + st + "."));
    }

    private static void handleAdminSuggestion(Context ctx) throws IOException {
        if (requireRole(ctx, Role.ADMIN) == null) return;
        int id = parseInt(param(ctx, "id"), 0);
        Suggestion.Status st = Suggestion.Status.valueOf(param(ctx, "status"));
        List<Suggestion> list = ExcelUtil.loadSuggestions();
        for (Suggestion s : list) {
            if (s.getId() == id) {
                s.setStatus(st);
                break;
            }
        }
        ExcelUtil.saveSuggestions(list);
        ctx.redirect("/admin?msg=" + urlEnc("Suggestion #" + id + " updated to " + st + "."));
    }

    private static void handleAdminLostFound(Context ctx) throws IOException {
        if (requireRole(ctx, Role.ADMIN) == null) return;
        int id = parseInt(param(ctx, "id"), 0);
        LostFoundItem.Status st = LostFoundItem.Status.valueOf(param(ctx, "status"));
        String claimedBy = param(ctx, "claimedBy");
        List<LostFoundItem> list = ExcelUtil.loadLostFoundItems();
        for (LostFoundItem item : list) {
            if (item.getId() == id) {
                item.setStatus(st);
                item.setClaimedBy(claimedBy);
                break;
            }
        }
        ExcelUtil.saveLostFoundItems(list);
        ctx.redirect("/admin?msg=" + urlEnc("Lost & Found item #" + id + " updated."));
    }

    // ---------- Staff ----------
    private static void handleStaffDashboard(Context ctx) throws IOException {
        User staff = requireRole(ctx, Role.STAFF);
        if (staff == null) return;
        ctx.html(HtmlViews.staffDashboard(
                staff,
                ExcelUtil.loadComplaints(),
                ExcelUtil.loadLostFoundItems(),
                ctx.queryParam("msg"),
                ctx.queryParam("err")));
    }

    private static void handleStaffUpdate(Context ctx) throws IOException {
        User staff = requireRole(ctx, Role.STAFF);
        if (staff == null) return;
        int id = parseInt(param(ctx, "id"), 0);
        Status st = Status.valueOf(param(ctx, "status"));
        String remarks = param(ctx, "remarks");

        List<Complaint> list = ExcelUtil.loadComplaints();
        for (Complaint c : list) {
            if (c.getId() == id && staff.getUsername().equalsIgnoreCase(c.getAssignedStaff())) {
                c.setStatus(st);
                c.setStaffRemarks(remarks);
                break;
            }
        }
        ExcelUtil.saveComplaints(list);
        ctx.redirect("/staff?msg=" + urlEnc("Task #" + id + " updated to " + st + "."));
    }

    // ---------- Shared ----------
    private static void handleLostFoundAdd(Context ctx) throws IOException {
        User user = getCurrentUser(ctx);
        if (user == null) {
            ctx.redirect("/login");
            return;
        }
        String itemName = param(ctx, "itemName");
        String parkName = param(ctx, "parkName");
        if (itemName.isEmpty() || parkName.isEmpty()) {
            ctx.redirect(HtmlViews.dashboardPath(user) + "?err=" + urlEnc("Item Name and Park Name are required."));
            return;
        }
        LostFoundItem.Type type = "FOUND".equalsIgnoreCase(param(ctx, "type"))
                ? LostFoundItem.Type.FOUND : LostFoundItem.Type.LOST;
        List<LostFoundItem> list = ExcelUtil.loadLostFoundItems();
        int nextId = list.stream().mapToInt(LostFoundItem::getId).max().orElse(0) + 1;
        list.add(new LostFoundItem(nextId, user.getUsername(), type, itemName, parkName,
                param(ctx, "location"), param(ctx, "description"), param(ctx, "contactInfo")));
        ExcelUtil.saveLostFoundItems(list);
        ctx.redirect(HtmlViews.dashboardPath(user) + "?msg=" + urlEnc("Lost & Found item #" + nextId + " recorded."));
    }

    private static void handleLostFoundClaim(Context ctx) throws IOException {
        User user = getCurrentUser(ctx);
        if (user == null) {
            ctx.redirect("/login");
            return;
        }
        int id = parseInt(param(ctx, "id"), 0);
        List<LostFoundItem> list = ExcelUtil.loadLostFoundItems();
        for (LostFoundItem item : list) {
            if (item.getId() == id) {
                item.setStatus(LostFoundItem.Status.CLAIMED);
                item.setClaimedBy(user.getUsername());
                break;
            }
        }
        ExcelUtil.saveLostFoundItems(list);
        ctx.redirect(HtmlViews.dashboardPath(user) + "?msg=" + urlEnc("Item #" + id + " marked as CLAIMED."));
    }

    private static void handleComplaintDetails(Context ctx) throws IOException {
        User user = getCurrentUser(ctx);
        if (user == null) {
            ctx.redirect("/login");
            return;
        }
        int id = parseInt(ctx.queryParam("id"), 0);
        for (Complaint c : ExcelUtil.loadComplaints()) {
            if (c.getId() == id) {
                if (user.getRole() == Role.CITIZEN && !c.getCitizenUsername().equalsIgnoreCase(user.getUsername())) {
                    ctx.status(403).html("<h1>403 - Forbidden</h1><p><a href='/citizen'>Back</a></p>");
                    return;
                }
                ctx.html(HtmlViews.complaintDetailsPage(c, user));
                return;
            }
        }
        ctx.status(404).html("<h1>Complaint not found</h1><p><a href='" + HtmlViews.dashboardPath(user) + "'>Back</a></p>");
    }

    private static void handleImage(Context ctx) throws IOException {
        String fileName = ctx.pathParam("file");
        if (fileName.isEmpty() || fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            ctx.status(400).result("Invalid image path");
            return;
        }
        Path imgPath = Path.of(ExcelUtil.IMAGES_DIR, fileName).normalize();
        if (!Files.exists(imgPath) || Files.isDirectory(imgPath)) {
            ctx.status(404).result("Image not found");
            return;
        }
        String lower = fileName.toLowerCase();
        String mime = lower.endsWith(".png") ? "image/png"
                : lower.endsWith(".gif") ? "image/gif"
                : lower.endsWith(".webp") ? "image/webp"
                : "image/jpeg";
        ctx.contentType(mime).result(Files.readAllBytes(imgPath));
    }

    // ---------- Helpers ----------
    private static User getCurrentUser(Context ctx) {
        String token = ctx.cookie(SESSION_COOKIE);
        return token == null ? null : SESSIONS.get(token);
    }

    private static User requireRole(Context ctx, Role role) {
        User u = getCurrentUser(ctx);
        if (u == null) {
            ctx.redirect("/login?err=" + urlEnc("Please sign in first."));
            return null;
        }
        if (u.getRole() != role) {
            ctx.redirect(HtmlViews.dashboardPath(u));
            return null;
        }
        return u;
    }

    private static String param(Context ctx, String name) {
        String val = ctx.formParam(name);
        return val == null ? "" : val.trim();
    }

    private static String paramRaw(Context ctx, String name) {
        String val = ctx.formParam(name);
        return val == null ? "" : val;
    }

    private static String urlEnc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static int parseInt(String s, int fallback) {
        try {
            return s == null ? fallback : Integer.parseInt(s.trim());
        } catch (Exception e) {
            return fallback;
        }
    }
}
