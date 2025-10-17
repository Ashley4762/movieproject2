import java.io.*;                                          // I/O ไฟล์
import java.nio.charset.StandardCharsets;                  // ชุดอักขระ UTF-8
import java.util.*;                                       // คอลเลกชันต่าง ๆ

/** เก็บ/โหลดที่นั่งที่ถูกจองแบบง่าย ๆ ด้วยไฟล์ CSV */
public class SeatStore {                                   // ชั้นข้อมูลสำหรับที่นั่งจอง

    private static final File FILE = new File("data/booked_seats.csv"); // ไฟล์เก็บที่นั่งจอง

    private static String key(String movie, String theater, String dateIso, String time) {
        // ใช้เป็นคีย์เฉพาะรอบฉาย (หนัง+โรง+วัน+เวลา)
        return movie + "||" + theater + "||" + dateIso + "||" + time;   // คั่นด้วย "||" เพื่อลดโอกาสชนกัน
    }

    /** โหลดเซ็ตของ seatId ที่ถูกจองแล้วในรอบฉายนี้ (seatId รูปแบบ A01, F07, …) */
    public static Set<String> loadBooked(String movie, String theater, String dateIso, String time) {
        ensureFile();                                      // ให้แน่ใจว่าไฟล์มีอยู่
        String wanted = key(movie, theater, dateIso, time);// คีย์รอบฉายที่ต้องการ
        Set<String> out = new HashSet<>();                 // เซ็ตผลลัพธ์

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(FILE), StandardCharsets.UTF_8))) { // เปิดอ่าน UTF-8
            String line;
            while ((line = br.readLine()) != null) {       // อ่านทีละบรรทัด
                int p = line.indexOf(',');                 // หาเครื่องหมายคอมมา (คั่น key กับ seatId)
                if (p < 0) continue;                       // ถ้าไม่มี , ให้ข้าม
                String k = line.substring(0, p);           // ส่วนซ้าย = คีย์รอบฉาย
                String seat = line.substring(p + 1);       // ส่วนขวา = รหัสที่นั่ง เช่น "E05"
                if (k.equals(wanted)) out.add(seat);       // ถ้าคีย์ตรงกับรอบที่สนใจ → เพิ่ม seat
            }
        } catch (IOException ignored) {}                   // ถ้าอ่านไม่ได้ ให้คืนเซ็ตว่าง

        return out;                                        // คืนเซ็ตที่นั่งที่ “ถูกจองแล้ว”
    }

    /** บันทึกที่นั่งเพิ่มลงไฟล์ (append) */
    public static void bookSeats(String movie, String theater, String dateIso, String time, Collection<String> seats) {
        ensureFile();                                      // สร้างไฟล์ถ้ายังไม่มี
        String k = key(movie, theater, dateIso, time);     // คีย์รอบฉาย

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(FILE, true), StandardCharsets.UTF_8))) { // เปิดเขียนแบบต่อท้าย
            for (String s : seats) {                       // วนทุกที่นั่ง
                bw.write(k); bw.write(','); bw.write(s);   // เขียน "key,seatId"
                bw.newLine();                              // ลงบรรทัดใหม่
            }
        } catch (IOException ignored) {}                   // เขียนไม่ได้ก็เงียบ (เดโม)

    }

    private static void ensureFile() {                     // สร้างโฟลเดอร์/ไฟล์ถ้ายังไม่มี
        FILE.getParentFile().mkdirs();                     // สร้างโฟลเดอร์ data/
        try { if (!FILE.exists()) FILE.createNewFile(); }  // สร้างไฟล์ว่าง
        catch (IOException ignored) {}
    }
} // จบคลาส
