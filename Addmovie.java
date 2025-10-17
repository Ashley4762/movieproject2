
import java.awt.*;                                                // กราฟิก/สี/ฟอนต์/เลย์เอาต์
import java.awt.event.ActionListener;                             // ลิสเนอร์ปุ่ม
import java.awt.event.ActionEvent;                                // อีเวนต์ปุ่ม
import java.io.File;                                              // ไฟล์ (รูปโปสเตอร์)
import java.time.LocalDate;                                       // วันที่
import javax.swing.*;                                             // Swing UI

public class Addmovie extends JFrame {                            // หน้าเพิ่มภาพยนตร์ (แอดมิน)

    private final String username;                                // เก็บชื่อผู้ใช้ปัจจุบัน (admin)

    private JTextField titleField;                                // ช่องกรอกชื่อหนัง
    private JTextField tfShowDate;                                // ช่องกรอกวันเริ่มฉาย (dd/MM/yyyy)
    private JLabel previewLabel;                                  // พรีวิวรูปโปสเตอร์
    private File selectedImage;                                   // ไฟล์รูปที่เลือก

    private static final int PREVIEW_MAX_W = 180;                 // กรอบพรีวิว กว้างสูงสุด
    private static final int PREVIEW_MAX_H = 240;                 // กรอบพรีวิว สูงสุด

    public Addmovie(String username) {                            // ctor
        this.username = username;                                 // เซฟชื่อผู้ใช้

        setTitle("Add Movie");                                    // ชื่อหน้าต่าง
        setSize(390, 780);                                        // ขนาดเฟรม
        setLocationRelativeTo(null);                              // เปิดกลางจอ
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);           // ปิดโปรแกรมเมื่อปิดหน้าต่างนี้
        setResizable(false);                                      // ห้ามปรับขนาด

