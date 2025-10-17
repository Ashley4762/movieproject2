import java.io.*;                                                // ใช้งานอ่าน/เขียนไฟล์
import java.nio.charset.StandardCharsets;                        // กำหนดชุดอักขระ UTF-8
import java.nio.file.*;                                           // สำหรับจัดการไฟล์/โฟลเดอร์แบบใหม่ (NIO)
import java.time.LocalDateTime;                                   // เวลา ณ ปัจจุบัน
import java.time.format.DateTimeFormatter;                        // สำหรับแปลงรูปแบบเวลา
import java.time.temporal.ChronoUnit;                             // สำหรับตัดระดับเวลาถึง “นาที”
import java.util.*;                                               // ใช้ List, ArrayList ฯลฯ

public class TicketStore {                                        // จัดการตั๋วทั้งหมดในระบบ

    // ====== โครงสร้างข้อมูลตั๋ว ======
    public static class Ticket {                                  // คลาสย่อยเก็บข้อมูลตั๋ว 1 ใบ
        public final String username;                             // ผู้จอง
        public final String movieTitle;                           // ชื่อภาพยนตร์
        public final String theater;                              // ชื่อโรง
        public final String showDate;                             // วันที่ฉาย (YYYY-MM-DD)
        public final String showTime;                             // เวลาฉาย (HH:mm)
        public final String seatsCsv;                             // ที่นั่งทั้งหมด เช่น "E05;E06"
        public final int    totalBaht;                            // ราคารวม
        public final String createdAt;                            // วันที่เวลาที่จอง (yyyy-MM-dd HH:mm)

        public Ticket(String username, String movieTitle, String theater,
                      String showDate, String showTime, String seatsCsv,
                      int totalBaht, String createdAt) {
            this.username  = nz(username);                        // ป้องกัน null → ""
            this.movieTitle= nz(movieTitle);
            this.theater   = nz(theater);
            this.showDate  = nz(showDate);
            this.showTime  = nz(showTime);
            this.seatsCsv  = nz(seatsCsv);
            this.totalBaht = totalBaht;
            this.createdAt = nz(createdAt);
        }
        private static String nz(String s){ return (s==null) ? "" : s; } // คืนสตริงว่างแทน null
    }

    // ====== ตำแหน่งไฟล์ ======
    private static final Path BASE_DIR = Paths.get("data","tickets");    // โฟลเดอร์เก็บข้อมูลตั๋ว
    private static final Path CSV_FILE = BASE_DIR.resolve("tickets.csv");// ไฟล์เก็บข้อมูลจริง

    private static void ensureReady() throws IOException {               // สร้างโฟลเดอร์/ไฟล์ถ้ายังไม่มี
        if (!Files.exists(BASE_DIR)) Files.createDirectories(BASE_DIR);
        if (!Files.exists(CSV_FILE)) Files.createFile(CSV_FILE);
    }

    // อ่านเฉพาะของ user
    public static List<Ticket> loadByUser(String username) {             // อ่านตั๋วของผู้ใช้คนหนึ่ง
        List<Ticket> out = new ArrayList<>();
        try {
            ensureReady();                                               // ตรวจสอบให้แน่ใจว่ามีไฟล์แล้ว
            List<String> lines = Files.readAllLines(CSV_FILE, StandardCharsets.UTF_8); // อ่านทุกบรรทัด
            for (String ln : lines) {
                if (ln.trim().isEmpty()) continue;                       // ข้ามบรรทัดว่าง
                String[] p = ln.split("\\|", -1);                        // แยกด้วย | (pipe)
                if (p.length < 8) continue;                              // ถ้าคอลัมน์ไม่ครบ ข้าม
                if (!Objects.equals(p[0], username)) continue;           // ถ้า username ไม่ตรง ข้าม
                out.add(new Ticket(p[0], p[1], p[2], p[3], p[4], p[5], safeInt(p[6]), p[7]));
            }
        } catch (IOException e) { e.printStackTrace(); }
        Collections.reverse(out);                                        // เอารายการล่าสุดขึ้นก่อน
        return out;
    }

    // เซฟ 1 แถว
    public static void save(Ticket t) {                                  // บันทึกตั๋ว 1 ใบลงไฟล์
        try {
            ensureReady();                                               // ตรวจสอบไฟล์ก่อน
            String row = String.join("|",                                // รวมแต่ละฟิลด์ด้วย |
                    safeCsv(t.username),
                    safeCsv(t.movieTitle),
                    safeCsv(t.theater),
                    safeCsv(t.showDate),
                    safeCsv(t.showTime),
                    safeCsv(t.seatsCsv),
                    String.valueOf(t.totalBaht),
                    safeCsv(t.createdAt)
            ) + "\n";
            Files.write(CSV_FILE, row.getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND); // ต่อท้ายไฟล์
        } catch (IOException e) { e.printStackTrace(); }
    }

    // เพิ่มตั๋ว (รับ List ที่นั่ง)
    public static void addTicket(String username,
                                 String movieTitle,
                                 String theater,
                                 String showDate,     // YYYY-MM-DD
                                 String showTime,     // HH:mm
                                 List<String> seatList,
                                 int totalBaht) {
        String seatsCsv = String.join(";", seatList);                     // รวมที่นั่งด้วย ;
        addTicket(username, movieTitle, theater, showDate, showTime, seatsCsv, totalBaht);
    }

    // เพิ่มตั๋ว (รับ String ที่นั่ง)
    public static void addTicket(String username,
                                 String movieTitle,
                                 String theater,
                                 String showDate,
                                 String showTime,
                                 String seatsCsv,
                                 int totalBaht) {

        DateTimeFormatter FMT_MIN = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"); // รูปแบบเวลา
        String createdAt = LocalDateTime.now()                                        // เวลาปัจจุบัน
                .truncatedTo(ChronoUnit.MINUTES)                                     // ปัดเศษเหลือระดับนาที
                .format(FMT_MIN);                                                    // แปลงเป็นข้อความ

        Ticket t = new Ticket(username, movieTitle, theater, showDate, showTime, seatsCsv, totalBaht, createdAt);
        save(t);                                                                    // บันทึกลงไฟล์
    }

    // helpers
    private static int safeInt(String s){                                           // แปลงเป็น int อย่างปลอดภัย
        try { return Integer.parseInt(s.trim()); } catch(Exception e){ return 0; }
    }
    private static String safeCsv(String s){                                        // ล้างสตริงก่อนบันทึก
        if (s == null) return "";
        return s.replace('\n',' ').replace('\r',' ').replace('|','¦');              // แทน | ด้วย ¦ เพื่อไม่ให้แตกบรรทัด
    }
}
