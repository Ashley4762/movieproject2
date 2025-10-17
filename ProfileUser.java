import javax.swing.*;                                             // ใช้ Swing สำหรับ UI

import java.awt.*;                                                // กราฟิก/สี/ฟอนต์/เลย์เอาต์
import java.awt.event.*;                                          // อีเวนต์ปุ่ม/คีย์บอร์ด

public class ProfileUser extends JFrame {                         // หน้าโปรไฟล์ผู้ใช้ (เมนูไป Tickets/Admin/Sign out)
    private static final int WIDTH = 390, HEIGHT = 780;           // ขนาดหน้าต่างคงที่
    private final String username;                                // เก็บชื่อผู้ใช้ปัจจุบัน

    public ProfileUser(String username) {                         // ctor รับชื่อผู้ใช้
        this.username = username;                                 // เซฟชื่อผู้ใช้
        setTitle("Profile");                                      // ชื่อหน้าต่าง
        setSize(WIDTH, HEIGHT);                                   // ขนาดหน้าต่าง
        setLocationRelativeTo(null);                              // เปิดกลางจอ
        setResizable(false);                                      // ห้ามปรับขนาด
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);           // ปิดแอปเมื่อปิดหน้านี้

        JPanel root = new JPanel(null) {                          // root panel แบบ absolute
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0,0,new Color(0,0,0),
                        getWidth(),getHeight(), new Color(120,0,20))); // พื้นหลังไล่สีดำ→แดงเข้ม
                g2.fillRect(0,0,getWidth(),getHeight());               // วาดเต็มพื้นที่
            }
        };
        setContentPane(root);                                      // ตั้งค่า root เป็น content pane

        JButton back = new JButton("← Back");                      // ปุ่มย้อนกลับหน้า Home
        back.setFocusPainted(false);                               // ไม่โชว์กรอบโฟกัส
        back.setBackground(new Color(35,35,35));                   // สีพื้นหลังปุ่ม
        back.setForeground(Color.WHITE);                           // สีตัวอักษร
        back.setBorder(BorderFactory.createEmptyBorder(6,12,6,12));// ระยะห่างในปุ่ม
        back.setBounds(10,10,80,28);                               // ตำแหน่งและขนาด
        back.addActionListener(e -> { new Home(username).setVisible(true); dispose(); }); // กลับหน้า Home แล้วปิดหน้านี้
        root.add(back);                                            // เพิ่มปุ่มลง root

        JLabel head = new JLabel("Account", SwingConstants.CENTER);// หัวข้อหน้า
        head.setForeground(Color.WHITE);                           // สีตัวอักษร
        head.setFont(new Font("Segoe UI", Font.BOLD, 26));         // ฟอนต์หัวข้อ
        head.setBounds(0, 60, WIDTH, 36);                          // ตำแหน่ง/ขนาด
        root.add(head);                                            // เพิ่มลง root

        JLabel name = new JLabel("@" + username, SwingConstants.CENTER); // แสดงชื่อผู้ใช้
        name.setForeground(new Color(255,205,205));                // สีชมพูอ่อน
        name.setFont(new Font("Segoe UI", Font.BOLD, 22));         // ฟอนต์หนา
        name.setBounds(0, 100, WIDTH, 30);                         // ตำแหน่ง/ขนาด
        root.add(name);                                            // เพิ่มลง root

        int btnW = 260, btnH = 40, x = (WIDTH - btnW)/2, y = 180, gap = 12; // คำนวณตำแหน่งปุ่ม

        JButton myTickets = new JButton("🎫  My Tickets");         // ปุ่มไปดูประวัติตั๋ว
        style(myTickets); myTickets.setBounds(x,y,btnW,btnH);      // สไตล์+กำหนดตำแหน่ง
        myTickets.addActionListener(e -> { new MyTickets(username).setVisible(true); dispose(); }); // เปิด MyTickets แล้วปิดหน้านี้
        root.add(myTickets); y += btnH + gap;                      // เพิ่มลง root และเลื่อน y

        // โชว์เฉพาะ admin
        if (Session.isAdmin) {                                     // แสดงปุ่ม Admin Panel ถ้าเป็นแอดมิน
            JButton adminPanel = new JButton("🛠  Admin Panel");   // ปุ่มไปหน้า Admin
            style(adminPanel); adminPanel.setBounds(x, y, btnW, btnH); // สไตล์+ตำแหน่ง
            adminPanel.addActionListener(e -> { new AdminPage(username).setVisible(true); dispose(); }); // เปิด AdminPage
            root.add(adminPanel);                                  // เพิ่มลง root
            y += btnH + gap;                                       // เลื่อน y
        }

        JButton signOut = new JButton("Sign Out");                 // ปุ่มออกจากระบบ
        style(signOut); signOut.setBounds(x,y,btnW,btnH);          // สไตล์+ตำแหน่ง
        signOut.addActionListener(e -> {                           // เมื่อคลิกออกจากระบบ
            JOptionPane.showMessageDialog(this, "Signed out.");    // แจ้งเตือน
            Session.clear();                                       // ล้างสถานะ Session
            new login();                                           // เปิดหน้า login
            dispose();                                             // ปิดหน้านี้
        });
        root.add(signOut);                                         // เพิ่มลง root
    }

    private static void style(JButton b){                          // สไตล์ปุ่มให้เป็นโทนแอปเดียวกัน
        b.setFocusPainted(false);                                  // ไม่โชว์กรอบโฟกัส
        b.setHorizontalAlignment(SwingConstants.LEFT);             // ชิดซ้าย
        b.setForeground(Color.WHITE);                              // สีตัวอักษร
        b.setBackground(new Color(35,35,35));                      // สีพื้นหลัง
        b.setBorder(BorderFactory.createEmptyBorder(10,14,10,14)); // ระยะขอบในปุ่ม
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));// เปลี่ยนเมาส์เป็นมือ
    }
}
