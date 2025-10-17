// No package (or add your package name if needed)                       // ไม่มีแพ็กเกจ (เพิ่มได้ถ้าต้องการ)
import javax.swing.*;                                                    // Swing UI
import java.awt.*;                                                       // กราฟิก/เลย์เอาต์/สี
import java.io.File;                                                     // ไฟล์
import java.util.List;                                                   // รายการที่นั่ง
import java.util.Objects;                                                // ตรวจ null/อ็อบเจ็กต์

public class Payment extends JFrame {                                     // หน้าชำระเงิน (QR)

    private static final int WIDTH = 390, HEIGHT = 780;                   // ขนาดเฟรม

    // Change this to your QR image path (jpg/png). If not found, a white demo box will be shown.
    private static final String QR_IMAGE_PATH = "C:/movie project/picture/qqqqq/qrcode.jpg"; // พาธภาพ QR (เดโม่)

    private final String username;                                        // ผู้ใช้
    private final MovieStore.Movie movie;                                  // หนัง
    private final String theater;      // theater name                     // โรง
    private final String showDateIso;  // YYYY-MM-DD                        // วันฉาย (ISO)
    private final String showTime;     // HH:mm                             // เวลา
    private final List<String> seats;  // e.g., ["E05","E06"]              // รายการที่นั่ง
    private final int totalBaht;       // total price                       // ราคารวม

