package src.web;

import src.model.Complaint;
import src.model.Complaint.Status;
import src.model.Complaint.ValidationStatus;
import src.model.LostFoundItem;
import src.model.Suggestion;
import src.model.User;
import src.model.User.Role;
import src.util.ExcelUtil;

import java.io.File;
import java.util.List;

/**
 * Generates high-contrast green-and-white nature-themed HTML views for the web application.
 */
public final class HtmlViews {
    private HtmlViews() {}

    public static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String layout(String title, String subtitle, String navRight, String msg, String err, String body) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'>")
          .append("<meta name='viewport' content='width=device-width,initial-scale=1'>")
          .append("<title>").append(esc(title)).append(" - GreenSpace Park Care</title>")
          .append("<style>")
          .append(":root{--dark:#144A1C;--green:#246C2E;--light:#388E3C;--mint:#EEF6EF;--border:#B8D8BD;--ink:#122016;--muted:#3E5444;--danger:#B71C1C;--amber:#CC4E00;--info:#0D47A1;}")
          .append("*{box-sizing:border-box;font-family:'Segoe UI',system-ui,-apple-system,sans-serif;}")
          .append("body{margin:0;background:var(--mint);color:var(--ink);line-height:1.5;}")
          .append("header{background:var(--dark);color:#fff;padding:16px 28px;display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;box-shadow:0 2px 8px rgba(0,0,0,.15);}")
          .append("header h1{margin:0;font-size:22px;color:#fff;} header p{margin:2px 0 0;font-size:13px;color:#DCEFE0;}")
          .append(".nav{display:flex;gap:10px;align-items:center;flex-wrap:wrap;}")
          .append(".container{max-width:1240px;margin:22px auto;padding:0 18px 40px;}")
          .append(".card{background:#fff;border:1px solid var(--border);border-radius:10px;padding:18px 20px;margin-bottom:18px;box-shadow:0 2px 6px rgba(20,74,28,.06);}")
          .append(".grid4{display:grid;grid-template-columns:repeat(auto-fit,minmax(190px,1fr));gap:14px;margin-bottom:18px;}")
          .append(".grid3{display:grid;grid-template-columns:repeat(auto-fit,minmax(260px,1fr));gap:14px;margin-bottom:18px;}")
          .append(".grid2{display:grid;grid-template-columns:repeat(auto-fit,minmax(340px,1fr));gap:16px;}")
          .append(".stat{background:#fff;border:1px solid var(--border);border-top:4px solid var(--green);border-radius:10px;padding:14px 16px;}")
          .append(".stat .val{font-size:28px;font-weight:700;color:var(--dark);} .stat .lbl{font-size:13px;font-weight:600;color:var(--muted);}")
          .append(".stat.danger{border-top-color:var(--danger);} .stat.danger .val{color:var(--danger);}")
          .append(".stat.info{border-top-color:var(--info);} .stat.info .val{color:var(--info);}")
          .append(".stat.warn{border-top-color:var(--amber);} .stat.warn .val{color:var(--amber);}")
          .append(".btn{display:inline-block;padding:8px 15px;border-radius:7px;font-size:13px;font-weight:600;text-decoration:none;cursor:pointer;border:1px solid transparent;}")
          .append(".btn-primary{background:var(--green);color:#fff;border-color:var(--dark);} .btn-primary:hover{background:var(--dark);}")
          .append(".btn-secondary{background:#fff;color:var(--dark);border-color:var(--green);} .btn-secondary:hover{background:#E3F1E5;}")
          .append(".btn-danger{background:var(--danger);color:#fff;} .btn-danger:hover{background:#8E1515;}")
          .append(".btn-warn{background:var(--amber);color:#fff;} .btn-sm{padding:5px 10px;font-size:12px;}")
          .append(".alert{padding:12px 16px;border-radius:8px;margin-bottom:16px;font-weight:600;}")
          .append(".alert-ok{background:#DCF2DF;color:#144A1C;border:1px solid #88C991;}")
          .append(".alert-err{background:#FDE8EA;color:#8E1515;border:1px solid #E5989F;}")
          .append("h2,h3{color:var(--dark);margin-top:0;}")
          .append("label{display:block;font-weight:600;font-size:13px;color:var(--dark);margin-bottom:4px;}")
          .append("input[type=text],input[type=password],input[type=file],select,textarea{width:100%;padding:8px 10px;border:1px solid #9AC1A0;border-radius:6px;background:#fff;color:var(--ink);font-size:13px;margin-bottom:10px;}")
          .append("table{width:100%;border-collapse:collapse;font-size:13px;background:#fff;}")
          .append("th{background:var(--dark);color:#fff;text-align:left;padding:10px;font-weight:600;white-space:nowrap;}")
          .append("td{padding:9px 10px;border-bottom:1px solid #E1EFE3;vertical-align:top;color:var(--ink);}")
          .append("tr:nth-child(even) td{background:#F7FBF8;} tr.emerg td{background:#FFEBEE;}")
          .append(".badge{display:inline-block;padding:3px 8px;border-radius:12px;font-size:11px;font-weight:700;}")
          .append(".b-resolved,.b-validated,.b-implemented,.b-claimed{background:#DCF2DF;color:#144A1C;}")
          .append(".b-pending,.b-pending_review,.b-new,.b-open{background:#FFF3E0;color:#B24500;}")
          .append(".b-assigned,.b-in_progress,.b-under_review{background:#E3F2FD;color:#0D47A1;}")
          .append(".b-rejected,.b-invalid,.b-emerg{background:#FFCDD2;color:#9A0007;}")
          .append(".table-wrap{overflow-x:auto;} .inline-form{display:flex;gap:6px;align-items:center;flex-wrap:wrap;}")
          .append(".inline-form select,.inline-form input{width:auto;margin:0;padding:4px 6px;font-size:12px;}")
          .append("code{background:#EEF6EF;color:#144A1C;padding:2px 6px;border-radius:4px;font-weight:600;}")
          .append("</style></head><body>")
          .append("<header><div><h1>").append(esc(title)).append("</h1><p>").append(esc(subtitle)).append("</p></div>")
          .append("<div class='nav'>").append(navRight).append("</div></header>")
          .append("<div class='container'>");

