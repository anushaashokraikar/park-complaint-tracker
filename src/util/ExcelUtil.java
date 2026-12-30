package src.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import src.model.Complaint;
import src.model.Complaint.Status;
import src.model.Complaint.ValidationStatus;
import src.model.LostFoundItem;
import src.model.Suggestion;
import src.model.User;
import src.model.User.Role;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages persistence of all application entities inside an MS Excel (.xlsx) workbook.
 */
public class ExcelUtil {
    public static final String DATA_DIR = "data";
    public static final String IMAGES_DIR = "data/images";
    public static final String DB_FILE = "data/park_tracker.xlsx";
    public static final DateTimeFormatter DT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private static final String SHEET_USERS = "Users";
    private static final String SHEET_COMPLAINTS = "Complaints";
    private static final String SHEET_SUGGESTIONS = "Suggestions";
    private static final String SHEET_LOST_FOUND = "LostAndFound";

    private static final DataFormatter DATA_FORMATTER = new DataFormatter();

    /**
     * Ensures the data directory and Excel workbook exist, seeding sample data on first run.
     */
    public static synchronized void initializeDatabase() throws IOException {
        new File(DATA_DIR).mkdirs();
        new File(IMAGES_DIR).mkdirs();
        File dbFile = new File(DB_FILE);
        if (dbFile.exists()) {
            return;
        }

        List<User> users = new ArrayList<>();
        users.add(new User("admin", "admin123", "Park Administrator", "admin@cityparks.gov", Role.ADMIN));
        users.add(new User("staff1", "staff123", "Rohan Sharma (Maintenance)", "9876543210", Role.STAFF));
        users.add(new User("staff2", "staff123", "Priya Nair (Electrical & Water)", "9876543211", Role.STAFF));
        users.add(new User("citizen1", "citizen123", "Ananya Verma", "ananya@example.com", Role.CITIZEN));

        List<Complaint> complaints = new ArrayList<>();
        Complaint c1 = new Complaint(1, "citizen1", "Central Botanical Garden", "Near Rose Pavilion",
                "Broken Streetlights", "Two pathway lamp posts near the north entrance are flickering and dark at night.",
                "", false);
        c1.setStatus(Status.ASSIGNED);
        c1.setValidationStatus(ValidationStatus.VALIDATED);
        c1.setAssignedStaff("staff2");
        c1.setDateReported(LocalDateTime.now().minusDays(3));
        c1.setLastUpdated(LocalDateTime.now().minusDays(2));

        Complaint c2 = new Complaint(2, "citizen1", "Greenwood Children's Park", "Swing Zone",
                "Damaged Playground Equipment", "One swing chain has snapped and poses a hazard to children.",
                "", true);
        c2.setStatus(Status.IN_PROGRESS);
        c2.setValidationStatus(ValidationStatus.VALIDATED);
        c2.setAssignedStaff("staff1");
        c2.setStaffRemarks("Safety tape placed; replacement chain ordered.");
        c2.setDateReported(LocalDateTime.now().minusDays(1));
        c2.setLastUpdated(LocalDateTime.now().minusHours(5));

        Complaint c3 = new Complaint(3, "citizen1", "Lakeside Walk Park", "East Jogging Track",
                "Garbage Accumulation", "Overflowing waste bins near the lakeside seating benches.",
                "", false);
        c3.setStatus(Status.RESOLVED);
        c3.setValidationStatus(ValidationStatus.VALIDATED);
        c3.setAssignedStaff("staff1");
        c3.setStaffRemarks("Bins cleared and sanitized.");
        c3.setRating(5);
        c3.setFeedback("Cleaned promptly the same afternoon. Great work!");
        c3.setDateReported(LocalDateTime.now().minusDays(5));
        c3.setLastUpdated(LocalDateTime.now().minusDays(4));

        complaints.add(c1);
        complaints.add(c2);
        complaints.add(c3);

        List<Suggestion> suggestions = new ArrayList<>();
        Suggestion s1 = new Suggestion(1, "citizen1", "Central Botanical Garden",
                "Install Drinking Water Refill Station",
                "Adding a filtered water station near the main jogging loop would reduce plastic bottle waste.");
        s1.setStatus(Suggestion.Status.UNDER_REVIEW);
        Suggestion s2 = new Suggestion(2, "citizen1", "Lakeside Walk Park",
                "Solar Pathway Bollards",
                "Install low-glare solar lights along the wooden boardwalk for early morning walkers.");
        suggestions.add(s1);
        suggestions.add(s2);

        List<LostFoundItem> items = new ArrayList<>();
        LostFoundItem lf1 = new LostFoundItem(1, "citizen1", LostFoundItem.Type.LOST,
                "Blue Insulated Water Bottle", "Lakeside Walk Park", "Bench near Boat Jetty",
                "Stainless steel 750ml bottle with mountain sticker.", "ananya@example.com");
        LostFoundItem lf2 = new LostFoundItem(2, "staff1", LostFoundItem.Type.FOUND,
                "Set of House Keys", "Central Botanical Garden", "Main Ticket Gate",
                "Three brass keys on a green leather keychain. Held at park security desk.", "Security Desk Ext. 104");
        items.add(lf1);
        items.add(lf2);

        try (Workbook wb = new XSSFWorkbook()) {
            writeUsersSheet(wb, users);
            writeComplaintsSheet(wb, complaints);
            writeSuggestionsSheet(wb, suggestions);
            writeLostFoundSheet(wb, items);
            try (FileOutputStream out = new FileOutputStream(dbFile)) {
                wb.write(out);
            }
        }
    }

