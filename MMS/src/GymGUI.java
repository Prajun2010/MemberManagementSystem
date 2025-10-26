package src;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;


/**
 * GymGUI - Modern Swing Interface for Member Management System.
 * Stylish and polished with blue accents, rounded buttons, and flat layout.
 */
public class GymGUI extends JFrame {

    private GymManager manager;
    private JTable memberTable;
    private DefaultTableModel tableModel;

    private final Color PRIMARY = new Color(0x1976D2);
    private final Color HOVER = new Color(0x1565C0);
    private final Color LIGHT_BG = new Color(0xFAFAFA);
    private final Font FONT_TITLE = new Font("Segoe UI Semibold", Font.PLAIN, 16);
    private final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);

    public GymGUI(GymManager manager) {
        this.manager = manager;
        setTitle("🏋️‍♀️ Gym Member Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        initUI();
    }

    private void initUI() {
        // ===== Root Panel =====
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(LIGHT_BG);
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(root);

        // ===== Header =====
        JLabel title = new JLabel("Member Management Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 20));
        title.setForeground(PRIMARY);
        root.add(title, BorderLayout.NORTH);

        // ===== Toolbar =====
        JPanel toolbarPanel = new JPanel(new GridLayout(2, 5, 10, 10));
        toolbarPanel.setBackground(LIGHT_BG);
        toolbarPanel.setBorder(new EmptyBorder(10, 20, 10, 20));
        root.add(toolbarPanel, BorderLayout.SOUTH);

        String[] btnLabels = {
                "Load", "Save", "Add", "Edit", "Update Status", "Add Performance",
                "Delete", "Search", "Sort", "Refresh"
        };
        JButton[] buttons = new JButton[btnLabels.length];
        for (int i = 0; i < btnLabels.length; i++) {
            buttons[i] = createStyledButton(btnLabels[i]);
            toolbarPanel.add(buttons[i]);
        }

        // Assign button actions
        buttons[0].addActionListener(e -> handleLoad());
        buttons[1].addActionListener(e -> handleSave());
        buttons[2].addActionListener(e -> openAddMemberDialog());
        buttons[3].addActionListener(e -> openEditMemberDialog());
        buttons[4].addActionListener(e -> openUpdateStatusDialog());
        buttons[5].addActionListener(e -> openPerformanceDialog());
        buttons[6].addActionListener(e -> handleDelete());
        buttons[7].addActionListener(e -> openSearchDialog());
        buttons[8].addActionListener(e -> openSortDialog());
        buttons[9].addActionListener(e -> refreshTable());

        // ===== Table =====
        String[] columns = {"Type", "ID", "Full Name", "Join Date", "Monthly Fee", "Status", "Performance"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        memberTable = new JTable(tableModel);
        styleTable(memberTable);
        JScrollPane scroll = new JScrollPane(memberTable);
        scroll.getViewport().setBackground(Color.WHITE);
        root.add(scroll, BorderLayout.CENTER);

        // double-click to edit
        memberTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) openEditMemberDialog();
            }
        });

        refreshTable();
    }

    /** Stylish, uniform rounded button */
    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY);
        btn.setForeground(Color.WHITE);
        btn.setBackground(PRIMARY);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Rounded background
        btn.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                JButton b = (JButton) c;
                if (b.getModel().isPressed()) {
                    g2.setColor(HOVER.darker());
                } else if (b.getModel().isRollover()) {
                    g2.setColor(HOVER);
                } else {
                    g2.setColor(PRIMARY);
                }
                g2.fillRoundRect(0, 0, b.getWidth(), b.getHeight(), 20, 20);
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(b.getText());
                int textHeight = fm.getAscent();
                g2.drawString(b.getText(), (b.getWidth() - textWidth) / 2, (b.getHeight() + textHeight / 2) / 2);
                g2.dispose();
            }
        });

        btn.setPreferredSize(new Dimension(120, 36)); // uniform size
        btn.setBorder(BorderFactory.createEmptyBorder());
        btn.setContentAreaFilled(false);
        return btn;
    }

    
    /** Simple rounded border */