        if (msg != null && !msg.isBlank()) {
            sb.append("<div class='alert alert-ok'>").append(esc(msg)).append("</div>");
        }
        if (err != null && !err.isBlank()) {
            sb.append("<div class='alert alert-err'>").append(esc(err)).append("</div>");
        }
        sb.append(body).append("</div></body></html>");
        return sb.toString();
    }

    private static String badge(String text) {
        String cls = "b-" + text.toLowerCase();
        return "<span class='badge " + esc(cls) + "'>" + esc(text) + "</span>";
    }

    public static String welcomePage(List<Complaint> complaints, List<Suggestion> suggestions, List<LostFoundItem> items, User currentUser) {
        long resolved = complaints.stream().filter(c -> c.getStatus() == Status.RESOLVED).count();
        String nav = currentUser == null
                ? "<a class='btn btn-secondary' href='/login'>Sign In</a><a class='btn btn-primary' href='/register'>Register</a>"
                : "<a class='btn btn-primary' href='" + dashboardPath(currentUser) + "'>Go to Dashboard</a><a class='btn btn-secondary' href='/logout'>Logout</a>";

        StringBuilder body = new StringBuilder();
        body.append("<div class='card'>")
            .append("<h2>Keep Our Public Parks Clean, Safe &amp; Green</h2>")
            .append("<p>Report garbage accumulation, damaged benches, broken streetlights, playground hazards, water leaks, or emergencies directly from your browser. All updates are saved live in the shared MS Excel database (<code>data/park_tracker.xlsx</code>).</p>")
            .append("<div style='display:flex;gap:10px;flex-wrap:wrap;margin-top:12px;'>")
            .append("<a class='btn btn-primary' href='/login'>Login to Dashboard</a>")
            .append("<a class='btn btn-secondary' href='/register'>Create Citizen Account</a>")
            .append("</div></div>")
            .append("<div class='grid4'>")
            .append(statCard("Total Complaints", String.valueOf(complaints.size()), ""))
            .append(statCard("Issues Resolved", String.valueOf(resolved), ""))
            .append(statCard("Citizen Suggestions", String.valueOf(suggestions.size()), "info"))
            .append(statCard("Lost & Found Items", String.valueOf(items.size()), "warn"))
            .append("</div>")
            .append("<div class='grid3'>")
            .append("<div class='card'><h3>Citizens &amp; Visitors</h3><ul><li>Submit maintenance &amp; emergency reports</li><li>Upload photo evidence from browser</li><li>Track validation &amp; repair status</li><li>Rate resolved work &amp; share suggestions</li></ul></div>")
            .append("<div class='card'><h3>Park Administrators</h3><ul><li>Monitor all complaints &amp; emergencies</li><li>Validate complaint dates &amp; authenticity</li><li>Assign tasks to maintenance staff</li><li>Manage suggestions &amp; Lost &amp; Found</li></ul></div>")
            .append("<div class='card'><h3>Maintenance Staff</h3><ul><li>View assigned park repair tasks</li><li>Prioritize emergency hazards</li><li>Inspect uploaded site photos</li><li>Update status &amp; work remarks</li></ul></div>")
            .append("</div>");

        return layout("GreenSpace Park Care — Web Portal",
                "Public Park & Garden Maintenance Complaint Tracker  |  Java Web + MS Excel",
                nav, null, null, body.toString());
    }

    public static String loginPage(String msg, String err) {
        String nav = "<a class='btn btn-secondary' href='/'>Home</a><a class='btn btn-primary' href='/register'>Register</a>";
        String body = "<div class='card' style='max-width:460px;margin:20px auto;'>"
                + "<h2>Sign In</h2>"
                + "<form method='post' action='/login'>"
                + "<label>Username</label><input type='text' name='username' required>"
                + "<label>Password</label><input type='password' name='password' required>"
                + "<button class='btn btn-primary' type='submit' style='width:100%;'>Login</button>"
                + "</form>"
                + "<hr style='border:none;border-top:1px solid #D8EADB;margin:16px 0;'>"
                + "<div style='font-size:13px;'><strong>Demo Accounts:</strong><br>"
                + "Citizen: <code>citizen1</code> / <code>citizen123</code><br>"
                + "Admin: <code>admin</code> / <code>admin123</code><br>"
                + "Staff: <code>staff1</code> / <code>staff123</code></div>"
                + "</div>";
        return layout("Account Sign In", "Citizens, Park Administrators & Maintenance Staff", nav, msg, err, body);
    }

    public static String registerPage(String err) {
        String nav = "<a class='btn btn-secondary' href='/'>Home</a><a class='btn btn-primary' href='/login'>Sign In</a>";
        String body = "<div class='card' style='max-width:480px;margin:16px auto;'>"
                + "<h2>Create Account</h2>"
                + "<form method='post' action='/register'>"
                + "<label>Full Name</label><input type='text' name='fullName' required>"
                + "<label>Username</label><input type='text' name='username' required>"
                + "<label>Phone / Email</label><input type='text' name='contact'>"
                + "<label>Password</label><input type='password' name='password' required>"
                + "<label>Confirm Password</label><input type='password' name='confirm' required>"
                + "<label>Role</label><select name='role'>"
                + "<option value='CITIZEN'>CITIZEN</option>"
                + "<option value='STAFF'>STAFF</option>"
                + "<option value='ADMIN'>ADMIN</option>"
                + "</select>"
                + "<button class='btn btn-primary' type='submit' style='width:100%;'>Register</button>"
                + "</form></div>";
        return layout("User Registration", "Register for Public Park Maintenance Tracker", nav, null, err, body);
    }

    public static String citizenDashboard(User user, List<Complaint> allComplaints, List<Suggestion> suggestions,
                                          List<LostFoundItem> items, String statusFilter, String msg, String err) {
        List<Complaint> mine = allComplaints.stream()
                .filter(c -> c.getCitizenUsername().equalsIgnoreCase(user.getUsername()))
                .toList();
        long active = mine.stream().filter(c -> c.getStatus() != Status.RESOLVED && c.getStatus() != Status.REJECTED).count();
        long resolved = mine.stream().filter(c -> c.getStatus() == Status.RESOLVED).count();
        long emerg = mine.stream().filter(Complaint::isEmergency).count();

        String nav = "<a class='btn btn-secondary' href='/'>Home</a><a class='btn btn-secondary' href='/logout'>Logout (" + esc(user.getUsername()) + ")</a>";
        StringBuilder body = new StringBuilder();

        body.append("<div class='grid4'>")
            .append(statCard("My Complaints", String.valueOf(mine.size()), ""))
            .append(statCard("Active / Pending", String.valueOf(active), "info"))
            .append(statCard("Resolved", String.valueOf(resolved), ""))
            .append(statCard("Emergency Reports", String.valueOf(emerg), "danger"))
            .append("</div>");

        // Submit complaint form + quick emergency toggle
        body.append("<div class='grid2'>")
            .append("<div class='card'><h3>Submit Maintenance or Emergency Complaint</h3>")
            .append("<form method='post' action='/citizen/complaint' enctype='multipart/form-data'>")
            .append("<label>Park / Garden Name</label><input type='text' name='parkName' list='parks' placeholder='e.g. Central Botanical Garden' required>")
            .append("<datalist id='parks'><option value='Central Botanical Garden'><option value=\"Greenwood Children's Park\"><option value='Lakeside Walk Park'><option value='Sunrise Heritage Garden'><option value='City Rose Garden'></datalist>")
            .append("<label>Specific Location</label><input type='text' name='location' placeholder='e.g. Near East Gate Bench #4' required>")
            .append("<label>Category</label><select name='category'>");
        for (String cat : Complaint.CATEGORIES) {
            body.append("<option value='").append(esc(cat)).append("'>").append(esc(cat)).append("</option>");
        }
        body.append("</select>")
            .append("<label>Description</label><textarea name='description' rows='3' required></textarea>")
            .append("<label>Upload Problem Photo (optional)</label><input type='file' name='image' accept='image/*'>")
            .append("<label style='display:flex;align-items:center;gap:8px;color:#B71C1C;'><input type='checkbox' name='emergency' value='true' style='width:auto;margin:0;'> Mark as EMERGENCY PRIORITY</label>")
            .append("<button class='btn btn-primary' type='submit' style='margin-top:8px;'>Submit Complaint</button>")
            .append("</form></div>");

        // Suggestions & Lost/Found quick forms
        body.append("<div>")
            .append("<div class='card'><h3>Submit Park Suggestion</h3>")
            .append("<form method='post' action='/citizen/suggestion'>")
            .append("<label>Park Name</label><input type='text' name='parkName' value='Central Botanical Garden' required>")
            .append("<label>Suggestion Title</label><input type='text' name='title' required>")
            .append("<label>Details</label><textarea name='description' rows='2' required></textarea>")
            .append("<button class='btn btn-primary' type='submit'>Submit Suggestion</button>")
            .append("</form></div>")
            .append("<div class='card'><h3>Report Lost or Found Item</h3>")
            .append("<form method='post' action='/lostfound/add'>")
            .append("<div class='inline-form' style='margin-bottom:8px;'><select name='type'><option value='LOST'>LOST</option><option value='FOUND'>FOUND</option></select>")
            .append("<input type='text' name='itemName' placeholder='Item name' required style='flex:1;'></div>")
            .append("<input type='text' name='parkName' placeholder='Park name' required>")
            .append("<input type='text' name='location' placeholder='Spot / Gate'>")
            .append("<input type='text' name='contactInfo' placeholder='Contact phone/email' value='").append(esc(user.getContact())).append("'>")
            .append("<input type='text' name='description' placeholder='Description'>")
            .append("<button class='btn btn-secondary' type='submit'>Report Item</button>")
            .append("</form></div></div></div>");

        // My Complaints History Table
        body.append("<div class='card'><div style='display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:10px;margin-bottom:10px;'>")
            .append("<h3 style='margin:0;'>My Complaints &amp; History</h3>")
            .append("<form method='get' action='/citizen' class='inline-form'><label style='margin:0;'>Filter:</label><select name='status' onchange='this.form.submit()'>");
        for (String opt : new String[]{"ALL", "PENDING", "ASSIGNED", "IN_PROGRESS", "RESOLVED", "REJECTED"}) {
            body.append("<option value='").append(opt).append("'").append(opt.equals(statusFilter) ? " selected" : "").append(">").append(opt).append("</option>");
        }
        body.append("</select></form></div><div class='table-wrap'><table><thead><tr>")
            .append("<th>ID</th><th>Date</th><th>Park &amp; Location</th><th>Category</th><th>Priority</th><th>Status</th><th>Validation</th><th>Staff</th><th>Feedback &amp; Rating</th><th>Details</th>")
            .append("</tr></thead><tbody>");

        for (Complaint c : mine) {
            if (!"ALL".equals(statusFilter) && !c.getStatus().name().equals(statusFilter)) continue;
            body.append("<tr").append(c.isEmergency() ? " class='emerg'" : "").append(">")
                .append("<td>#").append(c.getId()).append("</td>")
                .append("<td>").append(esc(c.getDateReported().format(ExcelUtil.DISPLAY_FORMAT))).append("</td>")
                .append("<td><strong>").append(esc(c.getParkName())).append("</strong><br>").append(esc(c.getLocation())).append("</td>")
                .append("<td>").append(esc(c.getCategory())).append("</td>")
                .append("<td>").append(c.isEmergency() ? "<span class='badge b-emerg'>EMERGENCY</span>" : "Normal").append("</td>")
                .append("<td>").append(badge(c.getStatus().name())).append("</td>")
                .append("<td>").append(badge(c.getValidationStatus().name())).append("</td>")
                .append("<td>").append(c.getAssignedStaff().isEmpty() ? "-" : esc(c.getAssignedStaff())).append("</td>")
                .append("<td>")
                .append("<form method='post' action='/citizen/feedback' class='inline-form'>")
                .append("<input type='hidden' name='id' value='").append(c.getId()).append("'>")
                .append("<select name='rating'>");
            for (int r = 5; r >= 1; r--) {
                body.append("<option value='").append(r).append("'").append(c.getRating() == r ? " selected" : "").append(">").append(r).append("★</option>");
            }
            body.append("</select><input type='text' name='feedback' value='").append(esc(c.getFeedback())).append("' placeholder='Feedback'>")
                .append("<button class='btn btn-warn btn-sm' type='submit'>Save</button></form></td>")
                .append("<td><a class='btn btn-secondary btn-sm' href='/complaint?id=").append(c.getId()).append("'>View</a></td>")
                .append("</tr>");
        }
        body.append("</tbody></table></div></div>");

        // Suggestions & Lost/Found Tables
        body.append(suggestionsTable(suggestions, false));
        body.append(lostFoundTable(items, true, false));

        return layout("Citizen Portal — " + user.getFullName(),
                "Submit park issues, attach photos, track status, and contribute suggestions",
                nav, msg, err, body.toString());
    }

    public static String adminDashboard(User admin, List<Complaint> complaints, List<User> users,
                                        List<Suggestion> suggestions, List<LostFoundItem> items,
                                        String statusFilter, String emergFilter, String query, String msg, String err) {
        long pending = complaints.stream().filter(c -> c.getStatus() == Status.PENDING).count();
        long inProg = complaints.stream().filter(c -> c.getStatus() == Status.ASSIGNED || c.getStatus() == Status.IN_PROGRESS).count();
        long resolved = complaints.stream().filter(c -> c.getStatus() == Status.RESOLVED).count();
        long emerg = complaints.stream().filter(c -> c.isEmergency() && c.getStatus() != Status.RESOLVED && c.getStatus() != Status.REJECTED).count();
        List<User> staffList = users.stream().filter(u -> u.getRole() == Role.STAFF).toList();

        String nav = "<a class='btn btn-secondary' href='/'>Home</a><a class='btn btn-secondary' href='/logout'>Logout (" + esc(admin.getUsername()) + ")</a>";
        StringBuilder body = new StringBuilder();

        body.append("<div class='grid4'>")
            .append(statCard("Total Complaints", String.valueOf(complaints.size()), ""))
            .append(statCard("Pending", String.valueOf(pending), "warn"))
            .append(statCard("Assigned / In Progress", String.valueOf(inProg), "info"))
            .append(statCard("Resolved (" + emerg + " Active Emerg.)", String.valueOf(resolved), emerg > 0 ? "danger" : ""))
            .append("</div>");

        body.append("<div class='card'><div style='display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:10px;margin-bottom:12px;'>")
            .append("<h3 style='margin:0;'>All Complaints, Validation &amp; Assignment</h3>")
            .append("<form method='get' action='/admin' class='inline-form'>")
            .append("<input type='text' name='q' value='").append(esc(query)).append("' placeholder='Search park/citizen...'>")
            .append("<select name='status'>");
        for (String opt : new String[]{"ALL", "PENDING", "ASSIGNED", "IN_PROGRESS", "RESOLVED", "REJECTED"}) {
            body.append("<option value='").append(opt).append("'").append(opt.equals(statusFilter) ? " selected" : "").append(">").append(opt).append("</option>");
        }
        body.append("</select><label style='display:flex;align-items:center;gap:4px;margin:0;'><input type='checkbox' name='emerg' value='1'").append("1".equals(emergFilter) ? " checked" : "").append(" style='width:auto;margin:0;'> Emergencies</label>")
            .append("<button class='btn btn-primary btn-sm' type='submit'>Filter</button></form></div>")
            .append("<div class='table-wrap'><table><thead><tr>")
            .append("<th>ID</th><th>Date &amp; Citizen</th><th>Park &amp; Issue</th><th>Priority</th><th>Status</th><th>Validation Tracker</th><th>Assign Staff</th><th>Details</th>")
            .append("</tr></thead><tbody>");

        String qLow = query == null ? "" : query.trim().toLowerCase();
        for (Complaint c : complaints) {
            if (!"ALL".equals(statusFilter) && !c.getStatus().name().equals(statusFilter)) continue;
            if ("1".equals(emergFilter) && !c.isEmergency()) continue;
            if (!qLow.isEmpty()) {
                String hay = (c.getParkName() + " " + c.getLocation() + " " + c.getCitizenUsername() + " " + c.getCategory() + " " + c.getDescription()).toLowerCase();
                if (!hay.contains(qLow)) continue;
            }

            body.append("<tr").append(c.isEmergency() ? " class='emerg'" : "").append(">")
                .append("<td>#").append(c.getId()).append("</td>")
                .append("<td>").append(esc(c.getDateReported().format(ExcelUtil.DISPLAY_FORMAT))).append("<br>By: <strong>").append(esc(c.getCitizenUsername())).append("</strong></td>")
                .append("<td><strong>").append(esc(c.getParkName())).append("</strong> (").append(esc(c.getLocation())).append(")<br><em>").append(esc(c.getCategory())).append("</em></td>")
                .append("<td>").append(c.isEmergency() ? "<span class='badge b-emerg'>EMERGENCY</span>" : "Normal").append("</td>")
                .append("<td><form method='post' action='/admin/status' class='inline-form'>")
                .append("<input type='hidden' name='id' value='").append(c.getId()).append("'><select name='status'>");
            for (Status st : Status.values()) {
                body.append("<option value='").append(st.name()).append("'").append(c.getStatus() == st ? " selected" : "").append(">").append(st.name()).append("</option>");
            }
            body.append("</select><button class='btn btn-warn btn-sm' type='submit'>Save</button></form></td>")
                .append("<td><form method='post' action='/admin/validate' class='inline-form'>")
                .append("<input type='hidden' name='id' value='").append(c.getId()).append("'><select name='validation'>");
            for (ValidationStatus vs : ValidationStatus.values()) {
                body.append("<option value='").append(vs.name()).append("'").append(c.getValidationStatus() == vs ? " selected" : "").append(">").append(vs.name()).append("</option>");
            }
            body.append("</select><button class='btn btn-secondary btn-sm' type='submit'>Update</button></form></td>")
                .append("<td><form method='post' action='/admin/assign' class='inline-form'>")
                .append("<input type='hidden' name='id' value='").append(c.getId()).append("'><select name='staff'>");
            for (User stUser : staffList) {
                body.append("<option value='").append(esc(stUser.getUsername())).append("'").append(stUser.getUsername().equalsIgnoreCase(c.getAssignedStaff()) ? " selected" : "").append(">").append(esc(stUser.getUsername())).append("</option>");
            }
            body.append("</select><button class='btn btn-primary btn-sm' type='submit'>Assign</button></form></td>")
                .append("<td><a class='btn btn-secondary btn-sm' href='/complaint?id=").append(c.getId()).append("'>View</a></td>")
                .append("</tr>");
        }
        body.append("</tbody></table></div></div>");

        body.append(suggestionsTable(suggestions, true));
        body.append(lostFoundTable(items, false, true));

        // Registered Users table
        body.append("<div class='card'><h3>Registered Users &amp; Staff Directory</h3><div class='table-wrap'><table><thead><tr><th>Username</th><th>Full Name</th><th>Contact</th><th>Role</th></tr></thead><tbody>");
        for (User u : users) {
            body.append("<tr><td><strong>").append(esc(u.getUsername())).append("</strong></td><td>").append(esc(u.getFullName()))
                .append("</td><td>").append(esc(u.getContact())).append("</td><td>").append(badge(u.getRole().name())).append("</td></tr>");
        }
        body.append("</tbody></table></div></div>");

        return layout("Admin Console — " + admin.getFullName(),
                "Validate complaints, assign maintenance staff, resolve issues & manage park data",
                nav, msg, err, body.toString());
    }

    public static String staffDashboard(User staff, List<Complaint> allComplaints, List<LostFoundItem> items, String msg, String err) {
        List<Complaint> assigned = allComplaints.stream()
                .filter(c -> staff.getUsername().equalsIgnoreCase(c.getAssignedStaff()))
                .toList();
        long inProg = assigned.stream().filter(c -> c.getStatus() == Status.IN_PROGRESS).count();
        long resolved = assigned.stream().filter(c -> c.getStatus() == Status.RESOLVED).count();
        long emerg = assigned.stream().filter(c -> c.isEmergency() && c.getStatus() != Status.RESOLVED && c.getStatus() != Status.REJECTED).count();

        String nav = "<a class='btn btn-secondary' href='/'>Home</a><a class='btn btn-secondary' href='/logout'>Logout (" + esc(staff.getUsername()) + ")</a>";
        StringBuilder body = new StringBuilder();

        body.append("<div class='grid4'>")
            .append(statCard("Assigned to Me", String.valueOf(assigned.size()), ""))
            .append(statCard("In Progress", String.valueOf(inProg), "info"))
            .append(statCard("Completed", String.valueOf(resolved), ""))
            .append(statCard("Active Emergencies", String.valueOf(emerg), "danger"))
            .append("</div>");

        body.append("<div class='card'><h3>My Assigned Maintenance Tasks</h3><div class='table-wrap'><table><thead><tr>")
            .append("<th>ID</th><th>Date</th><th>Park &amp; Location</th><th>Category</th><th>Priority</th><th>Update Progress &amp; Remarks</th><th>Details</th>")
            .append("</tr></thead><tbody>");
        for (Complaint c : assigned) {
            body.append("<tr").append(c.isEmergency() ? " class='emerg'" : "").append(">")
                .append("<td>#").append(c.getId()).append("</td>")
                .append("<td>").append(esc(c.getDateReported().format(ExcelUtil.DISPLAY_FORMAT))).append("</td>")
                .append("<td><strong>").append(esc(c.getParkName())).append("</strong><br>").append(esc(c.getLocation())).append("</td>")
                .append("<td>").append(esc(c.getCategory())).append("</td>")
                .append("<td>").append(c.isEmergency() ? "<span class='badge b-emerg'>EMERGENCY</span>" : "Normal").append("</td>")
                .append("<td><form method='post' action='/staff/update' class='inline-form'>")
                .append("<input type='hidden' name='id' value='").append(c.getId()).append("'><select name='status'>");
            for (Status st : new Status[]{Status.IN_PROGRESS, Status.RESOLVED, Status.REJECTED}) {
                body.append("<option value='").append(st.name()).append("'").append(c.getStatus() == st ? " selected" : "").append(">").append(st.name()).append("</option>");
            }
            body.append("</select><input type='text' name='remarks' value='").append(esc(c.getStaffRemarks())).append("' placeholder='Work remarks'>")
                .append("<button class='btn btn-primary btn-sm' type='submit'>Update</button></form></td>")
                .append("<td><a class='btn btn-secondary btn-sm' href='/complaint?id=").append(c.getId()).append("'>View</a></td>")
                .append("</tr>");
        }
        body.append("</tbody></table></div></div>");

        body.append(lostFoundTable(items, true, false));

        return layout("Staff Portal — " + staff.getFullName(),
                "Inspect assigned tasks, upload status updates & manage Lost & Found",
                nav, msg, err, body.toString());
    }

    public static String complaintDetailsPage(Complaint c, User currentUser) {
        String backUrl = dashboardPath(currentUser);
        String nav = "<a class='btn btn-secondary' href='" + backUrl + "'>Back to Dashboard</a><a class='btn btn-secondary' href='/logout'>Logout</a>";
        StringBuilder body = new StringBuilder();
        body.append("<div class='grid2'>")
            .append("<div class='card'><h3>Complaint #").append(c.getId()).append(" Summary</h3>")
            .append("<table>")
            .append(detailRow("Reported By", c.getCitizenUsername()))
            .append(detailRow("Park Name", c.getParkName()))
            .append(detailRow("Location", c.getLocation()))
            .append(detailRow("Category", c.getCategory()))
            .append(detailRow("Emergency", c.isEmergency() ? "YES (Urgent)" : "No"))
            .append(detailRow("Status", c.getStatus().name()))
            .append(detailRow("Validation", c.getValidationStatus().name()))
            .append(detailRow("Date Reported", c.getDateReported().format(ExcelUtil.DISPLAY_FORMAT)))
            .append(detailRow("Last Updated", c.getLastUpdated().format(ExcelUtil.DISPLAY_FORMAT)))
            .append(detailRow("Assigned Staff", c.getAssignedStaff().isEmpty() ? "Unassigned" : c.getAssignedStaff()))
            .append(detailRow("Staff Remarks", c.getStaffRemarks().isEmpty() ? "-" : c.getStaffRemarks()))
            .append(detailRow("Rating", c.getRating() > 0 ? c.getRating() + " / 5" : "Not rated"))
            .append(detailRow("Feedback", c.getFeedback().isEmpty() ? "-" : c.getFeedback()))
            .append("</table>")
            .append("<div style='margin-top:12px;'><strong>Description:</strong><p style='background:#EEF6EF;padding:10px;border-radius:6px;'>")
            .append(esc(c.getDescription())).append("</p></div></div>")
            .append("<div class='card'><h3>Uploaded Photo Evidence</h3>");

        if (!c.getImagePath().isEmpty() && new File(c.getImagePath()).exists()) {
            String filename = new File(c.getImagePath()).getName();
            body.append("<img src='/images/").append(esc(filename)).append("' alt='Complaint Photo' style='max-width:100%;max-height:420px;border-radius:8px;border:1px solid #B8D8BD;'>");
        } else {
            body.append("<p style='color:#3E5444;'>No photo attached to this complaint.</p>");
        }
        body.append("</div></div>");

        return layout("Complaint #" + c.getId() + " Details",
                c.getParkName() + " — " + c.getLocation(),
                nav, null, null, body.toString());
    }

    private static String suggestionsTable(List<Suggestion> suggestions, boolean adminActions) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='card'><h3>Citizen Suggestions</h3><div class='table-wrap'><table><thead><tr>")
          .append("<th>ID</th><th>Date</th><th>Park</th><th>Title</th><th>Details</th><th>By</th><th>Status</th>")
          .append("</tr></thead><tbody>");
        for (Suggestion s : suggestions) {
            sb.append("<tr><td>#").append(s.getId()).append("</td>")
              .append("<td>").append(esc(s.getDateSubmitted().format(ExcelUtil.DISPLAY_FORMAT))).append("</td>")
              .append("<td>").append(esc(s.getParkName())).append("</td>")
              .append("<td><strong>").append(esc(s.getTitle())).append("</strong></td>")
              .append("<td>").append(esc(s.getDescription())).append("</td>")
              .append("<td>").append(esc(s.getCitizenUsername())).append("</td><td>");
            if (adminActions) {
                sb.append("<form method='post' action='/admin/suggestion' class='inline-form'><input type='hidden' name='id' value='").append(s.getId()).append("'><select name='status'>");
                for (Suggestion.Status st : Suggestion.Status.values()) {
                    sb.append("<option value='").append(st.name()).append("'").append(s.getStatus() == st ? " selected" : "").append(">").append(st.name()).append("</option>");
                }
                sb.append("</select><button class='btn btn-primary btn-sm' type='submit'>Save</button></form>");
            } else {
                sb.append(badge(s.getStatus().name()));
            }
            sb.append("</td></tr>");
        }
        sb.append("</tbody></table></div></div>");
        return sb.toString();
    }

    private static String lostFoundTable(List<LostFoundItem> items, boolean canClaim, boolean adminActions) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='card'><h3>Lost &amp; Found Desk</h3><div class='table-wrap'><table><thead><tr>")
          .append("<th>ID</th><th>Date</th><th>Type</th><th>Item</th><th>Park &amp; Location</th><th>Contact</th><th>Status</th><th>Claimed By</th>")
          .append((canClaim || adminActions) ? "<th>Action</th>" : "")
          .append("</tr></thead><tbody>");
        for (LostFoundItem item : items) {
            sb.append("<tr><td>#").append(item.getId()).append("</td>")
              .append("<td>").append(esc(item.getDateReported().format(ExcelUtil.DISPLAY_FORMAT))).append("</td>")
              .append("<td>").append(badge(item.getType().name())).append("</td>")
              .append("<td><strong>").append(esc(item.getItemName())).append("</strong><br>").append(esc(item.getDescription())).append("</td>")
              .append("<td>").append(esc(item.getParkName())).append(" (").append(esc(item.getLocation())).append(")</td>")
              .append("<td>").append(esc(item.getContactInfo())).append("</td>")
              .append("<td>").append(badge(item.getStatus().name())).append("</td>")
              .append("<td>").append(item.getClaimedBy().isEmpty() ? "-" : esc(item.getClaimedBy())).append("</td>");
            if (adminActions) {
                sb.append("<td><form method='post' action='/admin/lostfound' class='inline-form'><input type='hidden' name='id' value='").append(item.getId()).append("'><select name='status'>");
                for (LostFoundItem.Status st : LostFoundItem.Status.values()) {
                    sb.append("<option value='").append(st.name()).append("'").append(item.getStatus() == st ? " selected" : "").append(">").append(st.name()).append("</option>");
                }
                sb.append("</select><input type='text' name='claimedBy' value='").append(esc(item.getClaimedBy())).append("' placeholder='Claimer'><button class='btn btn-primary btn-sm' type='submit'>Save</button></form></td>");
            } else if (canClaim) {
                sb.append("<td>");
                if (item.getStatus() == LostFoundItem.Status.OPEN) {
                    sb.append("<form method='post' action='/lostfound/claim' class='inline-form'><input type='hidden' name='id' value='").append(item.getId()).append("'><button class='btn btn-secondary btn-sm' type='submit'>Mark Claimed</button></form>");
                } else {
                    sb.append("-");
                }
                sb.append("</td>");
            }
            sb.append("</tr>");
        }
        sb.append("</tbody></table></div></div>");
        return sb.toString();
    }

    private static String statCard(String label, String value, String modifier) {
        String cls = modifier == null || modifier.isEmpty() ? "stat" : "stat " + modifier;
        return "<div class='" + cls + "'><div class='val'>" + esc(value) + "</div><div class='lbl'>" + esc(label) + "</div></div>";
    }

    private static String detailRow(String key, String val) {
        return "<tr><th style='width:170px;background:#EEF6EF;color:#144A1C;'>" + esc(key) + "</th><td>" + esc(val) + "</td></tr>";
    }

    public static String dashboardPath(User user) {
        if (user == null) return "/login";
        return switch (user.getRole()) {
            case CITIZEN -> "/citizen";
            case ADMIN -> "/admin";
            case STAFF -> "/staff";
        };
    }
}