        // ===== พื้นหลังดำล้วน =====
        JPanel root = new JPanel(null) {                          // root absolute layout
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.BLACK);                          // สีพื้นหลังดำ
                g.fillRect(0, 0, getWidth(), getHeight());        // ระบายเต็ม
            }
        };
        setContentPane(root);                                     // ใช้เป็น content pane

        JButton back = new JButton("← Back");                     // ปุ่มกลับหน้า AdminPage
        back.setFocusPainted(false);                              // ไม่โชว์โฟกัส
        back.setBackground(new Color(35,35,35));                  // สีพื้น
        back.setForeground(Color.WHITE);                          // สีตัวอักษร
        back.setBorder(BorderFactory.createEmptyBorder(6,10,6,10));// ระยะขอบใน
        back.setBounds(10, 10, 80, 28);                           // ตำแหน่ง/ขนาด
        root.add(back);                                           // ใส่ลง root
        back.addActionListener(new ActionListener() {             // กดแล้วกลับ AdminPage
            @Override public void actionPerformed(ActionEvent e) {
                new AdminPage(username).setVisible(true);         // เปิดหน้า Admin
                dispose();                                        // ปิดหน้านี้
            }
        });

        JLabel pageTitle = new JLabel("addmovie", SwingConstants.CENTER); // หัวข้อหน้า
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));    // ฟอนต์ใหญ่
        pageTitle.setForeground(new Color(230,240,255));           // สีอ่อน
        pageTitle.setBounds(0, 46, getWidth(), 36);                // ตำแหน่ง/ขนาด
        root.add(pageTitle);                                       // เพิ่มลง root

        int centerX = getWidth() / 2;                              // ตำแหน่งกึ่งกลาง X
        int previewX = centerX - PREVIEW_MAX_W/2;                  // X กรอบพรีวิว
        int previewY = 100;                                        // Y กรอบพรีวิว

        previewLabel = new JLabel("No image", SwingConstants.CENTER); // ป้ายพรีวิว (เริ่มยังไม่เลือกรูป)
        previewLabel.setForeground(new Color(170,170,170));        // สีเทา
        previewLabel.setBorder(BorderFactory.createLineBorder(new Color(200,170,40))); // เส้นขอบทองอ่อน
        previewLabel.setOpaque(false);                             // โปร่งใส
        previewLabel.setBounds(previewX, previewY, PREVIEW_MAX_W, PREVIEW_MAX_H); // กรอบพรีวิวเริ่มต้น
        root.add(previewLabel);                                    // เพิ่มลง root

        JButton btnChoose = new JButton("Choose Image");           // ปุ่มเลือกไฟล์รูป
        btnChoose.setBounds(centerX - 75, previewY + PREVIEW_MAX_H + 12, 150, 30); // ตำแหน่ง/ขนาด
        root.add(btnChoose);                                       // เพิ่มปุ่ม
        btnChoose.addActionListener(new ActionListener() {         // คลิกแล้วเปิดไฟล์
            @Override public void actionPerformed(ActionEvent e) {
                chooseImageAndFitBox();                            // เลือกภาพและย่อพอดีกล่องพรีวิว
            }
        });

        int formTop = previewY + PREVIEW_MAX_H + 60;               // จุดเริ่มฟอร์มด้านล่างพรีวิว
        int labelX = 50;                                           // X ของ label
        int fieldX = 170;                                          // X ของ text field
        int labelW = 110;                                          // กว้าง label
        int fieldW = 170;                                          // กว้าง field
        int rowH = 30;                                             // สูงต่อแถวฟอร์ม
        int gapY = 16;                                             // ระยะห่างแนวตั้งแต่ละแถว

        JLabel l1 = new JLabel("Movie Title:");                    // ป้ายชื่อหนัง
        l1.setForeground(Color.WHITE);                             // สีตัวอักษร
        l1.setFont(new Font("Segoe UI", Font.PLAIN, 16));          // ฟอนต์
        l1.setBounds(labelX, formTop, labelW, rowH);               // ตำแหน่ง/ขนาด
        root.add(l1);                                              // เพิ่มลง root

        titleField = new JTextField();                             // ช่องกรอกชื่อหนัง
        titleField.setBounds(fieldX, formTop, fieldW, rowH);       // ตำแหน่ง/ขนาด
        root.add(titleField);                                      // เพิ่มลง root

        JLabel l2 = new JLabel("Show Date:");                      // ป้ายวันเริ่มฉาย
        l2.setForeground(Color.WHITE);                             // สีตัวอักษร
        l2.setFont(new Font("Segoe UI", Font.PLAIN, 16));          // ฟอนต์
        l2.setBounds(labelX, formTop + rowH + gapY, labelW, rowH); // ตำแหน่ง/ขนาด
        root.add(l2);                                              // เพิ่มลง root

        tfShowDate = new JTextField();                             // ช่องวันเริ่มฉาย
        tfShowDate.setToolTipText("dd/MM/yyyy เช่น 10/12/2568 หรือ 10/12/2025"); // ทูลทิปตัวอย่าง
        tfShowDate.setBounds(fieldX, formTop + rowH + gapY, fieldW, rowH); // ตำแหน่ง/ขนาด
        root.add(tfShowDate);                                      // เพิ่มลง root

        JButton btnSave = new JButton("Save");                     // ปุ่มบันทึก
        btnSave.setBounds(centerX - 90, formTop + 2*(rowH + gapY) + 16, 80, 30); // ตำแหน่ง/ขนาด
        JButton btnCancel = new JButton("Cancel");                 // ปุ่มยกเลิก
        btnCancel.setBounds(centerX + 10, formTop + 2*(rowH + gapY) + 16, 90, 30); // ตำแหน่ง/ขนาด
        root.add(btnSave); root.add(btnCancel);                    // เพิ่มปุ่มลง root

        btnCancel.addActionListener(new ActionListener() {         // กดยกเลิก → กลับ AdminPage
            @Override public void actionPerformed(ActionEvent e) {
                new AdminPage(username).setVisible(true);          // เปิดหน้า Admin
                dispose();                                         // ปิดหน้านี้
            }
        });
        btnSave.addActionListener(new ActionListener() {           // กดบันทึก → onSave()
            @Override public void actionPerformed(ActionEvent e) {
                onSave();                                          // ตรวจค่า + เซฟลง MovieStore
            }
        });

        setVisible(true);                                          // แสดงหน้าต่าง
    }

    private void chooseImageAndFitBox() {                          // เปิดไฟล์รูปและย่อแสดงในพรีวิว
        JFileChooser fc = new JFileChooser();                      // ตัวเลือกไฟล์
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return; // ถ้าไม่กด OK ให้ยกเลิก

        selectedImage = fc.getSelectedFile();                      // เก็บไฟล์ที่เลือก
        Image src = new ImageIcon(selectedImage.getAbsolutePath()).getImage(); // โหลดภาพจากไฟล์
        int sw = src.getWidth(null), sh = src.getHeight(null);     // ขนาดภาพต้นฉบับ
        if (sw <= 0 || sh <= 0) { JOptionPane.showMessageDialog(this,"Cannot read image."); return; } // กันรูปเสีย

        double r = Math.min(PREVIEW_MAX_W / (double) sw, PREVIEW_MAX_H / (double) sh); // คำนวณสเกล contain
        int w2 = Math.max(1, (int)Math.round(sw * r));             // กว้างใหม่หลังย่อ
        int h2 = Math.max(1, (int)Math.round(sh * r));             // สูงใหม่หลังย่อ
        Image scaled = src.getScaledInstance(w2, h2, Image.SCALE_SMOOTH); // ย่อแบบเนียน

        previewLabel.setIcon(new ImageIcon(scaled));               // แสดงรูปที่ย่อ
        previewLabel.setText(null);                                // ลบข้อความ "No image"
        int centerX = getWidth() / 2;                              // กึ่งกลางหน้าต่าง
        int x = centerX - w2/2;                                    // X ใหม่ให้รูปอยู่กลาง
        int y = 100;                                               // Y คงเดิม
        previewLabel.setBounds(x, y, w2, h2);                      // ปรับกรอบพรีวิวตามรูป
        previewLabel.repaint();                                    // รีเฟรชหน้าจอ
    }

    private void onSave() {                                        // เมื่อกดปุ่ม Save
        String movieTitle = titleField.getText().trim();            // อ่านชื่อหนัง
        String showDateText = tfShowDate.getText().trim();          // อ่านวันเริ่มฉาย (ถ้ามี)

        if (movieTitle.isEmpty()) {                                 // เช็คชื่อหนังว่าง
            JOptionPane.showMessageDialog(this, "Please enter movie title"); return;
        }
        if (selectedImage == null) {                                // เช็คเลือกรูปแล้วหรือยัง
            JOptionPane.showMessageDialog(this, "Please choose a poster image"); return;
        }

        String showDateIso = "";                                    // เก็บวันฉายแบบ ISO (YYYY-MM-DD)
        if (!showDateText.isEmpty()) {                              // ถ้าผู้ใช้กรอกวันมา
            try {
                showDateIso = toIsoDateFromDDMMYYYY(showDateText);  // แปลง dd/MM/yyyy → ISO
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this,                 // แจ้งรูปแบบไม่ถูกต้อง
                        "Show Date ต้องเป็น dd/MM/yyyy (เช่น 14/10/2568 หรือ 14/10/2025)\nสาเหตุ: " + ex.getMessage());
                return;
            }
        }

        try {
            MovieStore.Movie m = MovieStore.addMovie(movieTitle, selectedImage, showDateIso); // เซฟลง store + ก็อปปี้ไฟล์รูป
            JOptionPane.showMessageDialog(this,                      // แจ้งเพิ่มสำเร็จ
                    "Movie added: " + m.title + (showDateText.isEmpty() ? "" : (" (start: " + showDateText + ")")));
            new AdminPage(username).setVisible(true);               // กลับ Admin
            dispose();                                              // ปิดหน้านี้
        } catch (Exception ex) {                                    // กรณีผิดพลาด IO ฯลฯ
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); // แจ้งข้อผิดพลาด
        }
    }

    private static String toIsoDateFromDDMMYYYY(String ddMMyyyy) {  // แปลง dd/MM/yyyy (รองรับ พ.ศ.) → YYYY-MM-DD
        String[] p = ddMMyyyy.trim().split("/");                    // แยกส่วน
        if (p.length != 3) throw new IllegalArgumentException("รูปแบบไม่ถูกต้อง (ต้องเป็น dd/MM/yyyy)"); // เช็ครูปแบบ
        int d, m, y;                                                // วัน/เดือน/ปี
        try {
            d = Integer.parseInt(p[0]);                             // แปลงวันเป็นตัวเลข
            m = Integer.parseInt(p[1]);                             // แปลงเดือนเป็นตัวเลข
            y = Integer.parseInt(p[2]);                             // แปลงปีเป็นตัวเลข
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("วัน/เดือน/ปี ต้องเป็นตัวเลข"); // แจ้งถ้าไม่ใช่ตัวเลข
        }
        if (y >= 2400) y -= 543;                                    // ถ้ากรอก พ.ศ. ให้แปลงเป็น ค.ศ.
        if (m < 1 || m > 12) throw new IllegalArgumentException("เดือนไม่อยู่ในช่วง 1-12"); // เช็คเดือน
        LocalDate date = LocalDate.of(y, m, d);                     // สร้าง LocalDate (จะ Validate วันในเดือนได้ด้วย)
        return date.toString();                                     // คืน ISO String (YYYY-MM-DD)
    }

    public static void main(String[] args) {                        // main สำหรับเทสเดี่ยว
        SwingUtilities.invokeLater(() -> new Addmovie("admin"));    // เปิดหน้าต่าง Addmovie ด้วยผู้ใช้ admin
    }
}
