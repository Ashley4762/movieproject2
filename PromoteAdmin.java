import javax.swing.*;                                              // Swing UI
import java.awt.*;                                                 // กราฟิก/สี/เลย์เอาต์
import java.awt.event.*;                                           // อีเวนต์คีย์บอร์ด/ปุ่ม

public class PromoteAdmin extends JDialog {                         // กล่องโต้ตอบ (Modal) สำหรับโปรโมตผู้ใช้เป็น ADMIN

    private final String currentAdmin;                              // ชื่อแอดมินที่กำลังใช้งาน (ไม่ได้นำไปใช้ต่อในโค้ดนี้)
    private JTextField tfUser;                                      // ช่องกรอก username ที่จะโปรโมต

    public PromoteAdmin(Frame owner, String currentAdmin, boolean modal) { // ctor รับ owner, ชื่อแอดมิน, และ modal flag
        super(owner, "Promote to Admin", modal);                    // ตั้งชื่อหน้าต่างและโหมด
        this.currentAdmin = currentAdmin;                           // เก็บชื่อแอดมินปัจจุบัน
        buildUI();                                                  // สร้าง UI
    }

    private void buildUI() {                                        // จัดวาง UI ภายใน dialog
        setSize(360, 170);                                          // ขนาดดายล็อก
        setResizable(false);                                        // ห้ามปรับขนาด
        setLocationRelativeTo(getOwner());                          // จัดกลางเทียบกับ owner

        JPanel root = new JPanel(null) {                            // root panel ใช้ null layout
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(20,20,20));                    // สีพื้นเข้ม
                g.fillRect(0,0,getWidth(),getHeight());             // ระบายเต็มพื้นหลัง
            }
        };
        setContentPane(root);                                       // ใช้ root เป็น content

        JLabel head = new JLabel("Promote user to ADMIN", SwingConstants.CENTER); // หัวข้อบนสุด
        head.setForeground(new Color(255,210,210));                 // สีข้อความชมพูอ่อน
        head.setFont(head.getFont().deriveFont(Font.BOLD, 14f));    // ตัวหนา ขนาด 14
        head.setBounds(0, 10, 360, 22);                             // ตำแหน่ง/ขนาด
        root.add(head);                                             // เพิ่มหัวข้อ

        JLabel lUser = new JLabel("Username:");                     // ป้าย "Username:"
        lUser.setForeground(Color.WHITE);                           // สีขาว
        lUser.setBounds(22, 48, 90, 24);                            // ตำแหน่ง/ขนาด
        root.add(lUser);                                            // เพิ่มลง root

        tfUser = new JTextField();                                  // ช่องกรอกชื่อผู้ใช้เป้าหมาย
        tfUser.setBounds(110, 48, 228, 24);                         // ตำแหน่ง/ขนาด
        root.add(tfUser);                                           // เพิ่มลง root

        // ---- Buttons (Promote LEFT, Cancel RIGHT) ----
        JButton btnPromote = new JButton("Promote");                // ปุ่มโปรโมต
        btnPromote.setBounds(110, 100, 100, 30);                    // ตำแหน่ง/ขนาด
        root.add(btnPromote);                                       // เพิ่มปุ่ม

        JButton btnCancel  = new JButton("Cancel");                 // ปุ่มยกเลิก
        btnCancel.setBounds(220, 100, 100, 30);                     // ตำแหน่ง/ขนาด
        root.add(btnCancel);                                        // เพิ่มปุ่ม

        // Actions
        btnCancel.addActionListener(e -> dispose());                // ปิด dialog เมื่อกดยกเลิก
        btnPromote.addActionListener(e -> onPromote());             // เรียก onPromote เมื่อกด Promote

        // Enter = Promote, Esc = Cancel
        getRootPane().setDefaultButton(btnPromote);                 // กด Enter = กด Promote
        getRootPane().registerKeyboardAction(                       // กด Esc = ยกเลิก
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private void onPromote() {                                      // ลอจิกตอนกดปุ่ม Promote
        String target = tfUser.getText().trim();                    // อ่าน username ที่กรอก
        if (target.isEmpty()) {                                     // ถ้าเว้นว่าง
            JOptionPane.showMessageDialog(this, "Please enter a username."); // แจ้งให้กรอกก่อน
            return;                                                 // จบเมธอด
        }
        // เรียก userstore.updateRole ให้เป็น ADMIN (ต้องมีเมธอดนี้ใน userstore)
        boolean ok = userstore.updateRole(target, "ADMIN");         // อัปเดตบทบาทในไฟล์ users.csv
        if (ok) {                                                   // ถ้าสำเร็จ
            JOptionPane.showMessageDialog(this, "Promoted '" + target + "' to ADMIN."); // แจ้งผลสำเร็จ
            dispose();                                              // ปิด dialog
        } else {                                                    // ถ้าไม่สำเร็จ (เช่น ไม่พบผู้ใช้)
            JOptionPane.showMessageDialog(this, "User not found: " + target,
                    "Error", JOptionPane.ERROR_MESSAGE);            // แจ้งข้อผิดพลาด
        }
    }
}
