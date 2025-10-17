import javax.swing.*;                                    // ใช้คอมโพเนนต์ Swing
import java.awt.*;                                       // ใช้คลาสกราฟิก/เลย์เอาต์/สี/ฟอนต์
import java.awt.event.ActionEvent;                       // ใช้อีเวนต์ปุ่ม
import java.time.LocalDate;                              // วันที่ (ไม่มีเวลา)
import java.time.format.DateTimeFormatter;               // ฟอร์แมตวันที่
import java.util.ArrayList;                              // ลิสต์แบบเพิ่ม/ลบได้
import java.util.List;                                   // อินเทอร์เฟซ List
import java.util.Set;                                    // เซ็ต (ไม่มีซ้ำ)

public class SeatSelection extends JFrame {              // หน้าจอเลือกที่นั่ง สืบทอด JFrame

    private static final int WIDTH = 390, HEIGHT = 780;            // ขนาดหน้าต่าง

    // ราคา
    private static final int PRICE_NORMAL = 140;         // ราคาที่นั่งปกติ
    private static final int PRICE_HONEYMOON = 160;      // ราคาที่นั่ง Honeymoon

    // ขนาดที่นั่ง + ระยะห่าง
    private static final int SEAT_SIZE = 24;             // กว้าง/สูง ปุ่มที่นั่ง (px)
    private static final int GAP_X = 4;                  // เว้นระยะแนวนอนระหว่างปุ่ม
    private static final int GAP_Y = 6;                  // เว้นระยะแนวตั้งระหว่างแถว

    // จำนวนแถว/คอลัมน์
    private static final int ROWS = 11; // A..K            // 11 แถว (A ถึง K)
    private static final int COLS = 12;                    // 12 คอลัมน์ (01..12)

    private final String username;                        // ผู้ใช้ปัจจุบัน
    private final MovieStore.Movie movie;                 // หนังที่เลือก
    private final String theater;                         // โรงที่เลือก
    private final LocalDate showDate;                     // วันที่ฉาย (LocalDate)
    private final String showTime;                        // เวลาแสดง (HH:mm)
    private final String showDateIso; // YYYY-MM-DD        // เก็บรูปแบบ ISO เผื่อเรียกคลาส store

    private enum SeatType { NORMAL, HONEYMOON }           // ประเภทที่นั่ง
    private final SeatType[][] seatType = new SeatType[ROWS][COLS]; // แมทริกซ์ประเภทที่นั่ง
    private final boolean[][] booked   = new boolean[ROWS][COLS];   // แมทริกซ์สถานะ “จองแล้ว”
    private final boolean[][] selected = new boolean[ROWS][COLS];   // แมทริกซ์สถานะ “ที่ผู้ใช้เลือกอยู่”

    private JLabel totalLabel;                            // ป้ายแสดงราคารวม

    public SeatSelection(String username,                 // คอนสตรักเตอร์: รับบริบทรอบฉาย
                              MovieStore.Movie movie,
                              String theater,
                              LocalDate date,
                              String time) {
        this.username = username;                         // เซ็ตค่า
        this.movie = movie;
        this.theater = theater;
        this.showDate = date;
        this.showTime = time;
        this.showDateIso = date.toString(); // YYYY-MM-DD  // แปลง LocalDate เป็นสตริง ISO

        initSeatArrays();   // กำหนดประเภทเก้าอี้ + โหลดที่นั่งถูกจองแล้ว
        buildUI();          // สร้าง UI ทั้งหมด
    }

    private void buildUI() {                              // วางเลย์เอาต์หน้าจอ
        setTitle("Select seats");                         // ชื่อหน้าต่าง
        setSize(WIDTH, HEIGHT);                           // ขนาด
        setLocationRelativeTo(null);                      // เปิดกลางจอ
        setResizable(false);                              // ไม่ให้ย่อ/ขยาย
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);// ปิดเฉพาะหน้าต่างนี้

