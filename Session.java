
public final class Session {                                // คลาส Session ใช้เก็บสถานะของผู้ใช้ที่ล็อกอินอยู่ (static ล้วน)

    // ====== State ======
    public static String  username;   // เก็บชื่อผู้ใช้ปัจจุบัน (null = ยังไม่ได้ล็อกอิน)
    public static boolean isAdmin;    // true ถ้าเป็นแอดมิน, false ถ้าเป็น user ธรรมดา

    private Session() {}              // constructor เป็น private → ป้องกันการสร้างอ็อบเจ็กต์ Session ใหม่จากภายนอก

    // ====== Core APIs ======
    public static void set(String u, boolean admin) {   // ใช้เมื่อล็อกอินสำเร็จ
        username = u;                                   // เซตชื่อผู้ใช้
        isAdmin  = admin;                               // เซตสถานะว่าเป็น admin ไหม
    }

    public static void clear() {                        // ใช้เมื่อล็อกเอาท์ออกจากระบบ
        username = null;                                // ล้างชื่อผู้ใช้
        isAdmin  = false;                               // รีเซตสถานะแอดมิน
    }

    public static boolean isLoggedIn() {                // ตรวจว่าผู้ใช้ล็อกอินอยู่หรือยัง
        return username != null && !username.isBlank(); // ถ้ามีชื่อและไม่ว่าง → ถือว่าล็อกอินอยู่
    }

    // ====== Helpers ======

    /** เรียกใช้ตรงๆใน action ปุ่มต่างๆ:
     *  if (!Session.guardLogin(this)) return;
     *  // ... โค้ดเมื่อผ่านการล็อกอินแล้ว ...
     */
    public static boolean guardLogin(java.awt.Component owner) { // ใช้ตรวจว่าผู้ใช้ล็อกอินหรือยัง ก่อนทำบางอย่าง
        if (isLoggedIn()) return true;                           // ถ้าล็อกอินอยู่แล้ว คืน true → ผ่าน
        javax.swing.JOptionPane.showMessageDialog(               // ถ้ายังไม่ล็อกอิน → แจ้งเตือน
                owner,
                "Please log in first.",                          // ข้อความเตือน
                "Login required",                                // หัวข้อกล่องข้อความ
                javax.swing.JOptionPane.INFORMATION_MESSAGE       // ประเภทกล่องแจ้งเตือน
        );
        new login();                                             // เปิดหน้า login ใหม่ให้ผู้ใช้ล็อกอิน
        // NOTE: ถ้า class ที่เรียกเป็น JFrame แล้วอยากปิดหน้าปัจจุบัน ต้องไป dispose ภายนอก
        return false;                                            // คืน false เพราะยังไม่ได้ล็อกอิน
    }

    /** ใช้ตอนล็อกอินสำเร็จจากอ็อบเจ็กต์บัญชีผู้ใช้ ถ้ามีฟิลด์ isAdmin() */
    public static void setFrom(useraccount acct) {               // ใช้เมื่อมี useraccount (จาก userstore)
        if (acct == null) {                                      // ถ้า null → ล้าง session
            clear();                                             // เรียก clear() ล้างข้อมูลทั้งหมด
        } else {                                                 // ถ้ามีข้อมูลผู้ใช้จริง
            set(acct.username, acct.isAdmin());                  // เซตชื่อและสถานะ admin ตามข้อมูลใน useraccount
        }
    }
}