    public Payment(String username,
                   MovieStore.Movie movie,
                   String theater,
                   String showDateIso,
                   String showTime,
                   List<String> seats,
                   int totalBaht) {

        this.username   = Objects.requireNonNull(username);               // เซ็ตและตรวจไม่เป็น null
        this.movie      = Objects.requireNonNull(movie);
        this.theater    = Objects.requireNonNull(theater);
        this.showDateIso= Objects.requireNonNull(showDateIso);
        this.showTime   = Objects.requireNonNull(showTime);
        this.seats      = Objects.requireNonNull(seats);
        this.totalBaht  = totalBaht;

        // Use a font that renders English dialogs nicely
        UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 14)); // ตั้งค่า UIManager
        UIManager.put("OptionPane.buttonFont",  new Font("Segoe UI", Font.PLAIN, 14));

        buildUI();                                                        // สร้าง UI
    }

    private void buildUI() {                                              // วางเลย์เอาต์หน้าจอ
        setTitle("Payment");                                              // ชื่อหน้าต่าง
        setSize(WIDTH, HEIGHT);                                           // ขนาด
        setLocationRelativeTo(null);                                      // เปิดกลางจอ
        setResizable(false);                                              // ห้ามปรับขนาด
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);                // ปิดแค่หน้านี้

        // ===== Black background =====
        JPanel root = new JPanel(new BorderLayout()){
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.BLACK);                                  // พื้นหลังดำ
                g.fillRect(0,0,getWidth(),getHeight());
            }
        };
        setContentPane(root);                                             // ใช้เป็นคอนเทนต์หลัก

        // ===== Header =====
        JPanel header = new JPanel(null);                                  // ส่วนหัว absolute layout
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(WIDTH, 70));

        JButton back = new JButton("← Back");                              // ปุ่มย้อนกลับ
        back.setFocusPainted(false);
        back.setBackground(new Color(35,35,35));
        back.setForeground(Color.WHITE);
        back.setBorder(BorderFactory.createEmptyBorder(6,12,6,12));
        back.setBounds(10,10,80,28);
        back.addActionListener(e -> { new Home(username).setVisible(true); dispose(); }); // กลับ Home
        header.add(back);

        JLabel title = new JLabel("Payment (QR)");                         // หัวข้อ
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBounds(110, 12, 260, 28);
        header.add(title);

        root.add(header, BorderLayout.NORTH);                               // ใส่ด้านบน

        // ===== Body =====
        JPanel body = new JPanel(null);                                     // เนื้อหาหลัก absolute
        body.setOpaque(false);

        JLabel info = new JLabel("<html>" +                                  // สรุปรายการที่ซื้อ
                "<b>" + movie.title + "</b><br>" +
                theater + "<br>" +
                "Date: " + showDateIso + "  Time: " + showTime + "<br>" +
                "Seats: " + String.join(", ", seats) + "<br>" +
                "Total: ฿" + totalBaht +
                "</html>");
        info.setForeground(Color.WHITE);
        info.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        info.setBounds(20, 10, WIDTH - 40, 90);
        body.add(info);

        // ===== QR image or demo box =====
        final int qrW = 210, qrH = 210;                                    // ขนาด QR
        final int qrX = (WIDTH - qrW) / 2, qrY = 120;                      // ตำแหน่ง QR

        File qrFile = new File(QR_IMAGE_PATH);                              // ตรวจไฟล์ QR
        if (qrFile.exists()) {
            Image img = new ImageIcon(QR_IMAGE_PATH).getImage()
                    .getScaledInstance(qrW, qrH, Image.SCALE_SMOOTH);      // ย่อภาพ QR
            JLabel qrImg = new JLabel(new ImageIcon(img));
            qrImg.setBounds(qrX, qrY, qrW, qrH);
            body.add(qrImg);
        } else {
            JPanel qrDemo = new JPanel();                                   // กล่องเดโม่ถ้าไม่พบไฟล์
            qrDemo.setBackground(Color.WHITE);
            qrDemo.setBounds(qrX, qrY, qrW, qrH);
            qrDemo.setBorder(BorderFactory.createLineBorder(new Color(200,160,80), 3));
            body.add(qrDemo);

            JLabel hint = new JLabel("QR Demo (file not found)", SwingConstants.CENTER); // ข้อความแจ้ง
            hint.setForeground(new Color(180,180,180));
            hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            hint.setBounds(0, qrY + qrH + 6, WIDTH, 20);
            body.add(hint);
        }

        JButton btnPay = new JButton("Confirm / Pay");                      // ปุ่มยืนยัน/จ่าย
        btnPay.setFocusPainted(false);
        btnPay.setBackground(new Color(40,100,40));                         // เขียวแสดงยืนยัน
        btnPay.setForeground(Color.WHITE);
        btnPay.setBorder(BorderFactory.createEmptyBorder(8,16,8,16));
        btnPay.setBounds((WIDTH-160)/2, qrY + qrH + 34, 160, 36);
        body.add(btnPay);

        root.add(body, BorderLayout.CENTER);                                // ใส่ลงกลางหน้าจอ

        // ===== Action: save ticket -> Home =====
        btnPay.addActionListener(e -> {                                     // เมื่อจ่าย/ยืนยัน
            try {
                TicketStore.addTicket(                                      // บันทึกตั๋วลงไฟล์ tickets.csv
                        username,
                        movie.title,
                        theater,
                        showDateIso,
                        showTime,
                        seats,
                        totalBaht
                );

                JOptionPane.showMessageDialog(this,                          // แจ้งสำเร็จ
                        "Payment successful! Ticket saved.",
                        "Message",
                        JOptionPane.INFORMATION_MESSAGE);

                new Home(username).setVisible(true);                        // กลับ Home
                dispose();

            } catch (Throwable ex) {                                        // กรณีผิดพลาด
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Payment/save failed: " + ex.getClass().getSimpleName() + ": " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    // ===== Test main (remove in production if not needed) =====
    public static void main(String[] args) {                                 // main สำหรับทดสอบเดี่ยว
        SwingUtilities.invokeLater(() -> {
            // Adapt to your MovieStore.Movie constructor
            MovieStore.Movie dummy = new MovieStore.Movie(                   // สร้างหนังเดโม่
                    "Demo Movie", "poster.jpg", "2025-10-15"
            );
            java.util.List<String> seats = java.util.Arrays.asList("E05", "E06"); // เลือกสองที่นั่ง

            new Payment(                                                     // เปิดหน้าจ่ายเงินเดโม่
                    "admin",
                    dummy,
                    "Major Lotus Kamphaeng Saen",
                    "2025-10-15",
                    "16:10",
                    seats,
                    280
            ).setVisible(true);
        });
    }
}
