import javax.swing.*;                                          // คอมโพเนนต์ Swing
import java.awt.*;                                             // กราฟิก/สี/ฟอนต์
import java.awt.event.ActionListener;                          // ActionListener
import java.awt.event.ActionEvent;                             // ActionEvent
import java.awt.image.BufferedImage;                           // BufferedImage
import java.io.File;                                           // File
import javax.imageio.ImageIO;                                  // ImageIO
import java.util.regex.Pattern;                                // Regex

public class register extends JFrame {                         // หน้าสมัครสมาชิก

    // ===== Frame size (ตัวเลข) =====
    private static final int FRAME_W = 390;                    // กว้าง 390
    private static final int FRAME_H = 780;                    // สูง 780

    // ===== Logo path =====
    private static final String LOGO_PATH =
            "C:\\movie project\\picture\\qqqqq\\logofire.png"; // พาธโลโก้

    // ===== Email regex =====
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"); // ตรวจรูปแบบอีเมลอย่างง่าย

    // ===== Absolute positions & sizes (ตัวเลขล้วน) =====
    // Back button
    private static final int BACK_X = 10;                      // ปุ่ม back: x
    private static final int BACK_Y = 10;                      // y
    private static final int BACK_W = 80;                      // กว้าง
    private static final int BACK_H = 28;                      // สูง

    // Logo
    private static final int LOGO_X = 130;                     // x ของโลโก้
    private static final int LOGO_Y = 56;                      // y ของโลโก้
    private static final int LOGO_W = 130;                     // กว้างโลโก้
    private static final int LOGO_H = 130;                     // สูงโลโก้

    // Title
    private static final int TITLE_X = 28;                     // ตำแหน่งหัวข้อ
    private static final int TITLE_Y = 210;
    private static final int TITLE_W = 200;
    private static final int TITLE_H = 40;

    // Form base
    private static final int LABEL_X = 28;                     // x ของ label
    private static final int LABEL_W = 120;                    // กว้าง label
    private static final int FIELD_X = 126;                    // x ของช่องกรอก
    private static final int FIELD_W = 230;                    // กว้างช่องกรอก
    private static final int ROW_H   = 28;                     // สูงแต่ละแถว
    private static final int ERR_H   = 14;                     // สูง label error

    // Row Y positions (ตัวเลขล้วน)
    private static final int USER_Y    = 260;                  // y แถว username
    private static final int PASS_Y    = 306;                  // y แถว password
    private static final int EMAIL_Y   = 352;                  // y แถว email
    private static final int REPEAT_Y  = 398;                  // y แถว confirm pass

    // Error labels Y (ใต้ช่องกรอกเล็กน้อย)
    private static final int USER_ERR_Y   = USER_Y   + ROW_H - 12; // y error ของ username
    private static final int PASS_ERR_Y   = PASS_Y   + ROW_H - 12; // y error ของ password
    private static final int EMAIL_ERR_Y  = EMAIL_Y  + ROW_H - 12; // y error ของ email
    private static final int REPEAT_ERR_Y = REPEAT_Y + ROW_H - 12; // y error ของ confirm

    // Confirm button
    private static final int CONFIRM_X = 115;                 // ปุ่มยืนยัน x
    private static final int CONFIRM_Y = 446;                 // y
    private static final int CONFIRM_W = 160;                 // กว้าง
    private static final int CONFIRM_H = 36;                  // สูง

    public register() {                                       // คอนสตรักเตอร์
        setTitle("Register");                                 // ชื่อหน้าต่าง
        setSize(FRAME_W, FRAME_H);                            // ขนาด
        setResizable(false);                                  // ห้ามปรับขนาด
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);       // ปิดโปรแกรมเมื่อปิด
        setLocationRelativeTo(null);                          // เปิดกลางจอ

