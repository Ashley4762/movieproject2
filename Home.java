import javax.swing.*;                                                   // คอมโพเนนต์ Swing

import java.awt.*;                                                      // กราฟิก/เลย์เอาต์/สี/ฟอนต์
import java.awt.event.*;                                                // อีเวนต์เมาส์/ปุ่ม
import java.awt.image.BufferedImage;                                    // จัดการรูป
import java.io.File;                                                    // ไฟล์
import javax.imageio.ImageIO;                                           // อ่านรูป
import java.util.List;                                                  // รายการหนัง

public class Home extends JFrame {                                       // หน้าหลักผู้ใช้

    // ===== ขนาดหน้าจอ/พิกัดหลัก =====
    private static final int FRAME_W = 390;                              // กว้าง 390
    private static final int FRAME_H = 780;                              // สูง 780

    private static final int HEADER_H = 190;                             // ความสูงส่วนหัว

    // โลโก้มุมซ้ายบน
    private static final int LOGO_X = 12;                                // x โลโก้
    private static final int LOGO_Y = 10;                                // y โลโก้
    private static final int LOGO_W = 130;                               // กว้างโลโก้
    private static final int LOGO_H = 130;                               // สูงโลโก้

    private static final int BTN_W = 60;                                 // ปุ่มหัวมุม กว้าง
    private static final int BTN_H = 40;                                 // ปุ่มหัวมุม สูง

    private static final int TITLE_X = 28;                               // x ป้าย Home
    private static final int TITLE_Y = 140;                              // y ป้าย Home
    private static final int TITLE_W = 260;                              // กว้างป้าย
    private static final int TITLE_H = 40;                               // สูงป้าย

    // แถวโปสเตอร์
    private static final int ROW_SCROLL_H = 240;                         // ความสูงสกรอลล์แถวโปสเตอร์
    private static final int CARD_W = 150;                               // กว้างการ์ด
    private static final int CARD_H = 225;                               // สูงการ์ด

    // ===== พาธรูป =====
    private static final String LOGO_PATH =
            "C:/movie project/picture/qqqqq/logofire.png";               // พาธโลโก้ (แก้ให้ตรงเครื่อง)
    private static final String PROFILE_ICON_PATH = null;                // ถ้ามีไอคอนโปรไฟล์ให้ใส่พาธ

    private final String username;                                       // ชื่อผู้ใช้ปัจจุบัน
    private JPanel row;                                                  // คอนเทนเนอร์ของการ์ดโปสเตอร์

    public Home(String username) {                                       // คอนสตรักเตอร์
        this.username = username;                                        // เซ็ตชื่อผู้ใช้
        buildUI();                                                       // สร้างองค์ประกอบ UI
    }

    private void buildUI() {                                             // วางเลย์เอาต์หน้าจอ
        setTitle("Home");                                                // ชื่อหน้าต่าง
        setSize(FRAME_W, FRAME_H);                                       // ขนาด
        setResizable(false);                                             // ห้ามปรับขนาด
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);                  // ปิดโปรแกรมเมื่อปิดหน้าต่าง
        setLocationRelativeTo(null);                                     // เปิดกลางจอ
        setLayout(new BorderLayout());                                   // ใช้ BorderLayout

