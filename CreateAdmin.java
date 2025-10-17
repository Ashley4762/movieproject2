
public class CreateAdmin {                                                     // คลาสยูทิลสร้างแอคเคานต์แอดมินครั้งแรก
    public static void main(String[] args) {                                   // เมธอดหลักสำหรับรันจากคอนโซล
        // ตั้งค่าตามต้องการ
        String username = "admin";                                             // ชื่อผู้ใช้ที่จะสร้าง (ค่าเริ่มต้น)
        String email    = "admin@example.com";                                 // อีเมลของแอดมิน
        String password = "12345678";   // เปลี่ยนทีหลังได้                        // รหัสผ่านเริ่มต้น (ควรเปลี่ยนภายหลัง)
        String role     = "ADMIN";                                             // บทบาท = ADMIN

        if (userstore.usernameExists(username)) {                              // ถ้ามี username นี้อยู่แล้วในไฟล์ users.csv
            System.out.println("Admin already exists: " + username);           // พิมพ์แจ้งว่ามีอยู่แล้ว
            return;                                                            // ยุติการทำงาน ไม่สร้างซ้ำ
        }

        boolean ok = userstore.saveUser(username, email, password, role);      // เรียกบันทึกผู้ใช้ใหม่ลง userstore (จะ hash password ให้)
        System.out.println(ok ? "Admin created: " + username                   // ถ้าสำเร็จ พิมพ์สร้างสำเร็จ
                              : "Failed to create admin");                      // ถ้าไม่สำเร็จ พิมพ์ล้มเหลว
    }
}
