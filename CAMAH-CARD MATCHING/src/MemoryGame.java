import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;

public class MemoryGame {
    private int rows, columns, errorCount;
    private ArrayList<Card> cards;
    private ImageIcon cardBackIcon;

    public MemoryGame(int rows, int columns, String difficulty) {
        this.rows = rows;
        this.columns = columns;
        this.errorCount = 0;
        setupCards();
        shuffleCards();
        loadImages(difficulty); // Pass difficulty to handle scaling
    }

    // Setup Cards
    // Creates pairs based on the grid size.
    private void setupCards() {
        cards = new ArrayList<>();
        int totalPairs = (rows * columns) / 2;
        for (int i = 1; i <= totalPairs; i++) {
            String name = String.valueOf(i);
            cards.add(new Card(name));
            cards.add(new Card(name));
        }
    }

    // Load Images
    // loads images from the /img/ folder
    private void loadImages(String difficulty) {
        int w, h;
        switch (difficulty) {
            case "Easy":   w = 120; h = 280; break; // Larger cards for fewer items
            case "Medium": w = 90;  h = 185; break; // Standard size
            case "Hard":   w = 70;  h = 150; break; // Smaller cards for more items
            default:       w = 85;  h = 130;
        }

        cardBackIcon = loadImageIcon("/img/back.jpg", w, h);

        for (Card card : cards) {
            card.setBackIcon(cardBackIcon);
            card.setIcon(loadImageIcon("/img/" + card.getName() + ".jpg", w, h));
        }
    }

    private ImageIcon loadImageIcon(String path, int width, int height) {
        try {
            java.net.URL imgUrl = getClass().getResource(path);
            if (imgUrl != null) {
                Image img = new ImageIcon(imgUrl).getImage();
                return new ImageIcon(img.getScaledInstance(width, height, Image.SCALE_SMOOTH));
            }
        } catch (Exception e) {
            System.err.println("Could not load image: " + path);
        }
        return new ImageIcon();
    }

    public void shuffleCards() { Collections.shuffle(cards); }

    public boolean checkMatch(int idx1, int idx2) {
        if (cards.get(idx1).getName().equals(cards.get(idx2).getName())) {
            cards.get(idx1).setMatched(true);
            cards.get(idx2).setMatched(true);
            return true;
        }
        errorCount++;
        return false;
    }

    public boolean isGameComplete() {
        return cards.stream().allMatch(Card::isMatched);
    }

    public void reset() {
        errorCount = 0;
        cards.forEach(c -> c.setMatched(false));
        shuffleCards();
    }

    public int getRows() { return rows; }
    public int getColumns() { return columns; }
    public ArrayList<Card> getCards() { return cards; }
    public ImageIcon getCardBackIcon() { return cardBackIcon; }
    public int getErrorCount() { return errorCount; }

    public static class Card {
        private String name;
        private ImageIcon icon, backIcon;
        private boolean matched = false;

        public Card(String name) { this.name = name; }
        public String getName() { return name; }
        public ImageIcon getIcon() { return icon; }
        public void setIcon(ImageIcon i) { this.icon = i; }
        public ImageIcon getBackIcon() { return backIcon; }
        public void setBackIcon(ImageIcon i) { this.backIcon = i; }
        public boolean isMatched() { return matched; }
        public void setMatched(boolean m) { this.matched = m; }
    }
}