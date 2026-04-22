import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;

public class IssueReturnPanel extends JPanel {

    private JTextField txtIssueId, txtMemberId, txtBookId, txtIssueDate, txtReturnDate;
    private JComboBox<String> cmbStatus;
    private JTable table;
    private DefaultTableModel tableModel;

    public IssueReturnPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 248, 255));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initComponents();
        loadIssues();
    }

    private void initComponents() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(34, 57, 94), 1),
                "Issue / Return Book", 0, 0,
                new Font("Segoe UI", Font.BOLD, 13), new Color(34, 57, 94)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtIssueId   = createField(); txtIssueId.setEditable(false);
        txtMemberId  = createField();
        txtBookId    = createField();
        txtIssueDate = createField();
        txtIssueDate.setText(LocalDate.now().toString());
        txtReturnDate = createField();
        txtReturnDate.setText(LocalDate.now().plusDays(14).toString());

        cmbStatus = new JComboBox<>(new String[]{"Issued", "Returned"});
        cmbStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        String[] labels = {"Issue ID:", "Member ID:", "Book ID:", "Issue Date (YYYY-MM-DD):",
                           "Return Date (YYYY-MM-DD):", "Status:"};
        Component[] comps = {txtIssueId, txtMemberId, txtBookId, txtIssueDate, txtReturnDate, cmbStatus};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            formPanel.add(lbl, gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            formPanel.add(comps[i], gbc);
        }

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setBackground(Color.WHITE);
        JButton btnIssue  = createBtn("Issue Book",  new Color(34, 120, 60));
        JButton btnReturn = createBtn("Return Book", new Color(34, 57, 94));
        JButton btnDelete = createBtn("Delete",      new Color(180, 50, 50));
        JButton btnClear  = createBtn("Clear",       new Color(100, 100, 100));
        btnPanel.add(btnIssue); btnPanel.add(btnReturn);
        btnPanel.add(btnDelete); btnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = labels.length; gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 10, 10);
        formPanel.add(btnPanel, gbc);

        // Info label
        JLabel info = new JLabel("<html><small>💡 Enter Member ID and Book ID to issue.<br>Select a row to return.</small></html>");
        info.setForeground(Color.GRAY);
        info.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        gbc.gridy = labels.length + 1;
        formPanel.add(info, gbc);

        // Table
        String[] cols = {"Issue ID", "Member ID", "Member Name", "Book ID", "Book Title",
                         "Issue Date", "Return Date", "Status"};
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

        // Color rows by status
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel,
                    boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) {
                    String status = (String) tableModel.getValueAt(row, 7);
                    c.setBackground("Returned".equals(status)
                            ? new Color(220, 245, 225) : Color.WHITE);
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        JButton btnRefresh = createBtn("Refresh", new Color(80, 150, 80));
        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topRight.setBackground(new Color(245, 248, 255));
        topRight.add(btnRefresh);

        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBackground(new Color(245, 248, 255));
        tablePanel.add(topRight, BorderLayout.NORTH);
        tablePanel.add(scroll, BorderLayout.CENTER);

        add(formPanel, BorderLayout.WEST);
        add(tablePanel, BorderLayout.CENTER);

        // Actions
        btnIssue.addActionListener(e -> issueBook());
        btnReturn.addActionListener(e -> returnBook());
        btnDelete.addActionListener(e -> deleteIssue());
        btnClear.addActionListener(e -> clearFields());
        btnRefresh.addActionListener(e -> loadIssues());

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtIssueId.setText(tableModel.getValueAt(row, 0).toString());
                    txtMemberId.setText(tableModel.getValueAt(row, 1).toString());
                    txtBookId.setText(tableModel.getValueAt(row, 3).toString());
                    txtIssueDate.setText(tableModel.getValueAt(row, 5).toString());
                    txtReturnDate.setText(tableModel.getValueAt(row, 6).toString());
                    cmbStatus.setSelectedItem(tableModel.getValueAt(row, 7).toString());
                }
            }
        });
    }

    private void loadIssues() {
        tableModel.setRowCount(0);
        String sql = "SELECT i.issue_id, i.member_id, m.name, i.book_id, b.title, " +
                     "i.issue_date, i.return_date, i.status " +
                     "FROM issued_books i " +
                     "JOIN members m ON i.member_id = m.member_id " +
                     "JOIN books b ON i.book_id = b.book_id " +
                     "ORDER BY i.issue_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("issue_id"), rs.getInt("member_id"), rs.getString("name"),
                    rs.getInt("book_id"), rs.getString("title"),
                    rs.getString("issue_date"), rs.getString("return_date"), rs.getString("status")
                });
            }
        } catch (SQLException e) {
            JOptionPaneHelper.showError("Error loading issued books: " + e.getMessage());
        }
    }

    private void issueBook() {
        if (txtMemberId.getText().trim().isEmpty() || txtBookId.getText().trim().isEmpty()) {
            JOptionPaneHelper.showError("Member ID and Book ID are required."); return;
        }
        // Check book availability
        String checkSql = "SELECT quantity FROM books WHERE book_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(checkSql)) {
            ps.setInt(1, Integer.parseInt(txtBookId.getText().trim()));
            ResultSet rs = ps.executeQuery();
            if (!rs.next() || rs.getInt("quantity") <= 0) {
                JOptionPaneHelper.showError("Book not available or does not exist."); return;
            }
        } catch (SQLException | NumberFormatException e) {
            JOptionPaneHelper.showError("Error checking book: " + e.getMessage()); return;
        }

        // Insert issue record
        String sql = "INSERT INTO issued_books (member_id, book_id, issue_date, return_date, status) VALUES (?, ?, ?, ?, 'Issued')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtMemberId.getText().trim()));
            ps.setInt(2, Integer.parseInt(txtBookId.getText().trim()));
            ps.setString(3, txtIssueDate.getText().trim());
            ps.setString(4, txtReturnDate.getText().trim());
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPaneHelper.showError("Error issuing book: " + e.getMessage()); return;
        }

        // Decrease quantity
        String updateSql = "UPDATE books SET quantity = quantity - 1 WHERE book_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(updateSql)) {
            ps.setInt(1, Integer.parseInt(txtBookId.getText().trim()));
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPaneHelper.showError("Error updating quantity: " + e.getMessage());
        }

        JOptionPaneHelper.showInfo("Book issued successfully!");
        clearFields(); loadIssues();
    }

    private void returnBook() {
        if (txtIssueId.getText().trim().isEmpty()) {
            JOptionPaneHelper.showError("Select an issue record from the table."); return;
        }
        String sql = "UPDATE issued_books SET status='Returned' WHERE issue_id=?";
        int bookId = Integer.parseInt(txtBookId.getText().trim());
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtIssueId.getText().trim()));
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPaneHelper.showError("Error returning book: " + e.getMessage()); return;
        }
        // Increase quantity
        String updateSql = "UPDATE books SET quantity = quantity + 1 WHERE book_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(updateSql)) {
            ps.setInt(1, bookId);
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPaneHelper.showError("Error updating quantity: " + e.getMessage());
        }
        JOptionPaneHelper.showInfo("Book returned successfully!");
        clearFields(); loadIssues();
    }

    private void deleteIssue() {
        if (txtIssueId.getText().trim().isEmpty()) {
            JOptionPaneHelper.showError("Select a record to delete."); return;
        }
        if (!JOptionPaneHelper.showConfirm("Delete this issue record?")) return;
        String sql = "DELETE FROM issued_books WHERE issue_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtIssueId.getText().trim()));
            ps.executeUpdate();
            JOptionPaneHelper.showInfo("Record deleted!"); clearFields(); loadIssues();
        } catch (SQLException e) {
            JOptionPaneHelper.showError("Error deleting: " + e.getMessage());
        }
    }

    private void clearFields() {
        txtIssueId.setText(""); txtMemberId.setText(""); txtBookId.setText("");
        txtIssueDate.setText(LocalDate.now().toString());
        txtReturnDate.setText(LocalDate.now().plusDays(14).toString());
        cmbStatus.setSelectedIndex(0);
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
