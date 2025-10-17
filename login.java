import javax.swing.*;                                     // ใช้คอมโพเนนต์ Swing (JFrame, JButton ฯลฯ)

import java.awt.*;                                        // ใช้คลาสกราฟิก/เลย์เอาต์/สี/ฟอนต์
import java.awt.event.ActionListener;                     // ใช้อินเทอร์เฟซ ActionListener
import java.awt.event.ActionEvent;                        // อีเวนต์ของปุ่ม
import java.awt.image.BufferedImage;                      // จัดการรูปแบบบัฟเฟอร์
import java.io.File;                                      // จัดการไฟล์
import javax.imageio.ImageIO;                             // อ่าน/เขียนรูปภาพ

public class login extends JFrame {                        // คลาสหน้าจอ Login สืบทอด JFrame

    // === ขนาดเฟรมเดิม ===
    private static final int FRAME_W = 390;               // กว้าง 390 px
    private static final int FRAME_H = 780;               // สูง 780 px

    // === พาธโลโก้ (ปรับให้ตรงกับไฟล์ของคุณ) ===
    private static final String LOGO_PATH = "C:/movie project/picture/qqqqq/logofire.png"; // ตำแหน่งรูปโลโก้

    public login() {                                      // คอนสตรักเตอร์ของหน้าล็อกอิน
        setTitle("Login");                                 // ตั้งชื่อหน้าต่าง
        setSize(FRAME_W, FRAME_H);                         // กำหนดขนาด
        setResizable(false);                               // ไม่ให้ปรับขนาดได้
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);    // ปิดโปรแกรมเมื่อปิดหน้าต่างนี้
        setLocationRelativeTo(null);                       // เด้งกลางหน้าจอ

        // === พิกัด/ขนาดโลโก้ ===
        final int LOGO_W = 130;                            // กว้างโลโก้
        final int LOGO_H = 130;                            // สูงโลโก้
        final int LOGO_X = (FRAME_W - LOGO_W) / 2;         // จัดให้อยู่กึ่งกลางแนวนอน
        final int LOGO_Y = 70;                             // ระยะจากบนลงมา

