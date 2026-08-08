import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class GamePanel extends JFrame {
    private MainMenu mainMenu;
    private Account account;
    private AccountManager manager;
    private String difficulty;
    private MemoryGame game;

    private JLabel scoreLabel, errorsLabel;
    private ArrayList<JButton> cardButtons;
    private JButton card1, card2;
    private Timer hideTimer;
    private boolean canClick = false;
    private int score = 0;

    public GamePanel(MainMenu m, Account a, AccountManager am, String diff) {
        this.mainMenu = m;
        this.account = a;
        this.manager = am;
        this.difficulty = diff;

        setupGameLogic();
        setupUI();
    }

    // setup logic
    private void setupGameLogic() {
        int r = 2, c = 3; // Default: Easy (6 cards)

        if (difficulty.equals("Medium")) {
            r = 3; c = 4; // 12 cards
        } else if (difficulty.equals("Hard")) {
            r = 4; c = 5; // 20 cards
        }

        game = new MemoryGame(r, c, difficulty);
    }

    // ui
    private void setupUI() {
        setTitle("CAMAH Memory Match - " + difficulty);
        setSize(400, 700);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(202, 163, 138));

        // header
        JPanel topBar = new JPanel(new GridLayout(1, 2));
        scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        errorsLabel = new JLabel("Errors: 0", SwingConstants.CENTER);
        topBar.add(scoreLabel);
        topBar.add(errorsLabel);
        add(topBar, BorderLayout.NORTH);

        // center board
        JPanel boardContainer = new JPanel(new BorderLayout());
        boardContainer.setOpaque(false);
        boardContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel gridPanel = new JPanel(new GridLayout(game.getRows(), game.getColumns(), 10, 10));
        gridPanel.setOpaque(false);
        cardButtons = new ArrayList<>();

        for (int i = 0; i < game.getCards().size(); i++) {
            JButton btn = new JButton(game.getCardBackIcon());
            btn.setFocusPainted(false);
            int index = i;
            btn.addActionListener(e -> onCardClick(btn, index));
            cardButtons.add(btn);
            gridPanel.add(btn);
        }
        boardContainer.add(gridPanel, BorderLayout.CENTER);
        add(boardContainer, BorderLayout.CENTER);

        // nav bar
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        navPanel.setBackground(new Color(112, 45, 51));
        JButton btnHome = new JButton("Go Back Home");
        btnHome.setForeground(Color.WHITE);
        btnHome.setBackground(new Color(40, 58, 99));
        btnHome.addActionListener(e -> returnToMenu());
        navPanel.add(btnHome);
        add(navPanel, BorderLayout.SOUTH);

        hideTimer = new Timer(1000, e -> hideSelection());
        hideTimer.setRepeats(false);

        setVisible(true);
        previewCards();
    }

    // Game Logic
    private void previewCards() {
        for (int i = 0; i < cardButtons.size(); i++) {
            cardButtons.get(i).setIcon(game.getCards().get(i).getIcon());
        }
        Timer t = new Timer(3000, e -> {
            for (JButton b : cardButtons) b.setIcon(game.getCardBackIcon());
            canClick = true;
        });
        t.setRepeats(false);
        t.start();
    }

    private void onCardClick(JButton btn, int idx) {
        if (!canClick || btn == card1 || game.getCards().get(idx).isMatched()) return;
        btn.setIcon(game.getCards().get(idx).getIcon());
        if (card1 == null) {
            card1 = btn;
        } else {
            card2 = btn;
            canClick = false;
            processTurn(idx);
        }
    }

    private void processTurn(int idx2) {
        int idx1 = cardButtons.indexOf(card1);
        if (game.checkMatch(idx1, idx2)) {
            score += 10;
            scoreLabel.setText("Score: " + score);
            card1 = null; card2 = null; canClick = true;
            if (game.isGameComplete()) handleWinState();
        } else {
            errorsLabel.setText("Errors: " + game.getErrorCount());
            hideTimer.start();
        }
    }

    private void hideSelection() {
        card1.setIcon(game.getCardBackIcon());
        card2.setIcon(game.getCardBackIcon());
        card1 = null; card2 = null; canClick = true;
    }


    private void handleWinState() {
        // Calculate total pairs based on the current game grid
        int totalPairs = (game.getRows() * game.getColumns()) / 2;
        int basePointsPerMatch = 10;

        // Potential Max Score
        int maxPossibleScore = totalPairs * basePointsPerMatch;

        // Calculate final score: Max Score minus error penalties
        // Penalty: 2 points per error, but score cannot go below 0
        int finalScore = Math.max(0, maxPossibleScore - (game.getErrorCount() * 2));

        account.updateBestScore(finalScore, difficulty);
        manager.saveAccounts();

        String msg = String.format("Congratulations!\nDifficulty: %s\nFinal Score: %d\nErrors: %d\n\nWhat would you like to...",
                difficulty, finalScore, game.getErrorCount());
        Object[] options = {"Try Again", "Go Back Home"};

        int choice = JOptionPane.showOptionDialog(this, msg, "Match Complete!",
                JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, options, options[0]);

        if (choice == JOptionPane.YES_OPTION) {
            restartGame();
        } else {
            returnToMenu();
        }
    }

    private void restartGame() {
        score = 0;
        scoreLabel.setText("Score: 0");
        errorsLabel.setText("Errors: 0");
        game.reset();
        for (JButton b : cardButtons) {
            b.setIcon(game.getCardBackIcon());
            b.setEnabled(true);
        }
        canClick = false;
        previewCards();
    }

    private void returnToMenu() {
        dispose();
        mainMenu.returnToMainMenu();
    }
}