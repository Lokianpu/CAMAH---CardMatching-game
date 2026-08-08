import javax.swing.*;

public class App {
    public static void main(String[] args) {
        // start the main menu
        SwingUtilities.invokeLater(() -> {
            new MainMenu();
        });
    }
}