import javax.swing.*;                                             // ใช้ Swing ทำ UI

import java.awt.*;                                                // กราฟิก/สี/ฟอนต์
import java.awt.event.ActionListener;                             // ลิสเนอร์ปุ่ม
import java.awt.event.ActionEvent;                                // อีเวนต์ปุ่ม
import java.awt.event.KeyAdapter;                                 // ลิสเนอร์คีย์บอร์ด
import java.awt.event.KeyEvent;                                   // คีย์โค้ด
import java.util.List;                                            // ลิสต์
import javax.swing.*;                                             // (ซ้ำได้ไม่เป็นไร)

public class DeleteMovie extends JFrame {                          // หน้าลบภาพยนตร์จากสโตร์

    private final String username;                                 // ชื่อผู้ใช้ปัจจุบัน
    private DefaultListModel<String> listModel;                    // โมเดลสำหรับ JList
    private JList<String> list;                                    // รายการชื่อหนัง
    private JTextField searchField;                                // ช่องค้นหา

    public DeleteMovie(String username) {                          // ctor
        this.username = username;                                  // เก็บชื่อผู้ใช้

        setTitle("Delete Movie");                                  // ชื่อหน้าต่าง
        setSize(390, 780);                                         // ขนาด
        setLocationRelativeTo(null);                               // กลางจอ
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);            // ปิดแอปเมื่อปิดหน้าต่างนี้
        setResizable(false);                                       // ห้ามปรับขนาด

