import javax.swing.*;                                             // ใช้คลาส UI จาก Swing
import java.awt.*;                                                // กราฟิก/สี/ฟอนต์/เลย์เอาต์
import java.awt.event.ActionEvent;                                // อีเวนต์ของปุ่ม/คอมโพเนนต์
import java.awt.event.ActionListener;                             // อินเทอร์เฟซลิสเนอร์อีเวนต์
import java.awt.image.BufferedImage;                              // จัดการรูปบัฟเฟอร์
import java.io.File;                                              // จัดการไฟล์
import java.time.LocalDate;                                       // วันที่ (ไม่มีเวลา)
import java.util.*;                                               // คอลเลกชันทั่วไป
import java.util.List;                                            // ลิสต์เจเนริก

public class MovieDetail extends JFrame {                          // หน้ารายละเอียดหนัง + เลือกวัน/รอบ/ไปเลือกที่นั่ง

    // ===== ขนาดหน้าจอ =====
    private static final int WIDTH = 390, HEIGHT = 780;            // ขนาดเฟรมหลัก

    // ===== โปสเตอร์/หัวแถบ =====
    private static final int X_MARGIN = 10;                        // ระยะขอบซ้าย/ขวา
    private static final int POSTER_X = 10;                  // ตำแหน่ง X ของโปสเตอร์
    private static final int POSTER_Y = 86;                        // ตำแหน่ง Y ของโปสเตอร์
    private static final int POSTER_W = 90;                        // กว้างโปสเตอร์
    private static final int POSTER_H = 64;                        // สูงโปสเตอร์

    private static final int DAY_X = POSTER_X;                     // X ของแถบเลือกวัน
    private static final int DAY_Y = POSTER_Y + POSTER_H + 8;      // Y ของแถบเลือกวัน (ถัดจากโปสเตอร์)
    private static final int DAY_W = WIDTH - 2 * X_MARGIN;         // กว้างแถบเลือกวัน
    private static final int DAY_H = 56;                           // สูงแถบเลือกวัน

    private static final int HEADER_H = DAY_Y + DAY_H + 8;         // ความสูงรวมของส่วนหัว

    // ===== แถวโรงหนัง =====
    private static final int ROW_X = 10 ;                           // X ของรายการโรง
    private static final int ROW_Y = 0;                            // Y ของรายการโรง
    private static final int ROW_W = WIDTH - 2 * X_MARGIN;         // กว้างของรายการโรง
    private static final int ROW_H = 120;                          // สูงของแถวโรง

    // ===== โลโก้ Major ข้างหน้าชื่อสาขา =====
    private static final String MAJOR_LOGO_PATH = "C:/movie project/picture/qqqqq/logofire.png"; // พาธไอคอนโรง (เดโม่)
    private static final int MAJOR_ICON_W   = 24;                  // กว้างไอคอนโรง
    private static final int MAJOR_ICON_H   = 36;                  // สูงไอคอนโรง
    private static final int MAJOR_ICON_GAP = 10;                  // ช่องว่างระหว่างไอคอนกับข้อความ

    private final MovieStore.Movie movie;                           // ข้อมูลหนังที่เปิดดู
    private final String username;                                  // ผู้ใช้ปัจจุบัน

    private JPanel dateStrip;                                       // แถบปุ่มเลือกวัน (Toggle)
    private ButtonGroup dateGroup;                                  // กลุ่มให้เลือกได้วันเดียว
    private JPanel listContainer;                                   // พื้นที่วางแถวโรง/รอบ
    private Map<LocalDate, List<TheaterShow>> schedule;             // ตารางรอบฉายจำลอง 7 วัน

    public MovieDetail(String username, MovieStore.Movie movie) {   // คอนสตรักเตอร์
        this.username = username;                                   // เก็บชื่อผู้ใช้
        this.movie = movie;                                         // เก็บข้อมูลหนัง
        buildScheduleOneTheater();                                  // สร้างตารางเวลา (เดโม่ 1 โรง)
        buildUI();                                                  // สร้างและจัดวาง UI
    }