    /**
     * Copies a selected image file into data/images and returns the stored relative path.
     */
    public static String storeComplaintImage(File sourceFile) throws IOException {
        if (sourceFile == null || !sourceFile.exists()) {
            return "";
        }
        new File(IMAGES_DIR).mkdirs();
        String name = sourceFile.getName().replaceAll("[^a-zA-Z0-9._-]", "_");
        String targetName = System.currentTimeMillis() + "_" + name;
        Path dest = Path.of(IMAGES_DIR, targetName);
        Files.copy(sourceFile.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
        return dest.toString().replace("\\", "/");
    }

    // ---------- Users ----------
    public static synchronized List<User> loadUsers() throws IOException {
        initializeDatabase();
        List<User> list = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(DB_FILE); Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet(SHEET_USERS);
            if (sheet == null) return list;
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;
                String username = getString(row, 0);
                String password = getString(row, 1);
                if (username.isEmpty()) continue;
                String fullName = getString(row, 2);
                String contact = getString(row, 3);
                Role role = parseEnum(Role.class, getString(row, 4), Role.CITIZEN);
                list.add(new User(username, password, fullName, contact, role));
            }
        }
        return list;
    }

    public static synchronized void saveUsers(List<User> users) throws IOException {
        saveSheet(wb -> writeUsersSheet(wb, users));
    }

    // ---------- Complaints ----------
    public static synchronized List<Complaint> loadComplaints() throws IOException {
        initializeDatabase();
        List<Complaint> list = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(DB_FILE); Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet(SHEET_COMPLAINTS);
            if (sheet == null) return list;
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;
                int id = getInt(row, 0);
                if (id <= 0) continue;
                String citizen = getString(row, 1);
                String park = getString(row, 2);
                String location = getString(row, 3);
                String category = getString(row, 4);
                String desc = getString(row, 5);
                String image = getString(row, 6);
                Status status = parseEnum(Status.class, getString(row, 7), Status.PENDING);
                ValidationStatus valStatus = parseEnum(ValidationStatus.class, getString(row, 8), ValidationStatus.PENDING_REVIEW);
                String staff = getString(row, 9);
                String staffRemarks = getString(row, 10);
                String feedback = getString(row, 11);
                int rating = getInt(row, 12);
                LocalDateTime reported = parseDateTime(getString(row, 13));
                LocalDateTime updated = parseDateTime(getString(row, 14));
                boolean emergency = getBoolean(row, 15);

                Complaint c = new Complaint(id, citizen, park, location, category, desc, image, emergency);
                c.setStatus(status);
                c.setValidationStatus(valStatus);
                c.setAssignedStaff(staff);
                c.setStaffRemarks(staffRemarks);
                c.setFeedback(feedback);
                c.setRating(rating);
                c.setDateReported(reported);
                c.setLastUpdated(updated);
                list.add(c);
            }
        }
        return list;
    }

    public static synchronized void saveComplaints(List<Complaint> complaints) throws IOException {
        saveSheet(wb -> writeComplaintsSheet(wb, complaints));
    }

    // ---------- Suggestions ----------
    public static synchronized List<Suggestion> loadSuggestions() throws IOException {
        initializeDatabase();
        List<Suggestion> list = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(DB_FILE); Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet(SHEET_SUGGESTIONS);
            if (sheet == null) return list;
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;
                int id = getInt(row, 0);
                if (id <= 0) continue;
                String citizen = getString(row, 1);
                String park = getString(row, 2);
                String title = getString(row, 3);
                String desc = getString(row, 4);
                LocalDateTime date = parseDateTime(getString(row, 5));
                Suggestion.Status status = parseEnum(Suggestion.Status.class, getString(row, 6), Suggestion.Status.NEW);

                Suggestion s = new Suggestion(id, citizen, park, title, desc);
                s.setDateSubmitted(date);
                s.setStatus(status);
                list.add(s);
            }
        }
        return list;
    }

    public static synchronized void saveSuggestions(List<Suggestion> suggestions) throws IOException {
        saveSheet(wb -> writeSuggestionsSheet(wb, suggestions));
    }

    // ---------- Lost & Found ----------
    public static synchronized List<LostFoundItem> loadLostFoundItems() throws IOException {
        initializeDatabase();
        List<LostFoundItem> list = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(DB_FILE); Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet(SHEET_LOST_FOUND);
            if (sheet == null) return list;
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;
                int id = getInt(row, 0);
                if (id <= 0) continue;
                String reportedBy = getString(row, 1);
                LostFoundItem.Type type = parseEnum(LostFoundItem.Type.class, getString(row, 2), LostFoundItem.Type.LOST);
                String itemName = getString(row, 3);
                String parkName = getString(row, 4);
                String location = getString(row, 5);
                String desc = getString(row, 6);
                String contact = getString(row, 7);
                LocalDateTime date = parseDateTime(getString(row, 8));
                LostFoundItem.Status status = parseEnum(LostFoundItem.Status.class, getString(row, 9), LostFoundItem.Status.OPEN);
                String claimedBy = getString(row, 10);

                LostFoundItem item = new LostFoundItem(id, reportedBy, type, itemName, parkName, location, desc, contact);
                item.setDateReported(date);
                item.setStatus(status);
                item.setClaimedBy(claimedBy);
                list.add(item);
            }
        }
        return list;
    }

    public static synchronized void saveLostFoundItems(List<LostFoundItem> items) throws IOException {
        saveSheet(wb -> writeLostFoundSheet(wb, items));
    }

    // ---------- Workbook Writers ----------
    @FunctionalInterface
    private interface SheetUpdater {
        void update(Workbook wb);
    }

    private static void saveSheet(SheetUpdater updater) throws IOException {
        initializeDatabase();
        Workbook wb;
        try (FileInputStream fis = new FileInputStream(DB_FILE)) {
            wb = new XSSFWorkbook(fis);
        }
        try (wb) {
            updater.update(wb);
            try (FileOutputStream out = new FileOutputStream(DB_FILE)) {
                wb.write(out);
            }
        }
    }

    private static Sheet resetSheet(Workbook wb, String name, String[] headers) {
        int idx = wb.getSheetIndex(name);
        if (idx >= 0) wb.removeSheetAt(idx);
        Sheet sheet = wb.createSheet(name);
        CellStyle headerStyle = createHeaderStyle(wb);
        Row header = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        return sheet;
    }

    private static void writeUsersSheet(Workbook wb, List<User> users) {
        String[] cols = {"Username", "Password", "FullName", "Contact", "Role"};
        Sheet sheet = resetSheet(wb, SHEET_USERS, cols);
        int r = 1;
        for (User u : users) {
            Row row = sheet.createRow(r++);
            row.createCell(0).setCellValue(u.getUsername());
            row.createCell(1).setCellValue(u.getPassword());
            row.createCell(2).setCellValue(u.getFullName());
            row.createCell(3).setCellValue(u.getContact());
            row.createCell(4).setCellValue(u.getRole().name());
        }
        autoSize(sheet, cols.length);
    }

    private static void writeComplaintsSheet(Workbook wb, List<Complaint> complaints) {
        String[] cols = {
            "ID", "Citizen", "ParkName", "Location", "Category", "Description",
            "ImagePath", "Status", "ValidationStatus", "AssignedStaff",
            "StaffRemarks", "Feedback", "Rating", "DateReported", "LastUpdated", "Emergency"
        };
        Sheet sheet = resetSheet(wb, SHEET_COMPLAINTS, cols);
        int r = 1;
        for (Complaint c : complaints) {
            Row row = sheet.createRow(r++);
            row.createCell(0).setCellValue(c.getId());
            row.createCell(1).setCellValue(c.getCitizenUsername());
            row.createCell(2).setCellValue(c.getParkName());
            row.createCell(3).setCellValue(c.getLocation());
            row.createCell(4).setCellValue(c.getCategory());
            row.createCell(5).setCellValue(c.getDescription());
            row.createCell(6).setCellValue(c.getImagePath());
            row.createCell(7).setCellValue(c.getStatus().name());
            row.createCell(8).setCellValue(c.getValidationStatus().name());
            row.createCell(9).setCellValue(c.getAssignedStaff());
            row.createCell(10).setCellValue(c.getStaffRemarks());
            row.createCell(11).setCellValue(c.getFeedback());
            row.createCell(12).setCellValue(c.getRating());
            row.createCell(13).setCellValue(c.getDateReported().format(DT_FORMAT));
            row.createCell(14).setCellValue(c.getLastUpdated().format(DT_FORMAT));
            row.createCell(15).setCellValue(c.isEmergency());
        }
        autoSize(sheet, cols.length);
    }

    private static void writeSuggestionsSheet(Workbook wb, List<Suggestion> suggestions) {
        String[] cols = {"ID", "Citizen", "ParkName", "Title", "Description", "DateSubmitted", "Status"};
        Sheet sheet = resetSheet(wb, SHEET_SUGGESTIONS, cols);
        int r = 1;
        for (Suggestion s : suggestions) {
            Row row = sheet.createRow(r++);
            row.createCell(0).setCellValue(s.getId());
            row.createCell(1).setCellValue(s.getCitizenUsername());
            row.createCell(2).setCellValue(s.getParkName());
            row.createCell(3).setCellValue(s.getTitle());
            row.createCell(4).setCellValue(s.getDescription());
            row.createCell(5).setCellValue(s.getDateSubmitted().format(DT_FORMAT));
            row.createCell(6).setCellValue(s.getStatus().name());
        }
        autoSize(sheet, cols.length);
    }

    private static void writeLostFoundSheet(Workbook wb, List<LostFoundItem> items) {
        String[] cols = {"ID", "ReportedBy", "Type", "ItemName", "ParkName", "Location", "Description", "ContactInfo", "DateReported", "Status", "ClaimedBy"};
        Sheet sheet = resetSheet(wb, SHEET_LOST_FOUND, cols);
        int r = 1;
        for (LostFoundItem item : items) {
            Row row = sheet.createRow(r++);
            row.createCell(0).setCellValue(item.getId());
            row.createCell(1).setCellValue(item.getReportedBy());
            row.createCell(2).setCellValue(item.getType().name());
            row.createCell(3).setCellValue(item.getItemName());
            row.createCell(4).setCellValue(item.getParkName());
            row.createCell(5).setCellValue(item.getLocation());
            row.createCell(6).setCellValue(item.getDescription());
            row.createCell(7).setCellValue(item.getContactInfo());
            row.createCell(8).setCellValue(item.getDateReported().format(DT_FORMAT));
            row.createCell(9).setCellValue(item.getStatus().name());
            row.createCell(10).setCellValue(item.getClaimedBy());
        }
        autoSize(sheet, cols.length);
    }

    private static CellStyle createHeaderStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font font = wb.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        return style;
    }

    private static void autoSize(Sheet sheet, int colCount) {
        for (int i = 0; i < colCount; i++) {
            sheet.autoSizeColumn(i);
            int width = sheet.getColumnWidth(i);
            if (width > 12000) sheet.setColumnWidth(i, 12000);
        }
    }

    private static String getString(Row row, int idx) {
        Cell c = row.getCell(idx);
        if (c == null) return "";
        return DATA_FORMATTER.formatCellValue(c).trim();
    }

    private static int getInt(Row row, int idx) {
        Cell c = row.getCell(idx);
        if (c == null) return 0;
        if (c.getCellType() == CellType.NUMERIC) {
            return (int) c.getNumericCellValue();
        }
        try {
            return Integer.parseInt(DATA_FORMATTER.formatCellValue(c).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static boolean getBoolean(Row row, int idx) {
        Cell c = row.getCell(idx);
        if (c == null) return false;
        if (c.getCellType() == CellType.BOOLEAN) return c.getBooleanCellValue();
        return Boolean.parseBoolean(DATA_FORMATTER.formatCellValue(c).trim());
    }

    private static LocalDateTime parseDateTime(String s) {
        if (s == null || s.isBlank()) return LocalDateTime.now();
        try {
            return LocalDateTime.parse(s, DT_FORMAT);
        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> cls, String val, E fallback) {
        if (val == null || val.isBlank()) return fallback;
        try {
            return Enum.valueOf(cls, val.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
