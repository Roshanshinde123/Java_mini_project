import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class BookPanel extends JPanel {

    private JTextField txtBookId, txtTitle, txtAuthor, txtGenre, txtQuantity, txtSearch;
    private JTable table;
    private DefaultTableModel tableModel;

    public BookPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 248, 255));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initComponents();
        loadBooks();
    }

    private void initComponents() {
        // ---- Form Panel ----
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(34, 57, 94), 1),
                "Book Details", 0, 0,
                new Font("Segoe UI", Font.BOLD, 13), new Color(34, 57, 94)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtBookId  = createField();
        txtTitle   = createField();
        txtAuthor  = createField();
        txtGenre   = createField();
        txtQuantity = createField();

        String[] labels = {"Book ID:", "Title:", "Author:", "Genre:", "Quantity:"};
        JTextField[] fields = {txtBookId, txtTitle, txtAuthor, txtGenre, txtQuantity};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            formPanel.add(lbl, gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            formPanel.add(fields[i], gbc);
        }

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setBackground(Color.WHITE);

        JButton btnAdd    = createBtn("Add",    new Color(34, 120, 60));
        JButton btnUpdate = createBtn("Update", new Color(34, 57, 94));
        JButton btnDelete = createBtn("Delete", new Color(180, 50, 50));
        JButton btnClear  = createBtn("Clear",  new Color(100, 100, 100));

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = labels.length; gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 10, 10);
        formPanel.add(btnPanel, gbc);

        // ---- Search Panel ----
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(new Color(245, 248, 255));
        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch = new JTextField(20);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JButton btnSearch = createBtn("Search", new Color(34, 57, 94));
        JButton btnRefresh = createBtn("Refresh", new Color(80, 150, 80));

        searchPanel.add(lblSearch);
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        // ---- Table ----
        String[] cols = {"Book ID", "Title", "Author", "Genre", "Quantity"};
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
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 210, 230)));

        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBackground(new Color(245, 248, 255));
        tablePanel.add(searchPanel, BorderLayout.NORTH);
        tablePanel.add(scroll, BorderLayout.CENTER);

        add(formPanel, BorderLayout.WEST);
        add(tablePanel, BorderLayout.CENTER);

        // ---- Listeners ----
        btnAdd.addActionListener(e -> addBook());
        btnUpdate.addActionListener(e -> updateBook());
        btnDelete.addActionListener(e -> deleteBook());
        btnClear.addActionListener(e -> clearFields());
        btnSearch.addActionListener(e -> searchBooks());
        btnRefresh.addActionListener(e -> loadBooks());

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtBookId.setText(tableModel.getValueAt(row, 0).toString());
                    txtTitle.setText(tableModel.getValueAt(row, 1).toString());
                    txtAuthor.setText(tableModel.getValueAt(row, 2).toString());
                    txtGenre.setText(tableModel.getValueAt(row, 3).toString());
                    txtQuantity.setText(tableModel.getValueAt(row, 4).toString());
                    txtBookId.setEditable(false);
                }
            }
        });
    }

    private void loadBooks() {
        tableModel.setRowCount(0);
        String sql = "SELECT * FROM books ORDER BY book_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("book_id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("genre"),
                    rs.getInt("quantity")
                });
            }
        } catch (SQLException e) {
            JOptionPaneHelper.showError("Error loading books: " + e.getMessage());
        }
    }

    private void addBook() {
        if (!validateFields()) return;
        String sql = "INSERT INTO books (title, author, genre, quantity) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtTitle.getText().trim());
            ps.setString(2, txtAuthor.getText().trim());
            ps.setString(3, txtGenre.getText().trim());
            ps.setInt(4, Integer.parseInt(txtQuantity.getText().trim()));
            ps.executeUpdate();
            JOptionPaneHelper.showInfo("Book added successfully!");
            clearFields();
            loadBooks();
        } catch (SQLException e) {
            JOptionPaneHelper.showError("Error adding book: " + e.getMessage());
        }
    }

    private void updateBook() {
        if (txtBookId.getText().trim().isEmpty()) {
            JOptionPaneHelper.showError("Select a book from the table to update.");
            return;
        }
        if (!validateFields()) return;
        String sql = "UPDATE books SET title=?, author=?, genre=?, quantity=? WHERE book_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtTitle.getText().trim());
            ps.setString(2, txtAuthor.getText().trim());
            ps.setString(3, txtGenre.getText().trim());
            ps.setInt(4, Integer.parseInt(txtQuantity.getText().trim()));
            ps.setInt(5, Integer.parseInt(txtBookId.getText().trim()));
            ps.executeUpdate();
            JOptionPaneHelper.showInfo("Book updated successfully!");
            clearFields();
            loadBooks();
        } catch (SQLException e) {
            JOptionPaneHelper.showError("Error updating book: " + e.getMessage());
        }
    }

    private void deleteBook() {
        if (txtBookId.getText().trim().isEmpty()) {
            JOptionPaneHelper.showError("Select a book from the table to delete.");
            return;
        }
        if (!JOptionPaneHelper.showConfirm("Are you sure you want to delete this book?")) return;
        String sql = "DELETE FROM books WHERE book_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtBookId.getText().trim()));
            ps.executeUpdate();
            JOptionPaneHelper.showInfo("Book deleted successfully!");
            clearFields();
            loadBooks();
        } catch (SQLException e) {
            JOptionPaneHelper.showError("Error deleting book: " + e.getMessage());
        }
    }

    private void searchBooks() {
        String keyword = "%" + txtSearch.getText().trim() + "%";
        String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ? OR genre LIKE ?";
        tableModel.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, keyword);
            ps.setString(2, keyword);
            ps.setString(3, keyword);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("book_id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("genre"),
                    rs.getInt("quantity")
                });
            }
        } catch (SQLException e) {
            JOptionPaneHelper.showError("Error searching: " + e.getMessage());
        }
    }

    private boolean validateFields() {
        if (txtTitle.getText().trim().isEmpty() || txtAuthor.getText().trim().isEmpty()
                || txtQuantity.getText().trim().isEmpty()) {
            JOptionPaneHelper.showError("Title, Author, and Quantity are required.");
            return false;
        }
        try { Integer.parseInt(txtQuantity.getText().trim()); }
        catch (NumberFormatException e) {
            JOptionPaneHelper.showError("Quantity must be a number.");
            return false;
        }
        return true;
    }

    private void clearFields() {
        txtBookId.setText(""); txtBookId.setEditable(true);
        txtTitle.setText(""); txtAuthor.setText("");
        txtGenre.setText(""); txtQuantity.setText("");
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