        // ===== Background: solid black =====
        JPanel panel = new JPanel(null) {                     // พาเนลหลัก absolute layout
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.BLACK);                      // พื้นหลังดำ
                g.fillRect(0, 0, FRAME_W, FRAME_H);          // วาดเต็มหน้าจอ
            }
        };
        setContentPane(panel);                                // ใช้เป็นคอนเทนต์

        // ===== Back =====
        JButton backButton = new JButton("← Back");           // ปุ่มย้อนกลับ
        backButton.setBounds(BACK_X, BACK_Y, BACK_W, BACK_H);
        backButton.setBackground(new Color(35,35,35));        // เทาเข้ม
        backButton.setForeground(Color.WHITE);                // ตัวหนังสือขาว
        backButton.setFocusPainted(false);                    // ไม่โชว์กรอบ focus
        backButton.setBorder(BorderFactory.createEmptyBorder(6,12,6,12)); // padding
        panel.add(backButton);
        backButton.addActionListener(e -> { new login(); dispose(); }); // กลับหน้า login

        // ===== Logo =====
        try {
            BufferedImage src = ImageIO.read(new File(LOGO_PATH));      // อ่านโลโก้
            ImageIcon icon = new ImageIcon(src.getScaledInstance(LOGO_W, LOGO_H, Image.SCALE_SMOOTH)); // ย่อภาพ
            JLabel logo = new JLabel(icon);                              // ใส่ใน label
            logo.setBounds(LOGO_X, LOGO_Y, LOGO_W, LOGO_H);              // ตำแหน่ง/ขนาด
            panel.add(logo);
        } catch (Exception ignored) {
            JLabel logo = new JLabel("LOGO", SwingConstants.CENTER);    // ถ้าไม่มีรูป แสดงข้อความแทน
            logo.setForeground(Color.WHITE);
            logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
            logo.setBounds(LOGO_X, LOGO_Y, LOGO_W, LOGO_H);
            panel.add(logo);
        }

        // ===== Title =====
        JLabel title = new JLabel("Register");                           // หัวข้อ
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setBounds(140, TITLE_Y, TITLE_W, TITLE_H);                 // จัดกึ่งกลางแนวคร่าว ๆ
        panel.add(title);

        // ===== Username =====
        JLabel userLabel = new JLabel("Username:");                      // ป้าย Username
        userLabel.setForeground(Color.WHITE);
        userLabel.setBounds(22, 260, 120, 28);
        panel.add(userLabel);

        JTextField userField = new JTextField();                         // ช่องกรอก Username
        userField.setBounds(126, 260, 230, 28);
        panel.add(userField);

        JLabel userError = new JLabel("Username must be at least 5 characters"); // error
        userError.setForeground(new Color(220, 0, 0));
        userError.setFont(userError.getFont().deriveFont(Font.PLAIN, 11f));
        userError.setBounds(FIELD_X, USER_ERR_Y, FIELD_W, ERR_H);
        userError.setVisible(false);
        panel.add(userError);

        // ===== Password =====
        JLabel passLabel = new JLabel("Password:");                      // ป้าย Password
        passLabel.setForeground(Color.WHITE);
        passLabel.setBounds(23, 306, 120, 28);
        panel.add(passLabel);

        JPasswordField passField = new JPasswordField();                 // ช่องกรอกรหัสผ่าน
        passField.setBounds(126, 306, 230, 28);
        panel.add(passField);

        JLabel passError = new JLabel("Password must contain at least 8 characters"); // error
        passError.setForeground(new Color(220, 0, 0));
        passError.setFont(passError.getFont().deriveFont(Font.PLAIN, 11f));
        passError.setBounds(126, 322, 230, 14);
        passError.setVisible(false);
        panel.add(passError);

        // ===== Email =====
        JLabel emailLabel = new JLabel("Email:");                         // ป้าย Email
        emailLabel.setForeground(Color.WHITE);
        emailLabel.setBounds(25, 352, 120, 28);
        panel.add(emailLabel);

        JTextField emailField = new JTextField();                         // ช่องกรอก Email
        emailField.setBounds(126, 352, 230, 28);
        panel.add(emailField);

        JLabel emailError = new JLabel("Invalid email address");          // error
        emailError.setForeground(new Color(220, 0, 0));
        emailError.setFont(emailError.getFont().deriveFont(Font.PLAIN, 11f));
        emailError.setBounds(FIELD_X, EMAIL_ERR_Y, FIELD_W, ERR_H);
        emailError.setVisible(false);
        panel.add(emailError);

        // ===== Repeat Password =====
        JLabel confirmLabel = new JLabel("Repeat Password:");             // ป้ายยืนยันรหัสผ่าน
        confirmLabel.setForeground(Color.WHITE);
        confirmLabel.setBounds(12, 398, 120, 28);
        panel.add(confirmLabel);

        JPasswordField confirmField = new JPasswordField();               // ช่องกรอกยืนยันรหัสผ่าน
        confirmField.setBounds(126, 398, 230, 28);
        panel.add(confirmField);

        JLabel confirmError = new JLabel("Passwords do not match");       // error
        confirmError.setForeground(new Color(220, 0, 0));
        confirmError.setFont(confirmError.getFont().deriveFont(Font.PLAIN, 11f));
        confirmError.setBounds(126, 414, 230, 14);
        confirmError.setVisible(false);
        panel.add(confirmError);

        // ===== Confirm Button =====
        JButton confirmButton = new JButton("Confirm");                   // ปุ่มยืนยันสมัคร
        confirmButton.setBackground(new Color(200, 0, 0));
        confirmButton.setForeground(Color.WHITE);
        confirmButton.setFocusPainted(false);
        confirmButton.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        confirmButton.setBounds(115, 446, 160, 36);
        panel.add(confirmButton);

        // ===== Action =====
        confirmButton.addActionListener(new ActionListener() {            // คลิกปุ่ม Confirm
            @Override public void actionPerformed(ActionEvent e) {
                // ซ่อน error ก่อนตรวจ
                userError.setVisible(false);
                passError.setVisible(false);
                emailError.setVisible(false);
                confirmError.setVisible(false);

                String username = userField.getText().trim();             // อ่านค่าฟอร์ม
                String password = new String(passField.getPassword());
                String confirm  = new String(confirmField.getPassword());
                String email    = emailField.getText().trim();

                boolean ok = true;                                        // ตรวจเงื่อนไขฟอร์ม
                if (username.length() < 5) { userError.setText("Username must be at least 5 characters"); userError.setVisible(true); ok = false; }
                if (password.length() < 8) { passError.setText("Password must contain at least 8 characters"); passError.setVisible(true); ok = false; }
                if (!confirm.equals(password)) { confirmError.setText("Passwords do not match"); confirmError.setVisible(true); ok = false; }
                if (email.isEmpty() || !EMAIL_PATTERN.matcher(email).matches()) { emailError.setText("Invalid email address"); emailError.setVisible(true); ok = false; }
                if (!ok) return;

                if (userstore.usernameExists(username)) {                 // ชื่อซ้ำ?
                    userError.setText("Username already exists");
                    userError.setVisible(true);
                    return;
                }

                boolean saved = userstore.saveUser(username, email, password, "USER"); // บันทึกผู้ใช้ใหม่
                if (!saved) {
                    JOptionPane.showMessageDialog(register.this,          // บันทึกไม่สำเร็จ
                            "Cannot save registration. Please try again.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                JOptionPane.showMessageDialog(register.this,              // สมัครสำเร็จ
                        "Registration successful! Please log in with your account.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                new login();                                              // กลับหน้า login
                dispose();                                                // ปิดหน้านี้
            }
        });

        setVisible(true);                                                 // แสดงหน้าต่าง
    }

    public static void main(String[] args) {                              // main สำหรับรันทดสอบ
        SwingUtilities.invokeLater(register::new);                        // สร้าง UI บน EDT
    }
}
