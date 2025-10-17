import java.io.*;                                                     // I/O พื้นฐาน
import java.nio.charset.StandardCharsets;                              // ระบุชุดอักขระ UTF-8
import java.nio.file.*;                                               // จัดการไฟล์ด้วย NIO
import java.util.*;                                                   // คอลเลกชัน (List, ArrayList)

public class MovieStore {                                             // คลังข้อมูลหนัง แบบเก็บ CSV + รูป

    public static class Movie {                                       // โครงสร้างข้อมูลหนัง 1 เรื่อง
        public final String title;                                    // ชื่อเรื่อง
        public final String imagePath;                                // พาธรูปโปสเตอร์ที่เซฟไว้
        public final String showDate;                                 // วันที่เริ่มฉาย (YYYY-MM-DD) อาจว่า
        public Movie(String title, String imagePath, String showDate) {
            this.title = title;                                       // กำหนดชื่อ
            this.imagePath = imagePath;                               // กำหนดพาธรูป
            this.showDate = showDate == null ? "" : showDate;         // ถ้า null ให้เป็น "" เพื่อความปลอดภัย
        }
    }

    private static final Path BASE_DIR   = Paths.get("data","movies");      // โฟลเดอร์ฐานเก็บข้อมูลหนัง
    private static final Path POSTER_DIR = BASE_DIR.resolve("posters");     // โฟลเดอร์เก็บรูปโปสเตอร์
    private static final Path CSV_FILE   = BASE_DIR.resolve("movies.csv");  // ไฟล์ CSV เก็บแถวหนัง

    public static void ensureReady() throws IOException {                   // เตรียมโฟลเดอร์/ไฟล์ให้พร้อมใช้งาน
        if (!Files.exists(BASE_DIR))   Files.createDirectories(BASE_DIR);   // สร้าง data/movies ถ้ายังไม่มี
        if (!Files.exists(POSTER_DIR)) Files.createDirectories(POSTER_DIR); // สร้าง data/movies/posters ถ้ายังไม่มี
        if (!Files.exists(CSV_FILE))   Files.createFile(CSV_FILE);          // สร้างไฟล์ movies.csv ว่าง ๆ ถ้ายังไม่มี
    }

    public static List<Movie> loadAll() {                                   // โหลดหนังทั้งหมดจาก CSV
        List<Movie> list = new ArrayList<>();                               // ลิสต์ผลลัพธ์
        try {
            ensureReady();                                                  // แน่ใจว่ามีไฟล์/โฟลเดอร์แล้ว
            List<String> lines = Files.readAllLines(CSV_FILE, StandardCharsets.UTF_8); // อ่านทุกบรรทัด (UTF-8)
            for (String ln : lines) {                                       // วนแต่ละบรรทัด
                if (ln.trim().isEmpty()) continue;                          // ข้ามบรรทัดว่าง
                String[] p = ln.split(",", -1);                             // แยกด้วย comma (อนุญาตค่าว่าง)
                String title = p.length >= 1 ? p[0] : "";                   // คอลัมน์ 1: ชื่อหนัง
                String img   = p.length >= 2 ? p[1] : "";                   // คอลัมน์ 2: พาธรูป
                String date  = p.length >= 3 ? p[2] : "";                   // คอลัมน์ 3: วันที่ฉาย
                if (!title.isEmpty() || !img.isEmpty()) {                   // มีข้อมูลพอใช้
                    list.add(new Movie(title, img, date));                  // เติมลงลิสต์
                }
            }
        } catch (IOException e) {                                           // ถ้าอ่านไฟล์พลาด
            e.printStackTrace();                                            // พิมพ์ stacktrace ดีบัก
        }
        return list;                                                        // คืนลิสต์หนังทั้งหมด
    }

    public static Movie addMovie(String title, File imageFile) throws IOException {  // เพิ่มหนัง (ไม่ระบุวันฉาย)
        return addMovie(title, imageFile, "");                              // เรียกตัว overload ใส่ showDate ว่าง
    }

