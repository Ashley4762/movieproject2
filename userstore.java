import java.io.*;                                                // ใช้อ่านเขียนไฟล์
import java.nio.charset.StandardCharsets;                        // กำหนด UTF-8
import java.nio.file.*;                                           // NIO File
import java.security.MessageDigest;                              // สำหรับเข้ารหัสรหัสผ่าน
import java.util.ArrayList;
import java.util.List;

public class userstore {                                          // จัดการข้อมูลบัญชีผู้ใช้ทั้งหมด

    private static final Path FILE_PATH = Paths.get("C:/movie project/users.csv"); // ไฟล์เก็บผู้ใช้

    static {                                                      // static block รันครั้งเดียวเมื่อคลาสโหลด
        try {
            if (!Files.exists(FILE_PATH)) {                       // ถ้าไฟล์ยังไม่มี
                if (FILE_PATH.getParent() != null && !Files.exists(FILE_PATH.getParent())) {
                    Files.createDirectories(FILE_PATH.getParent()); // สร้างโฟลเดอร์ parent
                }
                Files.createFile(FILE_PATH);                      // สร้างไฟล์ users.csv
            }
        } catch (IOException e) {
            throw new RuntimeException("Cannot create users.csv: " + e.getMessage(), e);
        }
    }

    // ---------- utils ----------
    private static String sha256(String s) {                      // เข้ารหัส SHA-256 ของ password
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest((s == null ? "" : s).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b)); // แปลง byte → hex
            return sb.toString();                                   // คืนค่ารหัส hash
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ---------- queries ----------
    public static synchronized boolean usernameExists(String username) { // ตรวจว่ามี username นี้หรือยัง
        String target = username == null ? "" : username.trim();
        try (BufferedReader br = Files.newBufferedReader(FILE_PATH, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {               // อ่านทุกบรรทัด
                String[] p = line.split(",", -1);                 // username,email,hash,role
                if (p.length >= 1 && p[0].trim().equalsIgnoreCase(target)) {
                    return true;                                  // ถ้ามี username ตรง → มีอยู่แล้ว
                }
            }
        } catch (IOException ignored) {}
        return false;
    }

    // ---------- mutations ----------
    // บันทึกผู้ใช้ใหม่
    public static synchronized boolean saveUser(String username, String email, String passwordPlain, String role) {
        String u = (username == null ? "" : username).trim().replace(",", " ");
        String m = (email == null ? "" : email).trim().replace(",", " ");
        String r = (role == null || role.isEmpty()) ? "USER" : role.trim().toUpperCase();
        String hash = sha256(passwordPlain);                      // เข้ารหัสรหัสผ่านก่อนบันทึก

        try (BufferedWriter bw = Files.newBufferedWriter(FILE_PATH, StandardCharsets.UTF_8,
                StandardOpenOption.APPEND)) {
            bw.write(u + "," + m + "," + hash + "," + r);          // เขียนข้อมูล 1 บรรทัด
            bw.newLine();                                          // ขึ้นบรรทัดใหม่
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    // ปรับ role ของผู้ใช้ (ADMIN / USER)
    public static synchronized boolean updateRole(String username, String newRole) {
        String target = (username == null ? "" : username.trim());
        String role   = (newRole == null || newRole.isEmpty()) ? "USER" : newRole.trim().toUpperCase();

        try {
            List<String> lines = Files.readAllLines(FILE_PATH, StandardCharsets.UTF_8);
            boolean changed = false;
            List<String> out = new ArrayList<>(lines.size());

            for (String ln : lines) {
                String[] p = ln.split(",", -1);
                if (p.length < 3) { out.add(ln); continue; }

                if (p[0].trim().equalsIgnoreCase(target)) {        // ถ้าพบผู้ใช้เป้าหมาย
                    String u = p[0].trim();
                    String m = (p.length >= 2 ? p[1].trim() : "");
                    String h = p[2].trim();                        // hash เดิม
                    out.add(u + "," + m + "," + h + "," + role);   // เขียน role ใหม่
                    changed = true;
                } else {
                    out.add(ln);                                   // ไม่ใช่เป้าหมาย → เก็บบรรทัดเดิม
                }
            }

            if (!changed) return false;                            // ถ้าไม่เจอผู้ใช้ → false

            Files.write(FILE_PATH,
                    String.join("\n", out).getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.TRUNCATE_EXISTING);         // เขียนทับไฟล์เดิมทั้งหมด
            return true;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean promoteToAdmin(String username) {        // ช็อตคัตโปรโมตเป็น ADMIN
        return updateRole(username, "ADMIN");
    }

    // ---------- auth ----------
    public static boolean validateLogin(String username, String passwordPlain) {
        return authenticate(username, passwordPlain) != null;      // ถ้ามีบัญชีที่ตรง → ล็อกอินได้
    }

    public static useraccount authenticate(String username, String passwordPlain) {
        String targetUser = username == null ? "" : username.trim();
        String hashed = sha256(passwordPlain);                     // เข้ารหัสรหัสผ่านเพื่อเปรียบเทียบ

        try (BufferedReader br = Files.newBufferedReader(FILE_PATH, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {               // อ่านทุกบรรทัดในไฟล์
                String[] p = line.split(",", -1);                  // username,email,hash,role
                if (p.length >= 3 &&
                    p[0].trim().equalsIgnoreCase(targetUser) &&    // ชื่อผู้ใช้ตรง
                    p[2].equals(hashed)) {                         // และรหัสผ่านตรง
                    String email = (p.length >= 2) ? p[1].trim() : "";
                    String role  = (p.length >= 4) ? p[3].trim() : "USER";
                    return new useraccount(p[0].trim(), email, role); // สร้าง useraccount ส่งกลับ
                }
            }
        } catch (IOException ignored) {}
        return null;                                               // ถ้าไม่เจอ → null (ล็อกอินไม่ผ่าน)
    }
}
