

import java.awt.*;                                                // กราฟิก/สี/ฟอนต์/เลย์เอาต์
import java.awt.event.*;                                          // อีเวนต์ปุ่ม
import javax.swing.*;                                             // Swing UI

public class AdminPage extends JFrame {                           // หน้าเมนูหลักสำหรับแอดมิน

    private static final int WIDTH  = 390;                        // ความกว้างหน้าต่าง
    private static final int HEIGHT = 780;                        // ความสูงหน้าต่าง
    private final String username;                                // ชื่อผู้ใช้ปัจจุบัน

    public AdminPage(String username) {                           // ctor
        this.username = username;                                 // เก็บชื่อผู้ใช้

        // Guard: only admin can open
        if (!Session.isAdmin) {                                   // ถ้าไม่ใช่แอดมิน
            JOptionPane.showMessageDialog(                        // แจ้งเตือนห้ามเข้า
                    this, "Admin only page.", "Access denied", JOptionPane.ERROR_MESSAGE);
            new Home(Session.username != null ? Session.username : username).setVisible(true); // กลับ Home ที่มีผู้ใช้
            dispose();                                            // ปิดหน้านี้
            return;                                               // จบ ctor
        }
        buildUI();                                                // ถ้าเป็นแอดมิน สร้าง UI ต่อ
    }

    private void buildUI() {                                      // สร้างหน้าจอและปุ่มเมนู
        setTitle("Admin");                                        // ชื่อหน้าต่าง
        setSize(WIDTH, HEIGHT);                                   // ขนาด
        setLocationRelativeTo(null);                              // กลางจอ
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);           // ปิดโปรแกรมเมื่อปิดหน้านี้
        setResizable(false);                                      // ห้ามปรับขนาด

        // ===== Pure black background =====
        JPanel root = new JPanel(null) {                          // root absolute layout
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.BLACK);                          // สีพื้นหลังดำ
                g.fillRect(0, 0, getWidth(), getHeight());        // ระบายเต็มจอ
            }
        };
        setContentPane(root);                                     // ตั้งเป็น content pane

        JButton back = new JButton("← Back to Home");             // ปุ่มกลับหน้า Home
        back.setFocusPainted(false);                              // ไม่โชว์กรอบโฟกัส
        back.setForeground(Color.WHITE);                          // สีตัวอักษร
        back.setBackground(new Color(40,40,40));                  // สีพื้นหลังปุ่ม
        back.setBorder(BorderFactory.createEmptyBorder(8,14,8,14));// ระยะขอบในปุ่ม
        back.setBounds(12, 12, 160, 36);                          // ตำแหน่ง/ขนาด
        root.add(back);                                           // เพิ่มลง root
        back.addActionListener(e -> { new Home(username).setVisible(true); dispose(); }); // กลับ Home

        JLabel avatar = new JLabel("👤", SwingConstants.CENTER);   // อีโมจิหน้าโปรไฟล์
        avatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 96));// ขนาดใหญ่
        avatar.setForeground(Color.WHITE);                        // สีขาว
        avatar.setBounds(0, 120, WIDTH, 100);                     // ตำแหน่ง/ขนาด
        root.add(avatar);                                         // เพิ่มลง root

        JLabel title = new JLabel("Welcome", SwingConstants.CENTER); // ข้อความต้อนรับ
        title.setFont(new Font("Segoe UI", Font.BOLD, 34));       // ฟอนต์ใหญ่
        title.setForeground(Color.WHITE);                         // สีขาว
        title.setBounds(0, 210, WIDTH, 44);                       // ตำแหน่ง/ขนาด
        root.add(title);                                          // เพิ่มลง root

        JLabel name = new JLabel(username, SwingConstants.CENTER);// แสดงชื่อผู้ใช้
        name.setFont(new Font("Segoe UI", Font.BOLD, 28));        // ฟอนต์หนา
        name.setForeground(new Color(255,205,205));               // สีชมพูอ่อน
        name.setBounds(0, 252, WIDTH, 36);                        // ตำแหน่ง/ขนาด
        root.add(name);                                           // เพิ่มลง root

        int btnW = 260, btnH = 40, gap = 12;                      // ขนาดปุ่ม/ช่องว่าง
        int x = (WIDTH - btnW) / 2;                               // จัดกึ่งกลาง
        int y = 330;                                              // เริ่มวางปุ่มแนวตั้ง

        JButton btnAddMovie    = sideBtn("➕  Add Movie");        // ปุ่มไปหน้าเพิ่มหนัง
        btnAddMovie.setBounds(x, y, btnW, btnH); root.add(btnAddMovie); y += btnH + gap; // วางปุ่มแรก

        JButton btnDeleteMovie = sideBtn("🗑️  Delete Movie");     // ปุ่มไปหน้าลบหนัง
        btnDeleteMovie.setBounds(x, y, btnW, btnH); root.add(btnDeleteMovie); y += btnH + gap;

        JButton btnAddAdmin    = sideBtn("👑  Add Admin");        // ปุ่มเปิด dialog โปรโมต admin
        btnAddAdmin.setBounds(x, y, btnW, btnH); root.add(btnAddAdmin); y += btnH + gap;

        JButton btnSignOut     = sideBtn("🚪  Sign Out");         // ปุ่มออกจากระบบ
        btnSignOut.setBounds(x, y, btnW, btnH); root.add(btnSignOut);    // วางปุ่มออก

        // ===== Actions =====
        btnAddMovie.addActionListener(e -> {                       // ไปหน้าเพิ่มหนัง
            new Addmovie(username);                                // เปิด Addmovie (ตัวมัน setVisible ใน ctor)
            dispose();                                             // ปิดหน้านี้
        });

        btnDeleteMovie.addActionListener(e -> {                    // ไปหน้าลบหนัง
            new DeleteMovie(username).setVisible(true);            // เปิด DeleteMovie
            dispose();                                             // ปิดหน้านี้
        });

        // Open PromoteAdmin dialog (modal)
        btnAddAdmin.addActionListener(e -> {                       // เปิดกล่อง PromoteAdmin (modal)
            new PromoteAdmin(AdminPage.this, username, true).setVisible(true); // dialog โปรโมตผู้ใช้เป็น admin
        });

        btnSignOut.addActionListener(e -> {                        // ออกจากระบบ
            JOptionPane.showMessageDialog(this, "Signed out.");    // แจ้งเตือน
            Session.clear();                                       // ล้าง session
            new login();                                           // กลับหน้า login
            dispose();                                             // ปิดหน้านี้
        });

        setVisible(true);                                          // แสดงหน้าต่าง
    }

    private static JButton sideBtn(String text) {                  // helper สร้างปุ่มสไตล์ข้างๆ (เทาเข้ม ชิดซ้าย)
        JButton b = new JButton(text);                             // ปุ่มข้อความ
        b.setFocusPainted(false);                                  // ไม่โชว์โฟกัส
        b.setHorizontalAlignment(SwingConstants.LEFT);             // ชิดซ้าย
        b.setForeground(Color.WHITE);                              // สีตัวอักษร
        b.setBackground(new Color(35,35,35));                      // สีพื้นหลังปุ่ม
        b.setBorder(BorderFactory.createEmptyBorder(10,14,10,14)); // ระยะขอบใน
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));// เมาส์เป็นรูปมือ
        return b;                                                  // คืนปุ่ม
    }
}
