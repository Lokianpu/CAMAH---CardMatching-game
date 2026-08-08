import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class MainMenu extends JFrame {
    private static final int MOBILE_WIDTH = 376;
    private static final int MOBILE_HEIGHT = 667;

    private AccountManager accountManager;
    private Account currentAccount;
    private JButton startGameBtn;

    public MainMenu() {
        accountManager = new AccountManager();

        setupFrame();
        showMainMenu();
    }

    private void setupFrame() {
        setTitle("CAMAH - Memory Match Game");
        setSize(MOBILE_WIDTH, MOBILE_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        // Add exit button to top-right
        JPanel botPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton quitButton = new JButton("Quit");
        quitButton.addActionListener(e -> System.exit(0));
        botPanel.add(quitButton);
        add(botPanel, BorderLayout.SOUTH);
    }

    private void showMainMenu() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(202, 163, 138, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 40, 10, 40);

        // Game title
        JLabel titleLabel = new JLabel("CAMAH");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 48));
        titleLabel.setForeground(new Color(68, 97, 41));
        titleLabel.setHorizontalAlignment(JLabel.CENTER);

        // Welcome message if logged in
        JLabel welcomeLabel = new JLabel();
        if (currentAccount != null) {
            welcomeLabel.setText("Welcome, " + currentAccount.getUsername() + "!");
            welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            welcomeLabel.setForeground(new Color(217, 100, 19));
            welcomeLabel.setHorizontalAlignment(JLabel.CENTER);
        }

        // buttons
        JButton createAccountBtn = createStyledButton("Create Account", new Color(40, 58, 99));
        JButton leaderboardBtn = createStyledButton("Leaderboard", new Color(145, 72, 32));
        startGameBtn = createStyledButton("Start Game", new Color(84, 94, 42));
        JButton loadGameBtn = createStyledButton("Load Game", new Color(121, 124, 131));
        JButton howToPlayBtn = createStyledButton("How to Play", new Color(96, 52, 88));
        JButton logoutBtn = createStyledButton("Logout", new Color(45, 81, 87));

        // action listeners
        createAccountBtn.addActionListener(e -> showCreateAccount());
        leaderboardBtn.addActionListener(e -> showLeaderboard());
        startGameBtn.addActionListener(e -> startGame());
        loadGameBtn.addActionListener(e -> showLoadGame());
        howToPlayBtn.addActionListener(e -> showHowToPlay());
        logoutBtn.addActionListener(e -> logout());

        // Add components
        gbc.insets = new Insets(20, 40, 10, 40);
        mainPanel.add(titleLabel, gbc);

        if (currentAccount != null) {
            gbc.insets = new Insets(0, 40, 20, 40);
            mainPanel.add(welcomeLabel, gbc);
        }

        gbc.insets = new Insets(5, 40, 5, 40);
        mainPanel.add(createAccountBtn, gbc);
        mainPanel.add(leaderboardBtn, gbc);

        startGameBtn.setEnabled(currentAccount != null);
        mainPanel.add(startGameBtn, gbc);
        mainPanel.add(loadGameBtn, gbc);
        mainPanel.add(howToPlayBtn, gbc);

        if (currentAccount != null) {
            mainPanel.add(logoutBtn, gbc);
        }

        add(mainPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(250, 50));
        return button;
    }

    private void showCreateAccount() {
        JDialog dialog = createDialog("Create Account", 300, 200);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField usernameField = new JTextField(15);
        JButton createBtn = new JButton("Create");
        JButton cancelBtn = new JButton("Cancel");

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(createBtn);
        buttonPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        createBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter a username!");
                return;
            }

            Account account = accountManager.createAccount(username);
            if (account != null) {
                currentAccount = account;
                JOptionPane.showMessageDialog(dialog, "Account created successfully!");
                dialog.dispose();
                refreshMainMenu();
            } else {
                JOptionPane.showMessageDialog(dialog, "Username already exists!");
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showLeaderboard() {
        JDialog dialog = createDialog("Leaderboard", 350, 500);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Difficulty selector
        JComboBox<String> difficultyBox = new JComboBox<>(new String[]{"Easy", "Medium", "Hard"});
        difficultyBox.setFont(new Font("Arial", Font.PLAIN, 14));

        // Leaderboard display
        JTextArea leaderboardArea = new JTextArea();
        leaderboardArea.setEditable(false);
        leaderboardArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(leaderboardArea);

        difficultyBox.addActionListener(e -> {
            String difficulty = (String) difficultyBox.getSelectedItem();
            updateLeaderboard(leaderboardArea, difficulty);
        });

        updateLeaderboard(leaderboardArea, "Easy");

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Select Difficulty: "));
        topPanel.add(difficultyBox);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.add(closeBtn);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH); // Add the new bottom panel

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private void updateLeaderboard(JTextArea area, String difficulty) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-20s %s\n", "Username", "Best Score"));
        sb.append("------------------------\n");

        List<Account> sortedAccounts = accountManager.getLeaderboard(difficulty);
        for (Account acc : sortedAccounts) {
            int score = 0;
            switch (difficulty) {
                case "Easy": score = acc.getBestScoreEasy(); break;
                case "Medium": score = acc.getBestScoreMedium(); break;
                case "Hard": score = acc.getBestScoreHard(); break;
            }
            sb.append(String.format("%-20s %d\n", acc.getUsername(), score));
        }

        area.setText(sb.toString());
    }

    private void showLoadGame() {
        JDialog dialog = createDialog("Load Game", 350, 400);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Search bar
        JTextField searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(200, 30));

        // User list
        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (Account acc : accountManager.getAllAccounts()) {
            listModel.addElement(acc.getUsername());
        }

        JList<String> userList = new JList<>(listModel);
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(userList);

        // Search functionality
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String search = searchField.getText().toLowerCase();
                listModel.clear();
                for (Account acc : accountManager.getAllAccounts()) {
                    if (acc.getUsername().toLowerCase().contains(search)) {
                        listModel.addElement(acc.getUsername());
                    }
                }
            }
        });

        JButton loadBtn = new JButton("Load Game");
        JButton deleteBtn = new JButton("Delete Game");
        JButton closeBtn = new JButton("Close");

        loadBtn.addActionListener(e -> {
            String selected = userList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(dialog, "Please select a user name!");
                return;
            }

            currentAccount = accountManager.loadAccount(selected);
            dialog.dispose();
            refreshMainMenu();
        });

        closeBtn.addActionListener(e -> dialog.dispose());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(new JLabel("Search: "), BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(loadBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(closeBtn);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        deleteBtn.addActionListener(e -> {
            String selected = userList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(dialog, "Please select a user to delete!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(dialog,
                    "Are you sure you want to delete " + selected + "?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                accountManager.deleteAccount(selected);

                // If the deleted account was the one currently logged in, log them out
                if (currentAccount != null && currentAccount.getUsername().equals(selected)) {
                    currentAccount = null;
                }

                // Refresh the list in the dialog
                listModel.removeElement(selected);
                refreshMainMenu(); // Update the main UI background
                JOptionPane.showMessageDialog(dialog, "Account deleted.");
            }
        });

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private void showHowToPlay() {
        HowToPlayDialog howToPlayDialog = new HowToPlayDialog(this);
        howToPlayDialog.setVisible(true);
    }

    private void startGame() {
        if (currentAccount == null) {
            JOptionPane.showMessageDialog(this, "Please create or load an account first!");
            return;
        }

        // Show difficulty selection
        String[] difficulties = {"Easy", "Medium", "Hard"};
        String difficulty = (String) JOptionPane.showInputDialog(this,
                "Select Difficulty:", "Difficulty",
                JOptionPane.QUESTION_MESSAGE, null,
                difficulties, difficulties[0]);

        if (difficulty != null) {
            // Hide main menu
            setVisible(false);
            GamePanel gamePanel = new GamePanel(this, currentAccount, accountManager, difficulty);
            gamePanel.setVisible(true);
        }
    }

    private void logout() {
        currentAccount = null;
        refreshMainMenu();
        JOptionPane.showMessageDialog(this, "You have been logged out successfully!");
    }

    private JDialog createDialog(String title, int width, int height) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(width, height);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        return dialog;
    }

    private void refreshMainMenu() {
        getContentPane().removeAll();
        setupFrame();
        showMainMenu();
        revalidate();
        repaint();
    }

    // Method to return to main menu from game
    public void returnToMainMenu() {
        setVisible(true);
        refreshMainMenu();
    }
}