    public static Movie addMovie(String title, File imageFile, String showDate) throws IOException { // เพิ่มหนัง + วันฉาย
        ensureReady();                                                      // เตรียมไฟล์/โฟลเดอร์
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("title is empty"); // ต้องมีชื่อ
        if (imageFile == null || !imageFile.exists()) throw new IllegalArgumentException("image file not found"); // ต้องมีรูป

        String ext = getExt(imageFile.getName());                           // ดึงนามสกุลไฟล์รูป
        String safeTitle = title.replaceAll("[\\\\/:*?\"<>|]", "_");        // เปลี่ยนอักขระต้องห้าม ให้เป็น '_'
        String filename = System.currentTimeMillis() + "_" + safeTitle + ext; // ตั้งชื่อไฟล์รูปไม่ซ้ำด้วย timestamp
        Path dest = POSTER_DIR.resolve(filename);                           // พาธปลายทางไฟล์รูป

        Files.copy(imageFile.toPath(), dest, StandardCopyOption.REPLACE_EXISTING); // คัดลอกรูปลงโฟลเดอร์ posters

        String row = csvSan(title) + "," + csvSan(dest.toString()) + "," + csvSan(showDate) + "\n"; // สร้างแถว CSV
        Files.write(CSV_FILE, row.getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);     // ต่อท้ายไฟล์ CSV

        return new Movie(title, dest.toString(), showDate);                 // คืนอ็อบเจ็กต์ Movie ที่เพิ่งเพิ่ม
    }

    public static boolean deleteMovieByTitle(String titleToDelete) throws IOException { // ลบหนังตามชื่อเรื่อง
        ensureReady();                                                      // เตรียมไฟล์/โฟลเดอร์
        if (titleToDelete == null || titleToDelete.trim().isEmpty()) return false; // ถ้าไม่มีชื่อจะลบ ก็ false

        List<String> lines = Files.readAllLines(CSV_FILE, StandardCharsets.UTF_8); // อ่านทุกบรรทัด
        List<String> keep  = new ArrayList<>();                             // เก็บบรรทัดที่ "ไม่ถูกลบ"
        boolean removedAny = false;                                         // ธงบอกว่ามีการลบไหม

        for (String ln : lines) {                                           // วนทุกบรรทัด
            if (ln.trim().isEmpty()) continue;                              // ข้ามว่าง
            String[] p = ln.split(",", -1);                                 // แยกด้วย comma
            String title = p.length >= 1 ? p[0] : "";                       // ชื่อหนังในไฟล์
            String img   = p.length >= 2 ? p[1] : "";                       // พาธรูปในไฟล์
            if (title.equals(titleToDelete)) {                              // ถ้าชื่อตรงกับที่ต้องการลบ
                if (!img.isEmpty()) {                                       // ถ้ามีพาธรูป
                    try { Files.deleteIfExists(Paths.get(img)); } catch (Exception ignore) {} // ลบไฟล์รูป ถ้ามี
                }
                removedAny = true;                                          // ทำเครื่องหมายว่ามีการลบ
            } else {
                keep.add(ln);                                               // ไม่ใช่เป้าหมาย → เก็บไว้
            }
        }

        Files.write(                                                         // เขียนคืนไฟล์ด้วยรายการที่ keep
            CSV_FILE,
            String.join("\n", keep).concat(keep.isEmpty() ? "" : "\n").getBytes(StandardCharsets.UTF_8), // ต่อ \n ท้ายไฟล์ถ้าไม่ว่าง
            StandardOpenOption.TRUNCATE_EXISTING,                            // ลบทิ้งแล้วเขียนใหม่
            StandardOpenOption.CREATE                                        // สร้างใหม่ถ้าไม่มี
        );
        return removedAny;                                                   // ส่งกลับว่าลบได้ไหม
    }

    private static String getExt(String name) {                              // คืนค่านามสกุลไฟล์ (เช่น ".png")
        int i = name.lastIndexOf('.');                                       // หา '.'
        return (i >= 0) ? name.substring(i) : "";                            // ถ้ามี คืนตั้งแต่จุดถึงท้าย, ไม่มีก็ ""
    }
    private static String csvSan(String s) {                                 // ทำความสะอาดข้อความก่อนลง CSV
        if (s == null) return "";                                            // null → ค่าว่าง
        return s.replace('\n',' ').replace('\r',' ').replace(',', ' ');      // แทน \n \r และ , ด้วยช่องว่าง กันพัง CSV
    }
}