//    private static class RoundedBorder implements javax.swing.border.Border {
//        private int radius;
//        RoundedBorder(int r) { this.radius = r; }
//        public Insets getBorderInsets(Component c) { return new Insets(radius, radius, radius, radius); }
//        public boolean isBorderOpaque() { return false; }
//        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
//            g.setColor(new Color(180,180,180));
//            g.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
//        }
//    }

    /** Table styling */
    private void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(26);
        table.setGridColor(new Color(230, 230, 230));
        table.setSelectionBackground(new Color(0xBBDEFB));
        table.setSelectionForeground(Color.BLACK);
        table.setShowVerticalLines(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_TITLE);
        header.setBackground(PRIMARY);
        header.setForeground(Color.BLACK);
    }

    private void handleLoad() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            manager.loadFromFile(fc.getSelectedFile().getAbsolutePath());
            refreshTable();
            JOptionPane.showMessageDialog(this, "✅ Data loaded successfully.", "Load", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void handleSave() {
        JFileChooser fc = new JFileChooser();
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            manager.saveToFile(fc.getSelectedFile().getAbsolutePath());
            JOptionPane.showMessageDialog(this, "💾 Data saved successfully.", "Save", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void handleDelete() {
        int row = memberTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a member to delete.", "Delete", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String memberId = (String) tableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete member " + memberId + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && manager.deleteMember(memberId)) {
            JOptionPane.showMessageDialog(this, "🗑️ Member deleted successfully.", "Delete", JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        }
    }

    private void openAddMemberDialog() { new AddMemberDialog(this, manager).setVisible(true); refreshTable(); }
    private void openEditMemberDialog() { new EditMemberDialog(this, manager).setVisible(true); refreshTable(); }
    private void openUpdateStatusDialog() { new UpdateStatusDialog(this, manager).setVisible(true); refreshTable(); }
    private void openPerformanceDialog() { new PerformanceDialog(this, manager).setVisible(true); refreshTable(); }
    private void openSearchDialog() { new SearchSortDialog(this, manager, false).setVisible(true); refreshTable(); }
    private void openSortDialog() { new SearchSortDialog(this, manager, true).setVisible(true); refreshTable(); }

    private void refreshTable() {
        tableModel.setRowCount(0);
        Object[][] data = manager.getMemberTableData();
        for (Object[] row : data) tableModel.addRow(row);
    }
    
 // ================================
 // Inner Dialog Classes
 // ================================

 /** AddMemberDialog — allows creating a new Regular or Premium member */
 private static class AddMemberDialog extends JDialog {
     private JTextField tfId, tfName, tfFee;
     private JComboBox<String> cbType;
     private GymManager manager;

     public AddMemberDialog(Frame owner, GymManager manager) {
         super(owner, "Add New Member", true);
         this.manager = manager;
         setLayout(new BorderLayout(10,10));
         setSize(400,250);
         setLocationRelativeTo(owner);

         JPanel form = new JPanel(new GridLayout(4,2,8,8));
         form.setBorder(new EmptyBorder(10,10,10,10));

         form.add(new JLabel("Member Type:"));
         cbType = new JComboBox<>(new String[]{"Regular","Premium"});
         form.add(cbType);

         form.add(new JLabel("Member ID:"));
         tfId = new JTextField();
         form.add(tfId);

         form.add(new JLabel("Full Name:"));
         tfName = new JTextField();
         form.add(tfName);

         form.add(new JLabel("Trainer Fee (Premium only):"));
         tfFee = new JTextField();
         form.add(tfFee);

         add(form, BorderLayout.CENTER);

         JPanel btns = new JPanel();
         JButton add = new JButton("Add");
         JButton cancel = new JButton("Cancel");
         btns.add(add); btns.add(cancel);
         add(btns, BorderLayout.SOUTH);

         add.addActionListener(e -> {
             try {
                 String id = tfId.getText().trim();
                 String name = tfName.getText().trim();
                 String type = (String) cbType.getSelectedItem();
                 if (id.isEmpty() || name.isEmpty()) {
                     JOptionPane.showMessageDialog(this,"ID and Name are required.","Error",JOptionPane.ERROR_MESSAGE);
                     return;
                 }
                 if ("Regular".equalsIgnoreCase(type)) {
                     manager.addMember(new RegularMember(id, name, LocalDate.now()));
                 } else {
                     double fee = 0.0;
                     if (!tfFee.getText().trim().isEmpty()) fee = Double.parseDouble(tfFee.getText().trim());
                     manager.addMember(new PremiumMember(id, name, LocalDate.now(), fee));
                 }
                 JOptionPane.showMessageDialog(this,"Member added successfully.","Success",JOptionPane.INFORMATION_MESSAGE);
                 dispose();
             } catch (Exception ex) {
                 JOptionPane.showMessageDialog(this,"Invalid data input.","Error",JOptionPane.ERROR_MESSAGE);
             }
         });

         cancel.addActionListener(e -> dispose());
     }
 }
 
 

 /** EditMemberDialog — allows editing member name/type/fee */
 private static class EditMemberDialog extends JDialog {
     private JTextField tfName, tfFee, tfId;
     private JComboBox<String> cbType;
     private GymManager manager;

     public EditMemberDialog(Frame owner, GymManager manager) {
         super(owner, "Edit Member", true);
         this.manager = manager;
         setSize(400,250);
         setLocationRelativeTo(owner);
         setLayout(new BorderLayout(10,10));

         JPanel form = new JPanel(new GridLayout(4,2,8,8));
         form.setBorder(new EmptyBorder(10,10,10,10));

         form.add(new JLabel("Member ID:"));
         tfId = new JTextField();
         form.add(tfId);

         form.add(new JLabel("Full Name:"));
         tfName = new JTextField();
         form.add(tfName);

         form.add(new JLabel("Type:"));
         cbType = new JComboBox<>(new String[]{"Regular","Premium"});
         form.add(cbType);

         form.add(new JLabel("Trainer Fee (if Premium):"));
         tfFee = new JTextField();
         form.add(tfFee);

         add(form, BorderLayout.CENTER);

         JPanel btns = new JPanel();
         JButton save = new JButton("Save");
         JButton cancel = new JButton("Cancel");
         btns.add(save); btns.add(cancel);
         add(btns, BorderLayout.SOUTH);

         save.addActionListener(e -> {
             String id = tfId.getText().trim();
             Member m = manager.findMemberById(id);
             if (m == null) {
                 JOptionPane.showMessageDialog(this,"Member not found.","Error",JOptionPane.ERROR_MESSAGE);
                 return;
             }
             String newName = tfName.getText().trim();
             String type = (String) cbType.getSelectedItem();
             try {
                 if (!newName.isEmpty()) m.setFullName(newName);
                 if (type.equals("Premium") && m instanceof PremiumMember) {
                     double fee = Double.parseDouble(tfFee.getText().trim());
                     ((PremiumMember)m).setPersonalTrainerFee(fee);
                 }
                 JOptionPane.showMessageDialog(this,"Member updated successfully.","Success",JOptionPane.INFORMATION_MESSAGE);
                 dispose();
             } catch (NumberFormatException ex) {
                 JOptionPane.showMessageDialog(this,"Invalid trainer fee.","Error",JOptionPane.ERROR_MESSAGE);
             }
         });

         cancel.addActionListener(e -> dispose());
     }
 }

 /** UpdateStatusDialog — freeze or activate member */
 private static class UpdateStatusDialog extends JDialog {
     private JTextField tfId;
     private JComboBox<String> cbStatus;
     private GymManager manager;

     public UpdateStatusDialog(Frame owner, GymManager manager) {
         super(owner, "Update Member Status", true);
         this.manager = manager;
         setSize(350,160);
         setLocationRelativeTo(owner);
         setLayout(new BorderLayout(10,10));

         JPanel form = new JPanel(new GridLayout(2,2,8,8));
         form.setBorder(new EmptyBorder(10,10,10,10));
         form.add(new JLabel("Member ID:"));
         tfId = new JTextField();
         form.add(tfId);
         form.add(new JLabel("Status:"));
         cbStatus = new JComboBox<>(new String[]{"ACTIVE","FROZEN"});
         form.add(cbStatus);
         add(form, BorderLayout.CENTER);

         JPanel btns = new JPanel();
         JButton update = new JButton("Update");
         JButton cancel = new JButton("Cancel");
         btns.add(update); btns.add(cancel);
         add(btns, BorderLayout.SOUTH);

         update.addActionListener(e -> {
             String id = tfId.getText().trim();
             Member m = manager.findMemberById(id);
             if (m == null) {
                 JOptionPane.showMessageDialog(this,"Member not found.","Error",JOptionPane.ERROR_MESSAGE);
                 return;
             }
             m.setStatus(MembershipStatus.valueOf((String)cbStatus.getSelectedItem()));
             JOptionPane.showMessageDialog(this,"Status updated successfully.","Success",JOptionPane.INFORMATION_MESSAGE);
             dispose();
         });

         cancel.addActionListener(e -> dispose());
     }
 }

 /** PerformanceDialog — add monthly performance record */
 private static class PerformanceDialog extends JDialog {
     private JTextField tfId, tfMonth, tfYear;
     private JComboBox<String> cbAchieved;
     private GymManager manager;

     public PerformanceDialog(Frame owner, GymManager manager) {
         super(owner, "Add Performance Record", true);
         this.manager = manager;
         setSize(350,200);
         setLocationRelativeTo(owner);
         setLayout(new BorderLayout(10,10));

         JPanel form = new JPanel(new GridLayout(4,2,8,8));
         form.setBorder(new EmptyBorder(10,10,10,10));

         form.add(new JLabel("Member ID:"));
         tfId = new JTextField();
         form.add(tfId);

         form.add(new JLabel("Month (1-12):"));
         tfMonth = new JTextField();
         form.add(tfMonth);

         form.add(new JLabel("Year (e.g., 2025):"));
         tfYear = new JTextField();
         form.add(tfYear);

         form.add(new JLabel("Goal Achieved?"));
         cbAchieved = new JComboBox<>(new String[]{"true","false"});
         form.add(cbAchieved);

         add(form, BorderLayout.CENTER);

         JPanel btns = new JPanel();
         JButton add = new JButton("Add");
         JButton cancel = new JButton("Cancel");
         btns.add(add); btns.add(cancel);
         add(btns, BorderLayout.SOUTH);

         add.addActionListener(e -> {
             try {
                 String id = tfId.getText().trim();
                 Member m = manager.findMemberById(id);
                 if (m == null) throw new IllegalArgumentException("Member not found.");
                 int month = Integer.parseInt(tfMonth.getText().trim());
                 int year = Integer.parseInt(tfYear.getText().trim());
                 boolean achieved = Boolean.parseBoolean((String)cbAchieved.getSelectedItem());
                 m.addPerformanceRecord(new Performance(month, year, achieved));
                 JOptionPane.showMessageDialog(this,"Performance record added.","Success",JOptionPane.INFORMATION_MESSAGE);
                 dispose();
             } catch (Exception ex) {
                 JOptionPane.showMessageDialog(this,"Invalid data: " + ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
             }
         });

         cancel.addActionListener(e -> dispose());
     }
 }

 /** SearchSortDialog — handles search and sorting in one dialog */
 private static class SearchSortDialog extends JDialog {
     private GymManager manager;
     private boolean sortMode;

     public SearchSortDialog(Frame owner, GymManager manager, boolean sortMode) {
         super(owner, sortMode ? "Sort Members" : "Search Members", true);
         this.manager = manager;
         this.sortMode = sortMode;
         setSize(380,200);
         setLocationRelativeTo(owner);
         setLayout(new BorderLayout(10,10));

         if (sortMode) {
             JComboBox<String> cb = new JComboBox<>(new String[]{"By Name","By Join Date","By Monthly Fee"});
             JButton ok = new JButton("Apply");
             ok.addActionListener(e -> {
                 switch (cb.getSelectedIndex()) {
                     case 0 -> manager.sortMembersByName();
                     case 1 -> manager.sortMembersByJoinDate();
                     case 2 -> manager.sortMembersByFee();
                 }
                 JOptionPane.showMessageDialog(this,"Sorting applied.","Sort",JOptionPane.INFORMATION_MESSAGE);
                 dispose();
             });
             JPanel p = new JPanel(new GridLayout(2,1,5,5));
             p.add(cb);
             p.add(ok);
             add(p, BorderLayout.CENTER);
         } else {
             JTextField tfSearch = new JTextField();
             JButton search = new JButton("Search by ID");
             JPanel p = new JPanel(new GridLayout(2,1,5,5));
             p.setBorder(new EmptyBorder(10,10,10,10));
             p.add(new JLabel("Enter Member ID:"));
             p.add(tfSearch);
             add(p, BorderLayout.CENTER);
             add(search, BorderLayout.SOUTH);
             search.addActionListener(e -> {
                 Member m = manager.binarySearchById(tfSearch.getText().trim());
                 if (m == null) m = manager.linearSearchById(tfSearch.getText().trim());
                 if (m == null) JOptionPane.showMessageDialog(this,"Member not found.","Search",JOptionPane.INFORMATION_MESSAGE);
                 else JOptionPane.showMessageDialog(this,m.toString(),"Member Found",JOptionPane.INFORMATION_MESSAGE);
                 dispose();
             });
         }
     }
 }
 


}