        // === พื้นหลัง “ดำล้วน” ===
        JPanel background = new JPanel(new BorderLayout()) { // พาเนลพื้นหลังแบบ BorderLayout
            @Override protected void paintComponent(Graphics g) { // ระบายพื้นหลังเอง
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();    // ใช้ Graphics2D เพื่อคุณภาพดี
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY); // เรนเดอร์สวย
                g2.setColor(Color.BLACK);         // ดำล้วน
                g2.fillRect(0, 0, getWidth(), getHeight()); // ทาสีเต็มพื้นที่
                g2.dispose();                                 // คืนทรัพยากรกราฟิก
            }
        };
        setContentPane(background);                           // ใช้เป็นคอนเทนต์หลัก

        // === เนื้อหาหลัก ===
        JPanel panel = new JPanel(null);                      // ใช้ absolute layout (กำหนดพิกัดเอง)
        panel.setOpaque(false);                               // โปร่งใส เห็นพื้นหลังดำ
        background.add(panel, BorderLayout.CENTER);           // วางไว้กลางหน้าต่าง

        // --- โลโก้ ---
        try {
            BufferedImage src = ImageIO.read(new File(LOGO_PATH)); // อ่านรูปจากไฟล์
            JLabel logo = new JLabel(new ImageIcon(src.getScaledInstance(LOGO_W, LOGO_H, Image.SCALE_SMOOTH))); // ย่อภาพ
            logo.setBounds(LOGO_X, LOGO_Y, LOGO_W, LOGO_H);   // ตำแหน่ง/ขนาด
            panel.add(logo);                                   // เพิ่มลงพาเนล
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,               // ถ้าอ่านไม่ได้ แจ้งเตือน
                    "ไม่พบโลโก้ที่:\n" + LOGO_PATH,
                    "Logo not found", JOptionPane.WARNING_MESSAGE);
        }

        int y = LOGO_Y + LOGO_H;                              // ตั้งค่า y เริ่มหลังโลโก้

        // --- หัวข้อ ---
        JLabel title = new JLabel("Login", SwingConstants.CENTER); // ข้อความ "Login"
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));   // ฟอนต์หัวข้อ
        title.setForeground(Color.WHITE);                     // สีขาว
        title.setBounds(0, y + 10, FRAME_W, 40);              // วางกลางจอ
        panel.add(title);
        y += 56;                                              // ขยับ y ลง

        // --- ฟอร์ม ---
        final int labelW = 120, fieldW = 230, rowH = 28, gap = 16; // ขนาดองค์ประกอบ
        final int labelX  = 28;                                   // x ของ label
        final int fieldX  = 126;                                   // x ของช่องกรอก

        JLabel userLabel = new JLabel("Username:");               // ป้าย Username
        userLabel.setForeground(Color.WHITE);
        userLabel.setBounds(labelX, y, labelW, rowH);
        panel.add(userLabel);

        JTextField userField = new JTextField();                  // ช่องใส่ username
        userField.setBounds(fieldX, y, fieldW, rowH);
        panel.add(userField);
        y += rowH + gap;                                          // ขยับ y ลง

        JLabel userError = new JLabel("Please enter your username"); // ข้อความ error
        userError.setForeground(new Color(220, 0, 0));            // สีแดง
        userError.setFont(userError.getFont().deriveFont(Font.PLAIN, 11f)); // ตัวเล็ก
        userError.setBounds(fieldX, y - 12, fieldW, 14);
        userError.setVisible(false);                              // ซ่อนไว้ก่อน
        panel.add(userError);

        JLabel passLabel = new JLabel("Password:");               // ป้าย Password
        passLabel.setForeground(Color.WHITE);
        passLabel.setBounds(labelX, y, labelW, rowH);
        panel.add(passLabel);

        JPasswordField passField = new JPasswordField();          // ช่องใส่ password
        passField.setBounds(fieldX, y, fieldW, rowH);
        panel.add(passField);
        y += rowH + gap;

        JLabel passError = new JLabel("Please enter your password"); // ข้อความ error
        passError.setForeground(new Color(220, 0, 0));
        passError.setFont(passError.getFont().deriveFont(Font.PLAIN, 11f));
        passError.setBounds(fieldX, y - 12, fieldW, 14);
        passError.setVisible(false);
        panel.add(passError);

        // --- ปุ่ม ---
        JButton loginBtn = new JButton("Confirm");                // ปุ่มยืนยันล็อกอิน
        loginBtn.setBounds((FRAME_W - 160) / 2, y + 24, 160, 36); // จัดกลาง
        loginBtn.setBackground(new Color(200, 0, 0));             // ปุ่มแดง
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        panel.add(loginBtn);

        JButton toRegister = new JButton("Create an account");    // ปุ่มไปหน้าสมัคร
        toRegister.setBounds((FRAME_W - 200) / 2, y + 24 + 36 + 12, 200, 32);
        toRegister.setBackground(new Color(200, 0, 0));
        toRegister.setForeground(Color.WHITE);
        toRegister.setFocusPainted(false);
        toRegister.setBorderPainted(false);
        toRegister.setOpaque(true);
        toRegister.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        panel.add(toRegister);
        toRegister.addActionListener(new ActionListener() {       // คลิกแล้วไปหน้า register
            @Override public void actionPerformed(ActionEvent e) {
                new register();                                   // เปิดหน้าสมัคร
                dispose();                                        // ปิดหน้านี้
            }
        });

        getRootPane().setDefaultButton(loginBtn);                 // Enter = กดปุ่ม Confirm

        // --- ล็อกอิน (ต้องมี userstore, useraccount, Session, Home อยู่แล้ว) ---
        loginBtn.addActionListener(new ActionListener() {         // เมื่อคลิก Confirm
            @Override public void actionPerformed(ActionEvent e) {
                userError.setVisible(false);                      // ซ่อน error เดิม
                passError.setVisible(false);

                String username = userField.getText().trim();     // อ่านชื่อผู้ใช้
                String password = new String(passField.getPassword()); // อ่านรหัสผ่าน

                boolean ok = true;                                // ตรวจฟอร์มเบื้องต้น
                if (username.isEmpty()) { userError.setVisible(true); ok = false; }
                if (password.isEmpty()) { passError.setVisible(true); ok = false; }
                if (!ok) return;

                useraccount acct = userstore.authenticate(username, password); // ตรวจกับฐานข้อมูล
                if (acct != null) {
                    Session.set(acct.username, acct.isAdmin());   // เก็บสถานะเซสชัน
                    new Home(acct.username);                      // ไปหน้า Home
                    dispose();                                    // ปิดหน้า Login
                } else {
                    passError.setText("Invalid username or password"); // แจ้งผิดพลาด
                    passError.setVisible(true);
                }
            }
        });

        setVisible(true);                                         // แสดงหน้าต่าง
    }

    public static void main(String[] args) {                      // main สำหรับทดสอบเดี่ยว
        SwingUtilities.invokeLater(login::new);                   // สร้าง UI บน EDT
    }
}
