import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {

        // Check DB connection (optional)
        DBConnection.getConnection();

        // Launch Login Window
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}