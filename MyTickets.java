import javax.swing.*;                                                     // Swing UI
import java.awt.*;                                                        // กราฟิก/สี/ฟอนต์
import java.awt.event.ActionListener;                                     // ActionListener
import java.awt.event.ActionEvent;                                        // ActionEvent
import java.time.LocalDateTime;                                           // วันเวลา
import java.time.format.DateTimeFormatter;                                // ฟอร์แมตวันที่
import java.util.List;                                                    // รายการตั๋ว

public class MyTickets extends JFrame {                                    // หน้าประวัติตั๋วของผู้ใช้

    private static final int WIDTH = 390, HEIGHT = 780;                    // ขนาดเฟรม
    private final String username;                                         // ผู้ใช้ปัจจุบัน

    public MyTickets(String username) {                                    // ctor
        this.username = username;                                          // เก็บชื่อผู้ใช้
        setTitle("My Tickets");                                            // ชื่อหน้าต่าง
        setSize(WIDTH, HEIGHT);                                            // ขนาด
        setLocationRelativeTo(null);                                       // เปิดกลางจอ
        setResizable(false);                                               // ห้ามปรับขนาด
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);                 // ปิดเฉพาะหน้านี้

        // ===== พื้นหลัง "ดำสนิท" ทั้งหน้าจอ =====
        JPanel root = new JPanel(new BorderLayout()){
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.BLACK);                                   // ดำล้วน
                g.fillRect(0, 0, getWidth(), getHeight());                 // ทาเต็มพื้นที่
            }
        };
        setContentPane(root);                                              // ใช้เป็นคอนเทนต์หลัก

        // ===== Header =====
        JPanel header = new JPanel(null);                                  // ส่วนหัว absolute
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(WIDTH, 70));

        JButton back = new JButton("← Back");                              // ปุ่มย้อนกลับ
        back.setFocusPainted(false);
        back.setBackground(new Color(35,35,35));
        back.setForeground(Color.WHITE);
        back.setBorder(BorderFactory.createEmptyBorder(6,12,6,12));
        back.setBounds(10,10,80,28);
        back.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) {
                new Home(username).setVisible(true);                       // กลับหน้า Home
                dispose();
            }
        });
        header.add(back);

        JLabel title = new JLabel("My Tickets");                            // หัวหน้าเพจ
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Sarabun", Font.BOLD, 22));
        title.setBounds(100, 12, WIDTH-110, 28);
        header.add(title);

        root.add(header, BorderLayout.NORTH);                               // ใส่ด้านบน

        // ===== List area =====
        JPanel list = new JPanel();                                         // รายการตั๋ว (คอลัมน์)
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        List<TicketStore.Ticket> tickets = TicketStore.loadByUser(username); // โหลดตั๋วของผู้ใช้
        if (tickets.isEmpty()) {                                            // ถ้าไม่เคยซื้อ
            JLabel empty = new JLabel("No purchase history yet", SwingConstants.CENTER);
            empty.setForeground(Color.WHITE);
            list.add(Box.createVerticalStrut(40));
            list.add(empty);
            list.add(Box.createVerticalGlue());
        } else {
            for (TicketStore.Ticket t : tickets) {                          // วาดการ์ดตั๋วทีละใบ
                list.add(ticketCard(t));
                list.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane sp = new JScrollPane(
                list,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);                    // สกรอลล์แนวตั้ง
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        root.add(sp, BorderLayout.CENTER);                                  // ใส่กลางหน้าจอ
    }

    private JComponent ticketCard(TicketStore.Ticket t) {                   // วาดการ์ดตั๋ว 1 ใบ
        JPanel card = new JPanel(null);
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(350, 110));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80,80,80)),
                BorderFactory.createEmptyBorder(8,8,8,8)));

        JLabel title = new JLabel(t.movieTitle);                            // ชื่อหนัง
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Sarabun", Font.BOLD, 14));
        title.setBounds(10, 8, 330, 18);
        card.add(title);

        JLabel sub = new JLabel(t.theater + " • " + t.showDate + " " + t.showTime); // โรง + วันเวลา
        sub.setForeground(new Color(220,220,220));
        sub.setBounds(10, 28, 330, 16);
        card.add(sub);

        JLabel seats = new JLabel("Seats: " + t.seatsCsv.replace(';', ',')); // แสดงที่นั่ง (แปง ; → ,)
        seats.setForeground(new Color(220,220,220));
        seats.setBounds(10, 46, 330, 16);
        card.add(seats);

        JLabel price = new JLabel("฿" + t.totalBaht);                       // ราคา
        price.setForeground(Color.WHITE);
        price.setFont(new Font("Sarabun", Font.BOLD, 16));
        price.setBounds(10, 68, 120, 22);
        card.add(price);

        JLabel time = new JLabel("Purchased: " + toMinuteString(t.createdAt)); // เวลาออกตั๋ว (นาที)
        time.setForeground(new Color(200,200,200));
        time.setBounds(140, 68, 200, 22);
        card.add(time);

        return card;
    }

    // แปลง createdAt เป็น "yyyy-MM-dd HH:mm" (รองรับข้อมูลเก่า)
    private static String toMinuteString(String s) {
        try {
            // รองรับทั้งรูปแบบที่มี T หรือเว้นวรรค
            LocalDateTime dt = LocalDateTime.parse(s.replace(' ', 'T'));
            return dt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        } catch (Exception e) {
            // ถ้าพาร์สไม่ได้ ให้ตัดแบบคร่าว ๆ
            String x = s.replace('T', ' ');
            return (x.length() >= 16) ? x.substring(0, 16) : x;
        }
    }
}
