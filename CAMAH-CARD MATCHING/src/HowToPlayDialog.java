import javax.swing.*;
import java.awt.*;

public class HowToPlayDialog extends JDialog {
    private static final int DIALOG_WIDTH = 350;
    private static final int DIALOG_HEIGHT = 450;

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private int currentStep = 0;
    private final int TOTAL_STEPS = 4;
    public HowToPlayDialog(JFrame parent) {
        super(parent, "Instructions", true);
        setupDialog();
        createContent();
    }

    private void setupDialog() {
        setSize(DIALOG_WIDTH, DIALOG_HEIGHT);
        setLocationRelativeTo(getParent());
        setResizable(false);
        setLayout(new BorderLayout());
    }

    private void createContent() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Color.WHITE);

        contentPanel.add(createOverviewPanel(), "step0");
        contentPanel.add(createDifficultyPanel(), "step1");
        contentPanel.add(createGameplayPanel(), "step2");
        contentPanel.add(createScoringPanel(), "step3");

        add(contentPanel, BorderLayout.CENTER);
        add(createNavigationPanel(), BorderLayout.SOUTH);
    }

    private JPanel createBasePanel(String title, String content) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(33, 33, 33));

        JTextArea textArea = new JTextArea(content);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textArea.setForeground(new Color(66, 66, 66));
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setBackground(Color.WHITE);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(textArea, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createOverviewPanel() {
        return createBasePanel("Game Overview",
                "CAMAH is a memory matching game designed to test your cognitive retention.\n\n" +
                        "The objective is simple: reveal all matching pairs of cards on the grid in the " +
                        "fewest moves possible.\n\n" +
                        "All cards are briefly revealed at the start of the match to allow you to " +
                        "memorize their positions.");
    }

    private JPanel createDifficultyPanel() {
        String info = "Select a challenge level before starting:\n\n" +
                "• Easy: 2x3 Grid (6 cards)\n" +
                "• Medium: 3x4 Grid (12 cards)\n" +
                "• Hard: 4x5 Grid (20 cards)\n\n" +
                "The initial preview time decreases as the difficulty level increases.";
        return createBasePanel("Difficulty Levels", info);
    }

    private JPanel createGameplayPanel() {
        return createBasePanel("How to Play",
                "1. Click any two cards to flip them face-up.\n\n" +
                        "2. If the cards match, they remain visible.\n\n" +
                        "3. If they do not match, they will flip back over after a short delay.\n\n" +
                        "4. Continue until all pairs have been matched.");
    }

    private JPanel createScoringPanel() {
        return createBasePanel("Scoring & Saving",
                "Points are calculated based on difficulty:\n" +
                        "• Easy: Up to 30 points\n" +
                        "• Medium: Up to 60 points\n" +
                        "• Hard: Up to 100 points\n\n" +
                        "Every error reduces your final score by 2 points. " +
                        "Scores are saved automatically to your profile.");
    }

    private JPanel createNavigationPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));

        JButton prevButton = new JButton("Previous");
        JButton nextButton = new JButton("Next");
        JButton closeButton = new JButton("Close");

        styleButton(prevButton);
        styleButton(nextButton);
        styleButton(closeButton);

        prevButton.addActionListener(e -> {
            if (currentStep > 0) {
                currentStep--;
                cardLayout.show(contentPanel, "step" + currentStep);
            }
        });

        nextButton.addActionListener(e -> {
            if (currentStep < TOTAL_STEPS - 1) {
                currentStep++;
                cardLayout.show(contentPanel, "step" + currentStep);
            }
        });

        closeButton.addActionListener(e -> dispose());

        panel.add(prevButton);
        panel.add(nextButton);
        panel.add(Box.createRigidArea(new Dimension(10, 0)));
        panel.add(closeButton);

        return panel;
    }

    private void styleButton(JButton btn) {
        btn.setFocusPainted(false);
        btn.setBackground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    }
}