        // ===== พื้นหลังดำล้วน =====
        JPanel root = new JPanel(new BorderLayout()) {    // พาเนลหลัก border layout
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.BLACK);                 // สีดำ
                g.fillRect(0, 0, getWidth(), getHeight());// ทาสีเต็มพื้นหลัง
            }
        };
        setContentPane(root);                             // ใช้เป็นคอนเทนต์หลัก

        // ===== Header =====
        JPanel header = new JPanel(null);                 // พาเนลบน: ใช้ absolute layout
        header.setOpaque(false);                          // โปร่งใส (ให้เห็นพื้นหลังดำ)
        header.setPreferredSize(new Dimension(WIDTH, 130));// สูง 130
        root.add(header, BorderLayout.NORTH);             // วางบนสุด

        JButton back = new JButton("←");                  // ปุ่มย้อนกลับ
        back.setFocusPainted(false);
        back.setBackground(new Color(35,35,35));
        back.setForeground(Color.WHITE);
        back.setBorder(BorderFactory.createEmptyBorder(6,12,6,12));
        back.setBounds(10,10,44,28);                      // ตำแหน่งปุ่ม
        back.addActionListener(e -> dispose());           // คลิกแล้วปิดหน้านี้
        header.add(back);                                 // ใส่ลง header

        JLabel title = new JLabel(movie.title);           // ชื่อหนัง
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Sarabun", Font.BOLD, 20));
        title.setBounds(10, 44, WIDTH-20, 24);
        header.add(title);

        DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy"); // ฟอร์แมตวัน
        JLabel meta = new JLabel(theater + "  •  " + showDate.format(df) + "  " + showTime); // ข้อมูลโรง/วัน/เวลา
        meta.setForeground(new Color(220,220,220));
        meta.setFont(new Font("Sarabun", Font.PLAIN, 12));
        meta.setBounds(10, 68, WIDTH-20, 18);
        header.add(meta);

        // แถบ SCREEN (วาดรูปครึ่งวงกลม)
        JPanel screen = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();              // ใช้ Graphics2D
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // ลบรอยหยัก
                int w = getWidth(), h = getHeight();                  // ขนาดพาเนล
                g2.setColor(new Color(210, 180, 120));                // สีทองอ่อน
                g2.fillRoundRect(10, h/2 - 8, w - 20, 16, 60, 60);    // วาดแท่งโค้ง
                g2.setColor(Color.BLACK);
                g2.setFont(getFont().deriveFont(Font.BOLD, 12f));     // ฟอนต์คำว่า SCREEN
                String txt = "SCREEN";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(txt, (w - fm.stringWidth(txt))/2, h/2 + 4); // จัดกึ่งกลาง
                g2.dispose();
            }
        };
        screen.setOpaque(false);
        screen.setBounds(10, 92, WIDTH-20, 36);           // ตำแหน่งแถบหน้าจอ
        header.add(screen);                                // ใส่ลง header

        // ===== Center =====
        JPanel center = new JPanel(new BorderLayout());    // โซนกลางแบบ BorderLayout
        center.setOpaque(false);
        root.add(center, BorderLayout.CENTER);             // ใส่กลางหน้าจอ

        JPanel seatBlock = new JPanel();                   // บล็อกรวมผังที่นั่ง
        seatBlock.setOpaque(false);
        seatBlock.setLayout(new BoxLayout(seatBlock, BoxLayout.Y_AXIS)); // เรียงเป็นแถวแนวตั้ง
        seatBlock.setBorder(BorderFactory.createEmptyBorder(6, 10, 10, 10));

        for (int r = 0; r < ROWS; r++) {                   // วนทุกแถว
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, GAP_X, 0)); // แถวหนึ่ง
            rowPanel.setOpaque(false);
            rowPanel.add(rowLabel(r));                     // ป้ายชื่อแถว (ซ้าย)

            for (int c = 0; c < COLS; c++) {               // วนทุกคอลัมน์
                int rr = r, cc = c;                        // เก็บ index ไว้ใช้ใน lambda
                JButton b = new JButton();                 // ปุ่มที่นั่ง
                b.setMargin(new Insets(0,0,0,0));
                b.setPreferredSize(new Dimension(SEAT_SIZE, SEAT_SIZE)); // ขนาดปุ่ม
                b.setFocusPainted(false);
                b.setBorderPainted(false);
                b.setOpaque(true);
                paintSeat(b, rr, cc);                      // ระบายสี/กรอบตามสถานะปัจจุบัน
                b.addActionListener(ev -> {                // เมื่อคลิกที่นั่ง
                    if (booked[rr][cc]) return;            // ถ้าจองแล้ว ห้ามคลิก
                    selected[rr][cc] = !selected[rr][cc];  // toggle เลือก/ไม่เลือก
                    paintSeat(b, rr, cc);                  // ทาสีใหม่ตามสถานะ
                    updateTotal();                         // อัปเดตราคารวม
                });
                rowPanel.add(b);                           // ใส่ปุ่มลงแถว
            }
            rowPanel.add(rowLabel(r));                     // ป้ายชื่อแถว (ขวา)
            seatBlock.add(rowPanel);                       // ใส่แถวลงบล็อก
            seatBlock.add(Box.createVerticalStrut(GAP_Y)); // เว้นบรรทัดระหว่างแถว
        }

        JScrollPane sp = new JScrollPane(                  // ครอบที่นั่งด้วยสกรอลล์แนวตั้ง
                seatBlock,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(16);    // เลื่อนลื่นขึ้น
        center.add(sp, BorderLayout.CENTER);               // ใส่ตรงกลางของ center

        // ===== Footer =====
        JPanel footer = new JPanel(null);                  // พื้นที่แสดง legend + ราคารวม + ปุ่มยืนยัน
        footer.setOpaque(false);
        footer.setPreferredSize(new Dimension(WIDTH, 150));
        center.add(footer, BorderLayout.SOUTH);

        legendBox(footer, 28, 20, new Color(180,30,30), "Normal ฿" + PRICE_NORMAL);      // กล่องอธิบายสี Normal
        legendBox(footer, 200, 20, new Color(110,70,170), "Honeymoon ฿" + PRICE_HONEYMOON); // กล่องอธิบายสี Honeymoon

        totalLabel = new JLabel("Total: ฿0");              // ป้ายราคารวมเริ่มต้น
        totalLabel.setForeground(Color.WHITE);
        totalLabel.setFont(new Font("Sarabun", Font.BOLD, 16));
        totalLabel.setBounds(28, 80, 200, 26);
        footer.add(totalLabel);

        JButton confirm = new JButton("Confirm");          // ปุ่มยืนยัน
        confirm.setFocusPainted(false);
        confirm.setBackground(new Color(35,35,35));
        confirm.setForeground(Color.WHITE);
        confirm.setBorder(BorderFactory.createEmptyBorder(8,16,8,16));
        confirm.setBounds(WIDTH - 28 - 110, 76, 110, 32);  // ตำแหน่งปุ่ม
        confirm.addActionListener(this::onConfirm);        // ผูกแอคชัน onConfirm
        footer.add(confirm);

        updateTotal();                                     // คำนวณราคารวมครั้งแรก (0)
    }

    private void onConfirm(ActionEvent e) {                // เมื่อกดปุ่ม Confirm
        List<String> seatList = new ArrayList<>();         // เก็บรหัสที่นั่งที่เลือก
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (selected[r][c]) {                      // ถ้าเลือกอยู่
                    seatList.add(rowName(r) + String.format("%02d", (c + 1))); // เช่น E05
                }
            }
        }
        if (seatList.isEmpty()) {                          // ถ้ายังไม่ได้เลือก
            JOptionPane.showMessageDialog(this, "กรุณาเลือกที่นั่งก่อน",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int total = 0;                                     // คำนวณราคารวมอีกครั้งสำหรับบันทึก
        for (int r=0;r<ROWS;r++) for (int c=0;c<COLS;c++) if (selected[r][c]) {
            total += (seatType[r][c] == SeatType.NORMAL) ? PRICE_NORMAL : PRICE_HONEYMOON;
        }

        // ✔ ล็อกเก้าอี้ทันที (กันคนอื่นเลือกซ้ำ)
        //   ถ้าต้องการล็อกหลังจ่ายเงิน ให้ย้ายไปเรียกใน Payment หลังชำระเสร็จ
        SeatStore.bookSeats(movie.title, theater, showDateIso, showTime, seatList);

        new Payment(                                      // เปิดหน้าจ่ายเงิน
                username,
                movie,
                theater,
                showDateIso,   // YYYY-MM-DD
                showTime,      // HH:mm
                seatList,
                total
        ).setVisible(true);

        dispose();                                         // ปิดหน้าต่างนี้
    }

    private JLabel rowLabel(int r) {                       // ป้ายตัวอักษรแถว (A..K)
        JLabel lab = new JLabel(rowName(r));
        lab.setForeground(Color.WHITE);
        lab.setPreferredSize(new Dimension(18, SEAT_SIZE));
        return lab;
    }

    private static String rowName(int r) { return String.valueOf((char)('A' + r)); } // แปลง 0→'A', 1→'B', ...

    private void paintSeat(JButton b, int r, int c) {      // ระบายสี/กรอบของปุ่มที่นั่งตามสถานะ
        if (booked[r][c]) {                                // ถ้าเป็นที่นั่งที่มีคนจองแล้ว
            b.setBackground(Color.BLACK);                  // ให้เป็นสีดำ
            b.setEnabled(false);                           // กดไม่ได้
            b.setBorderPainted(false);
            return;
        }
        Color base = (seatType[r][c] == SeatType.NORMAL)   // สีพื้นตามประเภท
                ? new Color(180,30,30)
                : new Color(110,70,170);
        if (selected[r][c]) {                              // ถ้า user เลือกอยู่
            b.setBackground(base.brighter());              // ทำให้สว่างขึ้น
            b.setBorder(BorderFactory.createLineBorder(new Color(250,250,250), 2)); // ใส่กรอบขาว
            b.setBorderPainted(true);
        } else {
            b.setBackground(base);                         // สีปกติ
            b.setBorderPainted(false);                     // ไม่มีกรอบ
        }
    }

    private void legendBox(JPanel parent, int x, int y, Color color, String text) { // วาดกล่อง legend สี+ข้อความ
        JPanel p = new JPanel(null);
        p.setOpaque(false);
        p.setBounds(x, y, 190, 40);

        JPanel swatch = new JPanel();                      // สี่เหลี่ยมสีตัวอย่าง
        swatch.setBackground(color);
        swatch.setBounds(0, 8, 24, 24);
        p.add(swatch);

        JLabel lab = new JLabel(text);                     // ข้อความ
        lab.setForeground(Color.WHITE);
        lab.setBounds(32, 8, 160, 24);
        p.add(lab);

        parent.add(p);                                     // ใส่ลงใน footer
    }

    private void updateTotal() {                           // คำนวณราคารวมปัจจุบัน
        int total = 0;
        for (int r=0;r<ROWS;r++) for (int c=0;c<COLS;c++) if (selected[r][c]) {
            total += (seatType[r][c] == SeatType.NORMAL) ? PRICE_NORMAL : PRICE_HONEYMOON;
        }
        totalLabel.setText("Total: ฿" + total);            // แสดงผล
    }

    /** กำหนดประเภทเก้าอี้ และโหลด/มาร์คเก้าอี้ที่ถูกจองแล้วให้เป็น booked */
    private void initSeatArrays() {                        // เตรียมข้อมูลที่นั่งทั้งหมด
        for (int r=0;r<ROWS;r++) {
            for (int c=0;c<COLS;c++) {
                seatType[r][c] = (r <= 3) ? SeatType.HONEYMOON : SeatType.NORMAL; // A-D = Honeymoon
                booked[r][c]   = false;                   // เริ่มต้นยังไม่จอง
                selected[r][c] = false;                   // ยังไม่ถูกเลือก
            }
        }

        // โหลด set ของที่นั่งที่ถูกจองแล้วจากไฟล์
        Set<String> bookedSet = SeatStore.loadBooked(      // อ่านที่จองแล้วของ “รอบฉายนี้”
                movie.title, theater, showDateIso, showTime
        );
        for (int r=0;r<ROWS;r++) {
            for (int c=0;c<COLS;c++) {
                String seatId = rowName(r) + String.format("%02d", c+1); // เช่น A01
                if (bookedSet.contains(seatId)) {
                    booked[r][c] = true;                  // มาร์คเป็นจองแล้ว → paintSeat() จะทำให้ดำ/กดไม่ได้
                }
            }
        }
    }
}  // จบคลาส