        // ===== พื้นหลัง “ดำล้วน” =====
        JPanel background = new JPanel(new BorderLayout()) {             // พาเนลพื้นหลัง
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.BLACK);                                 // สีดำ
                g.fillRect(0, 0, getWidth(), getHeight());               // ทาเต็มพื้นที่
            }
        };
        setContentPane(background);                                      // ใช้เป็นคอนเทนต์หลัก

        // ===== เนื้อหาโปร่งใส + สกรอลล์แนวตั้งทั้งหน้า =====
        JPanel content = new JPanel();                                   // พาเนลรวมเนื้อหา
        content.setOpaque(false);                                        // โปร่งใส
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));     // เรียงตามแกน Y

        // ===== Header =====
        JPanel header = new JPanel(null);                                // ส่วนหัว absolute layout
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(FRAME_W, HEADER_H));       // ตั้งความสูงส่วนหัว

        // โลโก้ซ้ายบน
        JLabel logo = new JLabel();                                      // label สำหรับรูปโลโก้
        logo.setBounds(LOGO_X, LOGO_Y, LOGO_W, LOGO_H);
        ImageIcon logoIcon = fitIconToBox(LOGO_PATH, LOGO_W, LOGO_H, 0); // โหลด/ย่อภาพแบบ contain
        if (logoIcon != null) logo.setIcon(logoIcon);                    // ถ้าอ่านได้ ใส่รูป
        else {
            logo.setText("LOGO");                                        // ถ้าไม่ได้ แสดงข้อความแทน
            logo.setForeground(Color.WHITE);
            logo.setFont(new Font("Segoe UI", Font.BOLD, 16));
            logo.setHorizontalAlignment(SwingConstants.CENTER);
            logo.setVerticalAlignment(SwingConstants.CENTER);
            logo.setBorder(BorderFactory.createLineBorder(new Color(180,120,30), 1)); // เส้นขอบ
            logo.setOpaque(true);
            logo.setBackground(new Color(20,20,20));                     // กล่องเทาเข้ม
        }
        header.add(logo);

        // 🎫 My Tickets
        RoundedButton ticketBtn = new RoundedButton("🎫");                // ปุ่มตั๋ว
        ticketBtn.setToolTipText("My Tickets");                          // ข้อความช่วย
        ticketBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        ticketBtn.setBounds(235, 12, BTN_W, BTN_H);
        ticketBtn.addActionListener(e -> {                                // คลิกปุ่ม
            if (!Session.isLoggedIn()) { new login(); dispose(); return; } // ถ้ายังไม่ล็อกอิน → ไป login
            new MyTickets(username).setVisible(true);                    // เปิด MyTickets
            dispose();                                                   // ปิดหน้า Home ปัจจุบัน
        });
        header.add(ticketBtn);

        // 👤 Profile/Admin
        RoundedButton profileBtn = new RoundedButton("");                 // ปุ่มโปรไฟล์
        profileBtn.setBounds(300, 12, BTN_W, BTN_H);
        ImageIcon prof = (PROFILE_ICON_PATH == null)
                ? null : fitIconToBox(PROFILE_ICON_PATH, BTN_W-10, BTN_H-10, 0); // โหลดรูปโปรไฟล์ถ้ามี
        if (prof != null) profileBtn.setIcon(prof);                      // ใช้รูปแทนตัวอักษร
        else {
            profileBtn.setText("👤");                                     // ใช้อีโมจิแทน
            profileBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        }
        profileBtn.setToolTipText(Session.isLoggedIn() ? ("Account: " + username) : "Sign in"); // tooltip
        profileBtn.addActionListener(e -> {                               // คลิกโปรไฟล์
            if (!Session.isLoggedIn()) { new login(); dispose(); return; } // ยังไม่ล็อกอิน → ไป login
            if (Session.isAdmin) new AdminPage(username).setVisible(true); // ถ้าเป็นแอดมิน → AdminPage
            else new ProfileUser(username).setVisible(true);               // มิฉะนั้น → ProfileUser
            dispose();                                                     // ปิดหน้า Home ปัจจุบัน
        });
        header.add(profileBtn);

        // Title
        JLabel title = new JLabel("Home");                                 // ป้ายคำว่า Home
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        title.setBounds(TITLE_X, TITLE_Y, TITLE_W, TITLE_H);
        header.add(title);

        content.add(header);                                               // ใส่ header ลง content

        // ===== แถวโปสเตอร์แนวนอน =====
        row = new JPanel();                                                // คอนเทนเนอร์การ์ด
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));               // เรียงตามแกน X
        row.add(Box.createHorizontalStrut(12));                            // เว้นขอบซ้าย

        List<MovieStore.Movie> movies = MovieStore.loadAll();              // โหลดหนังทั้งหมด
        if (movies == null || movies.isEmpty()) {                          // ถ้าไม่มีหนัง
            row.add(blankCard("No movies yet\nAdd from Admin"));           // แสดงการ์ดว่าง
            row.add(Box.createHorizontalStrut(12));
        } else {
            for (MovieStore.Movie m : movies) {                            // ถ้ามีหนัง
                row.add(makePosterCard(m));                                // สร้างการ์ดโปสเตอร์ทีละเรื่อง
                row.add(Box.createHorizontalStrut(12));                    // เว้นระยะ
            }
        }

        JScrollPane horizontal = new JScrollPane(                          // สกรอลล์แนวนอน
                row, JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        horizontal.setOpaque(false);
        horizontal.getViewport().setOpaque(false);
        horizontal.setBorder(null);
        horizontal.getHorizontalScrollBar().setUnitIncrement(16);          // เลื่อนลื่นขึ้น
        horizontal.setPreferredSize(new Dimension(FRAME_W, ROW_SCROLL_H)); // ความสูงโซนแถวโปสเตอร์

        JPanel holder = new JPanel(new BorderLayout());                    // ห่อด้วย holder
        holder.setOpaque(false);
        holder.add(horizontal, BorderLayout.CENTER);

        content.add(holder);                                               // ใส่ลง content
        content.add(Box.createVerticalStrut(24));                          // เว้นระยะด้านล่าง

        // สกรอลล์แนวตั้งรวมหน้า
        JScrollPane vertical = new JScrollPane(                            // สกรอลล์ทั้งหน้า
                content, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        vertical.setBorder(null);
        vertical.setOpaque(false);
        vertical.getViewport().setOpaque(false);
        vertical.getVerticalScrollBar().setUnitIncrement(18);              // เลื่อนนุ่ม
        enableDragToScroll(vertical);                                      // ลากหน้าจอเพื่อสกรอลล์ได้

        background.add(vertical, BorderLayout.CENTER);                     // ใส่ลงพื้นหลัง
        setVisible(true);                                                  // แสดงหน้าต่าง
    }

    // ======== Cards/Helpers ========

    private JComponent blankCard(String msg) {                             // การ์ดข้อความว่าง
        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(CARD_W, CARD_H));
        JLabel lab = new JLabel("<html><div style='text-align:center;'>"
                + msg.replace("\n","<br>") + "</div></html>", SwingConstants.CENTER); // ใช้ HTML จัดบรรทัด
        lab.setForeground(Color.LIGHT_GRAY);
        lab.setBorder(BorderFactory.createLineBorder(new Color(180,120,30), 1));     // เส้นขอบ
        card.add(lab, BorderLayout.CENTER);
        return card;
    }

    private JComponent makePosterCard(MovieStore.Movie m) {                // สร้างการ์ดโปสเตอร์ 1 ใบ
        JPanel card = new JPanel(null);
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(CARD_W, CARD_H));

        JLabel cover = new JLabel();                                       // กล่องรูป
        cover.setBounds(0, 0, CARD_W, CARD_H);
        cover.setOpaque(true);
        cover.setBackground(new Color(20,20,20));                          // สีพื้นหลัง
        cover.setBorder(BorderFactory.createLineBorder(new Color(180,120,30), 1)); // เส้นขอบ

        // รูปแบบ "cover" ให้รูปเต็มกรอบเสมอ
        ImageIcon poster = fitIconCover(m.imagePath, CARD_W, CARD_H);      // ครอป/scale ให้เต็มกรอบ
        if (poster != null) cover.setIcon(poster);                         // ถ้ามีรูป ใส่รูป
        else {
            cover.setText("No Image");                                     // ถ้าไม่มีรูป
            cover.setForeground(Color.LIGHT_GRAY);
            cover.setHorizontalAlignment(SwingConstants.CENTER);
            cover.setVerticalAlignment(SwingConstants.CENTER);
        }
        card.add(cover);

        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));    // เปลี่ยนเมาส์เป็นมือ
        card.addMouseListener(new MouseAdapter() {                          // คลิกการ์ด
            @Override public void mouseClicked(MouseEvent e) {
                if (!Session.isLoggedIn()) { new login(); dispose(); return; } // ยังไม่ล็อกอิน → ไป login
                new MovieDetail(username, m).setVisible(true);             // เปิดรายละเอียดหนัง
                dispose();                                                 // ปิดหน้า Home
            }
        });
        return card;
    }

    private void enableDragToScroll(JScrollPane sp) {                      // ให้ลากเพื่อเลื่อนสกรอลล์ได้
        final Point[] last = {null};                                       // เก็บตำแหน่งล่าสุด
        JViewport vp = sp.getViewport();
        vp.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { last[0] = e.getPoint(); } // เริ่มลาก
            @Override public void mouseReleased(MouseEvent e) { last[0] = null; }        // ปล่อยเมาส์
        });
        vp.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                if (last[0] == null) return;                               // ถ้าไม่อยู่ในสถานะลาก
                Point p = e.getPoint();                                    // ตำแหน่งใหม่
                JViewport v = sp.getViewport();
                Point view = v.getViewPosition();                          // จุดเลื่อนปัจจุบัน
                view.translate(last[0].x - p.x, last[0].y - p.y);          // คำนวณระยะเลื่อน
                if (view.x < 0) view.x = 0;                                // กันล้นซ้าย/บน
                if (view.y < 0) view.y = 0;
                Component viewComp = v.getView();
                int maxX = Math.max(0, viewComp.getWidth() - v.getWidth());// ขอบขวา/ล่าง
                int maxY = Math.max(0, viewComp.getHeight() - v.getHeight());
                if (view.x > maxX) view.x = maxX;
                if (view.y > maxY) view.y = maxY;
                v.setViewPosition(view);                                   // ตั้งค่าจุดเลื่อนใหม่
                last[0] = p;                                               // อัปเดตตำแหน่งล่าสุด
            }
        });
    }

    /** ย่อภาพพอดีกล่อง (contain) – ใช้กับโลโก้/ไอคอน */
    public static ImageIcon fitIconToBox(String pathOrResource, int boxWidth, int boxHeight, int padding) {
        try {
            BufferedImage image = readImage(pathOrResource);               // อ่านรูป (ไฟล์หรือ resource)
            if (image == null) return null;

            int maxW = Math.max(1, boxWidth - padding * 2);               // ขนาดวาดจริงหลังหัก padding
            int maxH = Math.max(1, boxHeight - padding * 2);
            double scale = Math.min(maxW / (double) image.getWidth(), maxH / (double) image.getHeight()); // scale contain
            int w = Math.max(1, (int) Math.round(image.getWidth() * scale));
            int h = Math.max(1, (int) Math.round(image.getHeight() * scale));
            Image scaled = image.getScaledInstance(w, h, Image.SCALE_SMOOTH); // ย่อภาพ
            return new ImageIcon(scaled);                                  // คืนเป็น ImageIcon
        } catch (Exception e) {
            return null;                                                   // ถ้ามีปัญหา คืน null
        }
    }

    /** ครอป-กลาง (cover) – ให้รูปเต็มกรอบเสมอ ใช้กับโปสเตอร์ */
    public static ImageIcon fitIconCover(String pathOrResource, int targetW, int targetH) {
        try {
            BufferedImage src = readImage(pathOrResource);                 // อ่านรูป
            if (src == null) return null;

            int sw = src.getWidth(), sh = src.getHeight();                 // ขนาดจริงของรูป
            double scale = Math.max(targetW / (double) sw, targetH / (double) sh); // scale cover (ครอบจอ)
            int scaledW = Math.max(1, (int) Math.round(sw * scale));
            int scaledH = Math.max(1, (int) Math.round(sh * scale));
            Image scaled = src.getScaledInstance(scaledW, scaledH, Image.SCALE_SMOOTH); // ย่อ/ขยาย

            BufferedImage canvas = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB); // ผ้าใบเปล่า
            Graphics2D g2 = canvas.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); // ให้สวย
            int ox = (targetW - scaledW) / 2;                              // จัดกลางแนวนอน
            int oy = (targetH - scaledH) / 2;                              // จัดกลางแนวตั้ง
            g2.drawImage(scaled, ox, oy, null);                            // วาดรูปที่ย่อแล้วลงผ้าใบ
            g2.dispose();
            return new ImageIcon(canvas);                                  // คืน ImageIcon
        } catch (Exception e) {
            return null;                                                   // อ่านรูปไม่ได้
        }
    }

    private static BufferedImage readImage(String pathOrResource) {        // อ่านรูปจาก path หรือ resource
        try {
            File f = new File(pathOrResource);                             // กรณีเป็น path ไฟล์
            if (f.exists()) return ImageIO.read(f);
            String rp = (pathOrResource != null && pathOrResource.startsWith("/"))
                    ? pathOrResource : ("/" + (pathOrResource == null ? "" : pathOrResource)); // สร้างพาธ resource
            java.net.URL u = Home.class.getResource(rp);                   // หา resource ใน classpath
            if (u != null) return ImageIO.read(u);                         // อ่านได้ก็คืนภาพ
        } catch (Exception ignored) {}
        return null;                                                       // ไม่พบ/อ่านไม่ได้
    }

    // ปุ่มโค้งมน
    private static class RoundedButton extends JButton {                    // ปุ่มสไตล์โค้ง
        private final int radius = 10;                                     // รัศมีโค้ง
        RoundedButton(String text) {
            super(text);
            setFocusPainted(false);                                        // ไม่โชว์ focus
            setContentAreaFilled(false);                                   // จะระบายเอง
            setBorderPainted(false);                                       // ไม่ใช้เส้นขอบมาตรฐาน
            setForeground(Color.WHITE);                                    // ตัวหนังสือขาว
            setBackground(new Color(35,35,35));                            // พื้นหลังเทาเข้ม
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));     // เมาส์เป็นมือ
        }
        @Override protected void paintComponent(Graphics g) {              // ระบายพื้นหลังโค้งมนเอง
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // ลบรอยหยัก
            int w = getWidth(), h = getHeight();
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, w-1, h-1, radius*2, radius*2);         // วาดกล่องโค้ง
            super.paintComponent(g);                                       // วาดตัวอักษร
            g2.setColor(new Color(220,220,220));                           // เส้นขอบสีอ่อน
            g2.drawRoundRect(0, 0, w-1, h-1, radius*2, radius*2);
            g2.dispose();
        }
        @Override public boolean isOpaque() { return false; }              // ให้ระบบรู้ว่าโปร่งใส
    }

    // สำหรับเทสเดี่ยว
    public static void main(String[] args) {                               // main ทดสอบ
        SwingUtilities.invokeLater(() -> {
            // จำลองล็อกอินเพื่อให้เปิดหน้าอื่นได้
            Session.set("admin", true); // หรือ false ถ้าเป็น user       // เซ็ตสถานะเดโม
            new Home(Session.username);                                      // เปิดหน้า Home
        });
    }
}