        // ===== พื้นหลังดำล้วน =====
        JPanel root = new JPanel(null) {                           // root absolute layout
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.BLACK);                           // สีพื้นดำ
                g.fillRect(0, 0, getWidth(), getHeight());         // ระบายเต็มเฟรม
            }
        };
        setContentPane(root);                                      // ตั้งเป็น content pane

        JButton back = new JButton("← Back");                      // ปุ่มกลับ
        back.setFocusPainted(false);                               // ไม่โชว์โฟกัส
        back.setBackground(new Color(35,35,35));                   // สีปุ่ม
        back.setForeground(Color.WHITE);                           // สีตัวอักษร
        back.setBorder(BorderFactory.createEmptyBorder(6,10,6,10));// ขอบใน
        back.setBounds(10, 10, 80, 28);                            // ตำแหน่ง/ขนาด
        root.add(back);                                            // เพิ่มลง root
        back.addActionListener(new ActionListener() {              // คลิกกลับไป AdminPage
            @Override public void actionPerformed(ActionEvent e) {
                new AdminPage(username).setVisible(true);          // เปิดหน้าแอดมิน
                dispose();                                         // ปิดหน้านี้
            }
        });

        JLabel header = new JLabel("Delete Movie", SwingConstants.CENTER); // หัวข้อ
        header.setForeground(new Color(230, 235, 245));            // สีอ่อน
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));       // ฟอนต์หัวข้อ
        header.setBounds(0, 48, getWidth(), 32);                   // ตำแหน่ง/ขนาด
        root.add(header);                                          // เพิ่มลง root

        searchField = new JTextField();                            // ช่องค้นหา
        searchField.setToolTipText("Search title...");             // ทูลทิป
        searchField.setBounds(20, 90, 350, 30);                    // ตำแหน่ง/ขนาด
        root.add(searchField);                                     // เพิ่มลง root

        listModel = new DefaultListModel<>();                      // โมเดลรายการ
        list = new JList<>(listModel);                             // JList ผูกโมเดล
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);// เลือกได้รายการเดียว
        list.setFont(new Font("Segoe UI", Font.PLAIN, 14));        // ฟอนต์
        list.setForeground(Color.WHITE);                           // สีตัวอักษร
        list.setOpaque(false);                                     // โปร่งใส
        list.setBackground(new Color(0,0,0,0));                    // โปร่งใสจริง ๆ

        JScrollPane sp = new JScrollPane(list);                    // ใส่ในสกรอลล์
        sp.setBounds(20, 130, 350, 520);                           // ตำแหน่ง/ขนาด
        sp.setOpaque(false);                                       // โปร่งใส
        sp.getViewport().setOpaque(false);                         // โปร่งใส
        root.add(sp);                                              // เพิ่มลง root

        JButton btnDelete = new JButton("Delete");                 // ปุ่มลบ
        btnDelete.setFocusPainted(false);                          // ไม่โชว์โฟกัส
        btnDelete.setBackground(new Color(170,40,40));             // สีแดง
        btnDelete.setForeground(Color.WHITE);                      // สีตัวอักษร
        btnDelete.setBorder(BorderFactory.createEmptyBorder(10,16,10,16)); // ขอบใน
        btnDelete.setBounds(20, 660, 120, 36);                     // ตำแหน่ง/ขนาด
        root.add(btnDelete);                                       // เพิ่มลง root

        JButton btnRefresh = new JButton("Refresh");               // ปุ่มรีเฟรช
        btnRefresh.setFocusPainted(false);                         // ไม่โชว์โฟกัส
        btnRefresh.setBackground(new Color(60,60,60));             // สีเทาเข้ม
        btnRefresh.setForeground(Color.WHITE);                     // สีตัวอักษร
        btnRefresh.setBorder(BorderFactory.createEmptyBorder(10,16,10,16)); // ขอบใน
        btnRefresh.setBounds(150, 660, 120, 36);                   // ตำแหน่ง/ขนาด
        root.add(btnRefresh);                                      // เพิ่มลง root

        loadList("");                                              // โหลดรายการหนังทั้งหมด (ไม่กรอง)

        btnRefresh.addActionListener(new ActionListener() {        // คลิกรีเฟรช
            @Override public void actionPerformed(ActionEvent e) {
                loadList(searchField.getText().trim());            // โหลดใหม่ตามคำค้น
            }
        });
        btnDelete.addActionListener(new ActionListener() {         // คลิกลบ
            @Override public void actionPerformed(ActionEvent e) {
                onDelete();                                        // ดำเนินการลบ
            }
        });
        searchField.addKeyListener(new KeyAdapter() {              // พิมพ์ค้นหาแล้วกรองทันที
            @Override public void keyReleased(KeyEvent e) { loadList(searchField.getText().trim()); }
        });
    }

    private void loadList(String filter) {                         // โหลดรายการหนัง + กรองด้วย keyword
        listModel.clear();                                         // ล้างรายการเก่า
        List<MovieStore.Movie> movies = MovieStore.loadAll();      // โหลดทั้งหมดจากสโตร์
        String q = filter == null ? "" : filter.toLowerCase();     // คำค้นแบบตัวพิมพ์เล็ก

        for (MovieStore.Movie m : movies) {                        // วนทุกเรื่อง
            String display = m.title + (m.showDate == null || m.showDate.isEmpty() ? "" : ("  •  " + m.showDate)); // ข้อความแสดง
            if (q.isEmpty() || display.toLowerCase().contains(q)) { // ถ้าไม่กรอง/หรือมีคำค้นตรง
                listModel.addElement(display);                     // เพิ่มในลิสต์
            }
        }
    }

    private void onDelete() {                                      // กระบวนการลบเมื่อกดปุ่ม
        String selected = list.getSelectedValue();                  // รายการที่เลือก
        if (selected == null) {                                     // ไม่ได้เลือก
            JOptionPane.showMessageDialog(this, "Please select a movie to delete."); // แจ้งเตือน
            return;                                                // ยกเลิก
        }
        String title = selected.split("  •  ")[0];                 // ตัดเอาเฉพาะชื่อหนัง

        int ok = JOptionPane.showConfirmDialog(this,                // กล่องยืนยัน
                "Delete \"" + title + "\" ?\nThis will also remove its poster file.",
                "Confirm Delete", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;                   // ถ้าไม่โอเค ยกเลิก

        try {
            boolean removed = MovieStore.deleteMovieByTitle(title); // ลบจาก CSV และรูป
            if (removed) {
                JOptionPane.showMessageDialog(this, "Deleted: " + title); // แจ้งลบสำเร็จ
                loadList(searchField.getText().trim());            // โหลดรายการใหม่
            } else {
                JOptionPane.showMessageDialog(this, "Not found: " + title); // ไม่เจอชื่อ
            }
        } catch (Exception ex) {                                    // ผิดพลาด
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); // แจ้ง error
        }
    }

    public static void main(String[] args) {                        // main ทดสอบเดี่ยว
        SwingUtilities.invokeLater(() -> new DeleteMovie("admin").setVisible(true)); // เปิดหน้าลบหนัง
    }
}
