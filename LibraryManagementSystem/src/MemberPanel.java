import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class MemberPanel extends JPanel {

    private JTextField txtMemberId, txtName, txtEmail, txtPhone, txtSearch;
    private JTable table;
    private DefaultTableModel tableModel;

    public MemberPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 248, 255));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initComponents();
        loadMembers();
    }

    private void initComponents() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(34, 57, 94), 1),
                "Member Details", 0, 0,
                new Font("Segoe UI", Font.BOLD, 13), new Color(34, 57, 94)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMemberId = createField();
        txtName     = createField();
        txtEmail    = createField();
        txtPhone    = createField();

        String[] labels = {"Member ID:", "Name:", "Email:", "Phone:"};
        JTextField[] fields = {txtMemberId, txtName, txtEmail, txtPhone};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            formPanel.add(lbl, gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            formPanel.add(fields[i], gbc);
        }

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setBackground(Color.WHITE);
        JButton btnAdd    = createBtn("Add",    new Color(34, 120, 60));
        JButton btnUpdate = createBtn("Update", new Color(34, 57, 94));
        JButton btnDelete = createBtn("Delete", new Color(180, 50, 50));
        JButton btnClear  = createBtn("Clear",  new Color(100, 100, 100));
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete); btnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = labels.length; gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 10, 10);
        formPanel.add(btnPanel, gbc);

        // Search
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(new Color(245, 248, 255));
        txtSearch = new JTextField(20);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JButton btnSearch  = createBtn("Search",  new Color(34, 57, 94));
        JButton btnRefresh = createBtn("Refresh", new Color(80, 150, 80));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        // Table
        String[] cols = {"Member ID", "Name", "Email", "Phone"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(34, 57, 94));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(200, 215, 245));
        table.setGridColor(new Color(220, 225, 240));

        JScrollPane scroll = new JScrollPane(table);

        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBackground(new Color(245, 248, 255));
        tablePanel.add(searchPanel, BorderLayout.NORTH);
        tablePanel.add(scroll, BorderLayout.CENTER);

        add(formPanel, BorderLayout.WEST);
        add(tablePanel, BorderLayout.CENTER);

        // Actions
        btnAdd.addActionListener(e -> addMember());
        btnUpdate.addActionListener(e -> updateMember());
        btnDelete.addActionListener(e -> deleteMember());
        btnClear.addActionListener(e -> clearFields());
        btnSearch.addActionListener(e -> searchMembers());
        btnRefresh.addActionListener(e -> loadMembers());

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtMemberId.setText(tableModel.getValueAt(row, 0).toString());
                    txtName.setText(tableModel.getValueAt(row, 1).toString());
                    txtEmail.setText(tableModel.getValueAt(row, 2).toString());
                    txtPhone.setText(tableModel.getValueAt(row, 3).toString());
                    txtMemberId.setEditable(false);
                }
            }
        });
    }

    private void loadMembers() {
        tableModel.setRowCount(0);
        String sql = "SELECT * FROM members ORDER BY member_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("member_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone")
                });
            }
        } catch (SQLException e) {
            JOptionPaneHelper.showError("Error loading members: " + e.getMessage());
        }
    }

    private void addMember() {
        if (txtName.getText().trim().isEmpty()) {
            JOptionPaneHelper.showError("Name is required."); return;
        }
        String sql = "INSERT INTO members (name, email, phone) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtEmail.getText().trim());
            ps.setString(3, txtPhone.getText().trim());
            ps.executeUpdate();
            JOptionPaneHelper.showInfo("Member added successfully!");
            clearFields(); loadMembers();
        } catch (SQLException e) {
            JOptionPaneHelper.showError("Error adding member: " + e.getMessage());
        }
    }

    private void updateMember() {
        if (txtMemberId.getText().trim().isEmpty()) {
            JOptionPaneHelper.showError("Select a member from the table."); return;
        }
        String sql = "UPDATE members SET name=?, email=?, phone=? WHERE member_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtEmail.getText().trim());
            ps.setString(3, txtPhone.getText().trim());
            ps.setInt(4, Integer.parseInt(txtMemberId.getText().trim()));
            ps.executeUpdate();
            JOptionPaneHelper.showInfo("Member updated successfully!");
            clearFields(); loadMembers();
        } catch (SQLException e) {
            JOptionPaneHelper.showError("Error updating member: " + e.getMessage());
        }
    }

    private void deleteMember() {
        if (txtMemberId.getText().trim().isEmpty()) {
            JOptionPaneHelper.showError("Select a member from the table."); return;
        }
        if (!JOptionPaneHelper.showConfirm("Delete this member?")) return;
        String sql = "DELETE FROM members WHERE member_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtMemberId.getText().trim()));
            ps.executeUpdate();
            JOptionPaneHelper.showInfo("Member deleted!");
            clearFields(); loadMembers();
        } catch (SQLException e) {
            JOptionPaneHelper.showError("Error deleting member: " + e.getMessage());
        }
    }

    private void searchMembers() {
        String kw = "%" + txtSearch.getText().trim() + "%";
        String sql = "SELECT * FROM members WHERE name LIKE ? OR email LIKE ? OR phone LIKE ?";
        tableModel.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, kw); ps.setString(2, kw); ps.setString(3, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("member_id"), rs.getString("name"),
                    rs.getString("email"), rs.getString("phone")
                });
            }
        } catch (SQLException e) {
            JOptionPaneHelper.showError("Error searching: " + e.getMessage());
        }
    }

    private void clearFields() {
        txtMemberId.setText(""); txtMemberId.setEditable(true);
        txtName.setText(""); txtEmail.setText(""); txtPhone.setText("");
    }

    private JTextField createField() {
        JTextField tf = new JTextField(16);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 195, 220)),
                BorderFactory.createEmptyBorder(4, 7, 4, 7)));
        return tf;
    }

    private JButton createBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