    private void buildUI() {                                        // จัดเลย์เอาต์หน้าจอ
        setTitle(movie.title);                                      // ตั้งชื่อหน้าต่างเป็นชื่อหนัง
        setSize(WIDTH, HEIGHT);                                     // กำหนดขนาดหน้าต่าง
        setLocationRelativeTo(null);                                // เปิดกลางจอ
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);             // ปิดโปรแกรมเมื่อปิดหน้าต่างนี้
        setResizable(false);                                        // ไม่ให้ปรับขนาด

        // ===== พื้นหลัง “ดำล้วน” =====
        JPanel root = new JPanel(new BorderLayout()) {              // พาเนลหลักแบบ BorderLayout
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.BLACK);                            // สีพื้นหลังดำ
                g.fillRect(0, 0, getWidth(), getHeight());          // ระบายเต็มเฟรม
            }
        };
        setContentPane(root);                                       // ใช้ root เป็นคอนเทนต์

        // ===== Header =====
        JPanel header = new JPanel(null);                            // ส่วนหัวใช้ absolute layout
        header.setOpaque(false);                                     // โปร่งใส (พื้นหลังให้ root ระบาย)
        header.setPreferredSize(new Dimension(WIDTH, HEADER_H));     // ความสูงส่วนหัว
        root.add(header, BorderLayout.NORTH);                        // วางส่วนหัวด้านบน

        JButton back = new JButton("←");                             // ปุ่มย้อนกลับ
        back.setFocusPainted(false);                                 // ไม่โชว์กรอบโฟกัส
        back.setBackground(new Color(35,35,35));                     // พื้นหลังปุ่ม
        back.setForeground(Color.WHITE);                             // สีตัวอักษร
        back.setBorder(BorderFactory.createEmptyBorder(6,12,6,12));  // ระยะขอบในปุ่ม
        back.setBounds(10, 10, 44, 28);                              // ตำแหน่ง/ขนาดปุ่ม
        back.addActionListener(new ActionListener() {                // คลิกแล้วกลับหน้า Home
            @Override public void actionPerformed(ActionEvent e) {
                new Home(username).setVisible(true);                 // เปิด Home พร้อม username
                dispose();                                           // ปิดหน้าปัจจุบัน
            }
        });
        header.add(back);                                            // ใส่ปุ่มลงส่วนหัว

        JLabel title = new JLabel(movie.title);                      // ป้ายชื่อหนัง
        title.setForeground(Color.WHITE);                            // สีตัวอักษร
        title.setFont(new Font("Sarabun", Font.BOLD, 22));           // ฟอนต์หัวข้อ
        title.setBounds(10, 50, WIDTH-20, 28);                       // ตำแหน่ง/ขนาด
        header.add(title);                                           // เพิ่มลงส่วนหัว

        // โปสเตอร์ (เต็มกรอบแบบ cover)
        JLabel poster = new JLabel();                                // กล่องรูปโปสเตอร์
        poster.setBorder(BorderFactory.createLineBorder(new Color(180,120,30),1)); // เส้นขอบทองอ่อน
        poster.setBounds(POSTER_X, POSTER_Y, POSTER_W, POSTER_H);    // ตำแหน่ง/ขนาดรูป
        ImageIcon posterIcon = fitIconCover(movie.imagePath, POSTER_W, POSTER_H); // โหลด+ครอปแบบ cover
        if (posterIcon != null) poster.setIcon(posterIcon);          // ถ้ามีรูปให้แสดง
        header.add(poster);                                          // ใส่ลงส่วนหัว

        JLabel sub = new JLabel(movie.showDate == null || movie.showDate.isEmpty()
                ? "" : "Starts: " + thaiDate(movie.showDate));       // บรรทัดย่อย: วันเริ่มฉาย (แปลง พ.ศ.)
        sub.setForeground(new Color(240,240,240));                   // สีเทาสว่าง
        sub.setFont(new Font("Sarabun", Font.PLAIN, 12));            // ฟอนต์เล็ก
        sub.setBounds(POSTER_X + POSTER_W + 10, POSTER_Y + 22, WIDTH-120, 18); // วางข้างโปสเตอร์
        header.add(sub);                                             // เพิ่มลงส่วนหัว

        // ===== แถบเลือกวัน =====
        dateStrip = new JPanel();                                    // พาเนลวางปุ่มวัน
        dateStrip.setOpaque(false);                                  // โปร่งใส
        dateStrip.setLayout(new BoxLayout(dateStrip, BoxLayout.X_AXIS)); // เรียงแนวนอน
        dateGroup = new ButtonGroup();                               // จัดกลุ่มปุ่ม Toggle

        LocalDate today = LocalDate.now();                           // วันที่วันนี้
        for (int i = 0; i < 7; i++) {                                // สร้างปุ่ม 7 วัน (วันนี้ + 6 วัน)
            LocalDate d = today.plusDays(i);                         // วันที่เป้าหมาย
            String label = "<html><div style='text-align:center'>"   // HTML ทำสองบรรทัด
                    + (i == 0 ? "Today" : "Day")
                    + "<br><b>" + d.getDayOfMonth() + "</b></div></html>";
            JToggleButton b = new JToggleButton(label);              // ปุ่มสลับเลือกวัน
            b.setForeground(Color.WHITE);                            // สีข้อความ
            b.setBackground(new Color(45,45,45));                    // สีพื้นปุ่ม
            b.setFocusPainted(false);                                // ไม่แสดงโฟกัส
            b.setBorder(BorderFactory.createLineBorder(new Color(120,120,120))); // เส้นขอบเทา
            b.setPreferredSize(new Dimension(72, 52));               // ขนาดปุ่มคงที่
            b.setMaximumSize(new Dimension(72, 52));                 // จำกัดสูงสุด (ให้เท่ากัน)
            dateGroup.add(b);                                        // ใส่ในกลุ่ม (เลือกได้ปุ่มเดียว)
            dateStrip.add(Box.createHorizontalStrut(6));             // เว้นระยะระหว่างปุ่ม
            dateStrip.add(b);                                        // เพิ่มปุ่มลงแถบ

            final LocalDate pick = d;                                 // เก็บค่าวันไว้ใน final สำหรับลิสเนอร์
            b.addActionListener(new ActionListener() {                // เมื่อกดปุ่มวัน
                @Override public void actionPerformed(ActionEvent e) {
                    refreshRow(pick);                                 // โหลดแถวโรงตามวันนั้น
                }
            });
            if (i == 0) b.setSelected(true);                          // ค่าเริ่มต้นเลือก "วันนี้"
        }

        JScrollPane dayScroll = new JScrollPane(dateStrip);           // ใส่แถบวันในสกรอลล์
        dayScroll.setOpaque(false);                                   // โปร่งใส
        dayScroll.getViewport().setOpaque(false);                     // วิวพอร์ตโปร่งใส
        dayScroll.setBorder(null);                                    // ไม่ใช้เส้นขอบ
        dayScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);   // ไม่ให้สกรอลล์แนวตั้ง
        dayScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER); // ไม่โชว์แถบสกรอลล์แนวนอน
        dayScroll.addMouseWheelListener(e -> {                        // ใช้ล้อเมาส์ไถแนวนอน
            JViewport v = dayScroll.getViewport();                    // อ้างอิง viewport
            Point p = v.getViewPosition();                            // ตำแหน่งมุมซ้ายบน
            p.x += e.getWheelRotation() * 40;                         // ขยับตามทิศล้อเมาส์
            if (p.x < 0) p.x = 0;                                     // ชนซ้ายสุด = 0
            int maxX = dateStrip.getWidth() - v.getWidth();           // คำนวณขวาสุด
            if (p.x > maxX) p.x = Math.max(0, maxX);                  // ไม่เกินขวาสุด
            v.setViewPosition(p);                                     // อัปเดตตำแหน่งเลื่อน
        });
        dayScroll.setBounds(DAY_X, DAY_Y, DAY_W, DAY_H);              // ตำแหน่ง/ขนาดของสกรอลล์แถบวัน
        header.add(dayScroll);                                        // เพิ่มลงส่วนหัว

        // ===== Center =====
        JPanel center = new JPanel(null);                              // โซนกลาง (absolute)
        center.setOpaque(false);                                       // โปร่งใส
        root.add(center, BorderLayout.CENTER);                         // วางตรงกลาง

        listContainer = new JPanel(null);                              // พื้นที่แสดงแถวโรง/เวลาฉาย
        listContainer.setOpaque(false);                                // โปร่งใส
        listContainer.setBounds(ROW_X, ROW_Y, ROW_W, ROW_H);           // ขนาดพื้นที่
        center.add(listContainer);                                     // เพิ่มลงศูนย์กลาง

        refreshRow(today);                                             // แสดงข้อมูลของ "วันนี้" ทันที
    }

    private void refreshRow(LocalDate date) {                          // โหลด/อัปเดตแถวโรงตามวัน
        listContainer.removeAll();                                     // เคลียร์ของเก่า
        List<TheaterShow> shows = schedule.getOrDefault(date, Collections.emptyList()); // ดึงรายการโรงของวันนั้น
        if (!shows.isEmpty()) {                                        // ถ้ามีรายการ
            JComponent row = theaterRow(shows.get(0), ROW_W, ROW_H);   // เดโม่: แสดงโรงเดียว
            row.setBounds(0, 0, ROW_W, ROW_H);                         // กำหนดตำแหน่ง/ขนาด
            listContainer.add(row);                                    // เพิ่มลงคอนเทนเนอร์
        }
        listContainer.revalidate();                                    // รีเลย์เอาต์ใหม่
        listContainer.repaint();                                       // วาดใหม่
    }

    private JComponent theaterRow(TheaterShow t, int width, int height) { // วาด 1 แถวของโรงหนัง
        JPanel row = new JPanel(null);                                  // พาเนลแถวหนึ่ง
        row.setOpaque(false);                                           // โปร่งใส
        row.setBorder(BorderFactory.createCompoundBorder(               // เส้นขอบ + ระยะขอบใน
                BorderFactory.createLineBorder(new Color(60,60,60)),
                BorderFactory.createEmptyBorder(8,8,8,8)
        ));

        int left = 10;                                                  // ระยะ X เริ่มซ้าย

        JLabel name = new JLabel(t.name);                               // ป้ายชื่อสาขาโรง
        name.setForeground(Color.WHITE);                                // สีตัวอักษร
        name.setFont(new Font("Sarabun", Font.BOLD, 16));               // ฟอนต์หัวข้อ
        name.setBounds(left, 6, width - left - 10, 26);                 // ตำแหน่ง/ขนาด

        ImageIcon majorIcon = fitIconToBox(MAJOR_LOGO_PATH, MAJOR_ICON_W, MAJOR_ICON_H); // โหลดโลโก้โรงแบบ contain
        if (majorIcon != null) {
            name.setIcon(majorIcon);                                    // ใส่ไอคอนหน้า text
            name.setIconTextGap(MAJOR_ICON_GAP);                        // ระยะห่างไอคอน-ตัวหนังสือ
            name.setVerticalAlignment(SwingConstants.CENTER);           // จัดกลางแนวตั้ง
        }
        row.add(name);                                                  // เพิ่มป้ายชื่อลงแถว

        // ⇨ เปลี่ยนเป็นอังกฤษล้วน + ตัวคั่น ASCII
        JLabel meta = new JLabel("TH | " + t.screenType + " | " + t.distanceKm); // เมทาดาตา: ภาษา/รูปแบบจอ/ระยะทาง
        meta.setForeground(new Color(210,210,210));                     // สีเทาอ่อน
        meta.setFont(new Font("Sarabun", Font.PLAIN, 12));              // ฟอนต์เล็ก
        meta.setBounds(left, 28 + 6, width - left - 10, 16);            // ตำแหน่ง
        row.add(meta);                                                  // เพิ่มลงแถว

        int x = 10, y = 52;                                             // เริ่มวางปุ่มเวลา
        for (String time : t.times) {                                   // วนสร้างปุ่มเวลาฉาย
            final String showTime = time;                                // เก็บเวลาไว้ใช้ในลิสเนอร์
            JButton b = new JButton(showTime);                           // ปุ่มแสดงเวลา
            b.setFocusPainted(false);                                    // ไม่แสดงโฟกัส
            b.setBackground(new Color(50,50,50));                        // สีพื้นปุ่ม
            b.setForeground(Color.WHITE);                                // สีอักษร
            b.setBorder(BorderFactory.createEmptyBorder(6,10,6,10));     // ขอบในปุ่ม
            b.setBounds(x, y, 58, 28);                                   // ตำแหน่ง/ขนาด
            b.addActionListener(new ActionListener() {                   // คลิกเลือกเวลา
                @Override public void actionPerformed(ActionEvent e) {
                    LocalDate picked = getPickedDate();                  // วันปัจจุบันที่เลือกในแถบวัน
                    new SeatSelection(username, movie, t.name, picked, showTime).setVisible(true); // เปิดหน้าเลือกที่นั่ง
                }
            });
            row.add(b);                                                  // เพิ่มปุ่มลงแถว
            x += 66;                                                     // ขยับ X สำหรับปุ่มถัดไป
        }

        row.setSize(width, height);                                      // เซ็ตขนาดแถว (ป้องกันคุมเลย์เอาต์)
        return row;                                                      // คืนคอมโพเนนต์แถวโรง
    }

    private LocalDate getPickedDate() {                                  // คืนวันที่ที่ผู้ใช้เลือกในแถบวัน
        int idx = 0;                                                     // นับลำดับปุ่มที่เจอ
        for (Component c : dateStrip.getComponents()) {                  // วนดูลูกของแถบวัน
            if (c instanceof JToggleButton) {                            // ถ้าเป็นปุ่ม Toggle
                if (((JToggleButton) c).isSelected()) break;             // ถ้าเจอปุ่มที่ถูกเลือกแล้วหยุด
                idx++;                                                   // ยังไม่ใช่ ก็นับเพิ่ม
            }
        }
        return LocalDate.now().plusDays(idx);                            // วันที่ = วันนี้ + offset ที่นับได้
    }

    private static class TheaterShow {                                   // โครงข้อมูลแสดง 1 โรง
        final String name, distanceKm, screenType;                       // ชื่อ/ระยะทาง/ประเภทจอ
        final List<String> times;                                        // รายการเวลา
        TheaterShow(String n, String d, String s, List<String> t) {      // คอนสตรักเตอร์
            name=n; distanceKm=d; screenType=s; times=t;                 // เซ็ตฟิลด์
        }
    }

    // ตัวอย่างตารางเวลา (1 โรง)
    private void buildScheduleOneTheater() {                             // สร้างตารางเดโม่: 1 โรง 7 วัน เวลาเดิม
        schedule = new HashMap<>();                                      // สร้างแมพว่าง
        LocalDate base = LocalDate.now();                                // วันนี้เป็นฐาน
        String theaterName = "Major Lotus Kamphaeng Saen";               // ชื่อโรงตัวอย่าง
        List<String> fixedTimes = Arrays.asList("11:30","13:40","16:10","19:00"); // เวลาเดิมทุกวัน
        for (int d = 0; d < 7; d++) {                                    // ทำ 7 วัน
            LocalDate day = base.plusDays(d);                            // วันที่เป้าหมาย
            schedule.put(day, List.of(                                   // ใส่รายการโรงของวันนั้น
                    // ⇨ เปลี่ยนหน่วยเป็น km (อังกฤษ)
                    new TheaterShow(theaterName, "22.82 km", "2D", fixedTimes) // โรงเดียว เวลาชุดเดียว
            ));
        }
    }

    private static String thaiDate(String iso) {                         // แปลงวันที่ ISO → dd/MM/พ.ศ.
        try {
            LocalDate d = LocalDate.parse(iso);                          // พาร์สวันที่
            return String.format("%02d/%02d/%d", d.getDayOfMonth(), d.getMonthValue(), d.getYear()+543); // บวก 543
        } catch (Exception e) { return iso; }                            // ถ้าพาร์สไม่ได้ คืนค่าดิบ
    }

    // ================= helpers =================

    /** ย่อภาพให้พอดีกรอบ (letterbox/contain) – ใช้กับโลโก้ */
    private static ImageIcon fitIconToBox(String path, int boxW, int boxH) { // ย่อรูปไม่ครอปให้พอดีกล่อง
        try {
            BufferedImage src = loadImage(path);                         // โหลดภาพ
            if (src == null) return null;                                // ถ้าโหลดไม่ได้ คืน null
            double scale = Math.min(boxW / (double) src.getWidth(), boxH / (double) src.getHeight()); // อัตราขยาย
            int w = Math.max(1, (int) Math.round(src.getWidth() * scale));  // ความกว้างใหม่
            int h = Math.max(1, (int) Math.round(src.getHeight() * scale)); // ความสูงใหม่
            Image scaled = src.getScaledInstance(w, h, Image.SCALE_SMOOTH);  // ย่อเนียน
            return new ImageIcon(scaled);                                // คืนเป็นไอคอน
        } catch (Exception e) {
            return null;                                                 // ผิดพลาดก็คืน null
        }
    }

    /** ครอป-กลางแบบ "cover" ให้รูปเต็มกรอบเสมอ – ใช้กับโปสเตอร์ */
    private static ImageIcon fitIconCover(String path, int targetW, int targetH) { // ครอปแบบ cover (เต็มกรอบ)
        try {
            BufferedImage src = loadImage(path);                         // โหลดภาพ
            if (src == null) return null;                                // โหลดไม่ได้ → null

            int sw = src.getWidth();                                     // กว้างต้นฉบับ
            int sh = src.getHeight();                                    // สูงต้นฉบับ

            double scale = Math.max(targetW / (double) sw, targetH / (double) sh); // สเกลให้ด้านสั้นสุดพอดีกรอบ
            int scaledW = Math.max(1, (int) Math.round(sw * scale));     // กว้างที่ย่อ/ขยายแล้ว
            int scaledH = Math.max(1, (int) Math.round(sh * scale));     // สูงที่ย่อ/ขยายแล้ว

            Image scaled = src.getScaledInstance(scaledW, scaledH, Image.SCALE_SMOOTH); // ย่อแบบเนียน

            BufferedImage canvas = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB); // ผ้าใบเป้าหมาย
            Graphics2D g2 = canvas.createGraphics();                     // กราฟิก 2D
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); // เนียนขึ้น
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);             // คุณภาพดี
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);            // ลบรอยหยัก

            int ox = (targetW - scaledW) / 2;                            // ออฟเซ็ต X ให้รูปอยู่กลาง
            int oy = (targetH - scaledH) / 2;                            // ออฟเซ็ต Y ให้รูปอยู่กลาง
            g2.drawImage(scaled, ox, oy, null);                          // วาดรูปลงผ้าใบ
            g2.dispose();                                                // คืนทรัพยากร

            return new ImageIcon(canvas);                                // คืนไอคอนภาพที่ครอปกลางแล้ว
        } catch (Exception e) {
            return null;                                                 // ผิดพลาด → null
        }
    }

    private static BufferedImage loadImage(String path) {                // โหลดรูปจากไฟล์หรือ resource
        try {
            File f = new File(path);                                     // อ้างไฟล์โดยตรง
            if (f.exists()) return javax.imageio.ImageIO.read(f);        // ถ้ามีไฟล์ อ่านจากดิสก์
            String rp = (path != null && path.startsWith("/")) ? path : ("/" + (path == null ? "" : path)); // สร้างพาธ resource
            java.net.URL u = MovieDetail.class.getResource(rp);          // หา resource ใน classpath
            if (u != null) return javax.imageio.ImageIO.read(u);         // ถ้ามี อ่านจาก resource
        } catch (Exception ignored) {}                                   // เงียบหากผิดพลาด
        return null;                                                     // ไม่พบ → null
    }
}
