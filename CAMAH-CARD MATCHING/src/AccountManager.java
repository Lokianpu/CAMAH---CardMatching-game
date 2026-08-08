import java.io.*;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

public class AccountManager {
    private static final String SAVE_FILE = "accounts.dat";
    private LinkedList<Account> accounts;

    public AccountManager() {
        accounts = new LinkedList<>();
        loadAccounts();
    }
    // create
    public Account createAccount(String username) {
        if (searchAccount(username) != null) return null;
        Account newAccount = new Account(username);
        accounts.add(newAccount);
        saveAccounts();
        return newAccount;
    }

    // search
    public Account loadAccount(String username) {
        return searchAccount(username);
    }

    private Account searchAccount(String username) {
        for (Account acc : accounts) {
            if (acc.getUsername().equalsIgnoreCase(username)) return acc;
        }
        return null;
    }

    // delete
    public boolean deleteAccount(String username) {
        boolean removed = accounts.removeIf(acc -> acc.getUsername().equalsIgnoreCase(username));
        if (removed) saveAccounts();
        return removed;
    }

    // leaderboard
    public List<Account> getAllAccounts() {
        return new LinkedList<>(accounts);
    }

    public List<Account> getLeaderboard(String difficulty) {
        return accounts.stream()
                .sorted((a1, a2) -> Integer.compare(getScore(a2, difficulty), getScore(a1, difficulty)))
                .collect(Collectors.toCollection(LinkedList::new));
    }

    private int getScore(Account acc, String diff) {
        return switch (diff) {
            case "Easy" -> acc.getBestScoreEasy();
            case "Medium" -> acc.getBestScoreMedium();
            case "Hard" -> acc.getBestScoreHard();
            default -> 0;
        };
    }

    public void saveAccounts() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            oos.writeObject(accounts);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private void loadAccounts() {
        File file = new File(SAVE_FILE);
        if (!file.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object data = ois.readObject();
            if (data instanceof LinkedList) accounts = (LinkedList<Account>) data;
        } catch (Exception e) {
            accounts = new LinkedList<>();
        }
    }
}