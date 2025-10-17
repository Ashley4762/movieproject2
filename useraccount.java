public class useraccount {                                       // คลาสเก็บข้อมูลบัญชีผู้ใช้
    public final String username;                                // ชื่อผู้ใช้
    public final String email;                                   // อีเมล
    public final String role;                                    // บทบาท เช่น USER / ADMIN

    public useraccount(String username, String email, String role) {
        this.username = username;                                // ตั้งค่าชื่อผู้ใช้
        this.email = email == null ? "" : email;                 // ถ้าอีเมลว่างให้เป็น ""
        this.role = (role == null || role.isEmpty()) ?           // ถ้า role ว่าง
                    "USER" : role.trim().toUpperCase();          // ให้เป็น USER หรือแปลงเป็นตัวใหญ่
    }

    public boolean isAdmin() {                                   // ตรวจว่าผู้ใช้นี้เป็น admin ไหม
        return "ADMIN".equalsIgnoreCase(role);
    }
}
