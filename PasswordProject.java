import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.security.SecureRandom;

// ─────────────────────────────────────────────
//  CLASS 1: Password
//  Stores password value, score, and label
// ─────────────────────────────────────────────
class Password {

    private String value;
    private int score;
    private String label;

    public Password(String value) {
        this.value = value;
        this.score = 0;
        this.label = "Not Checked";
    }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public int getScore() { return score; }
    public String getLabel() { return label; }

    public void setScore(int score) {
        this.score = score;
        if (score >= 80)      this.label = "Strong";
        else if (score >= 50) this.label = "Medium";
        else                  this.label = "Weak";
    }

    @Override
    public String toString() {
        return "Password: " + value + " | Score: " + score + "/100 | Strength: " + label;
    }
}

// ─────────────────────────────────────────────
//  CLASS 2: PasswordChecker
//  Evaluates strength and gives feedback
// ─────────────────────────────────────────────
class PasswordChecker {

    private static final List<String> COMMON_PASSWORDS = Arrays.asList(
        "password", "123456", "password123", "admin", "letmein",
        "qwerty", "abc123", "111111", "monkey", "welcome"
    );

    public void evaluate(Password password) {
        String val = password.getValue();
        int score = 0;

        if (COMMON_PASSWORDS.contains(val.toLowerCase())) {
            password.setScore(0);
            System.out.println("[!] This is a very common password. Score: 0/100 | Strength: Weak");
            return;
        }

        if (val.length() >= 8)  score += 20;
        if (val.length() >= 12) score += 10;
        if (val.matches(".*[A-Z].*")) score += 20;
        if (val.matches(".*[a-z].*")) score += 20;
        if (val.matches(".*[0-9].*")) score += 20;
        if (val.matches(".*[!@#$%^&*()_+\\-=\\[\\]{}|;':\",./<>?].*")) score += 20;
        if (hasExcessiveRepetition(val)) score -= 15;

        score = Math.max(0, Math.min(100, score));
        password.setScore(score);
    }

    private boolean hasExcessiveRepetition(String val) {
        for (char c : val.toCharArray()) {
            long count = val.chars().filter(ch -> ch == c).count();
            if ((double) count / val.length() > 0.4) return true;
        }
        return false;
    }

    public void printFeedback(Password password) {
        String val = password.getValue();
        System.out.println("\n--- Feedback ---");
        if (val.length() < 8)                        System.out.println("  [x] Too short — use at least 8 characters");
        if (!val.matches(".*[A-Z].*"))               System.out.println("  [x] Add at least one uppercase letter (A-Z)");
        if (!val.matches(".*[a-z].*"))               System.out.println("  [x] Add at least one lowercase letter (a-z)");
        if (!val.matches(".*[0-9].*"))               System.out.println("  [x] Add at least one digit (0-9)");
        if (!val.matches(".*[!@#$%^&*()_+\\-=\\[\\]{}|;':\",./<>?].*"))
                                                     System.out.println("  [x] Add at least one special character (!@#$ etc.)");
        if (val.length() >= 8 && val.length() < 12) System.out.println("  [~] Consider using 12+ characters for extra strength");
        if (password.getScore() >= 80)               System.out.println("  [✓] Great password! No major issues found.");
        System.out.println("----------------\n");
    }
}

// ─────────────────────────────────────────────
//  CLASS 3: PasswordGenerator
//  Generates secure random passwords
// ─────────────────────────────────────────────
class PasswordGenerator {

    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS    = "0123456789";
    private static final String SPECIALS  = "!@#$%^&*()-_=+[]{}|;:,.<>?";
    private static final String ALL_CHARS = UPPERCASE + LOWERCASE + DIGITS + SPECIALS;

    private final SecureRandom random = new SecureRandom();

    public Password generate(int length) {
        if (length < 8) {
            System.out.println("[!] Minimum length is 8. Setting length to 8.");
            length = 8;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(UPPERCASE.charAt(random.nextInt(UPPERCASE.length())));
        sb.append(LOWERCASE.charAt(random.nextInt(LOWERCASE.length())));
        sb.append(DIGITS.charAt(random.nextInt(DIGITS.length())));
        sb.append(SPECIALS.charAt(random.nextInt(SPECIALS.length())));

        for (int i = 4; i < length; i++) {
            sb.append(ALL_CHARS.charAt(random.nextInt(ALL_CHARS.length())));
        }

        return new Password(shuffle(sb.toString()));
    }

    private String shuffle(String input) {
        char[] chars = input.toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }
        return new String(chars);
    }
}

// ─────────────────────────────────────────────
//  CLASS 4: PasswordHistory
//  Tracks last 10 passwords in session
// ─────────────────────────────────────────────
class PasswordHistory {

    private List<Password> history;
    private static final int MAX_HISTORY = 10;

    public PasswordHistory() {
        this.history = new ArrayList<>();
    }

    public void add(Password password) {
        if (history.size() >= MAX_HISTORY) history.remove(0);
        history.add(password);
    }

    public void display() {
        if (history.isEmpty()) {
            System.out.println("  [!] No history yet.");
            return;
        }
        System.out.println("\n=== Password History (last " + history.size() + ") ===");
        for (int i = 0; i < history.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + history.get(i));
        }
        System.out.println("=====================================\n");
    }

    public void clear() {
        history.clear();
        System.out.println("  [✓] History cleared.");
    }
}

// ─────────────────────────────────────────────
//  CLASS 5: Main (Entry Point)
//  CLI menu tying everything together
// ─────────────────────────────────────────────
public class PasswordProject {

    public static void main(String[] args) {
        Scanner           scanner   = new Scanner(System.in);
        PasswordChecker   checker   = new PasswordChecker();
        PasswordGenerator generator = new PasswordGenerator();
        PasswordHistory   history   = new PasswordHistory();

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║   Password Checker & Generator       ║");
        System.out.println("║   OOP Project — Cybersecurity        ║");
        System.out.println("╚══════════════════════════════════════╝");

        boolean running = true;

        while (running) {
            System.out.println("\n┌─────────────────────────────────┐");
            System.out.println("│  1. Check password strength      │");
            System.out.println("│  2. Generate a secure password   │");
            System.out.println("│  3. View password history        │");
            System.out.println("│  4. Clear history                │");
            System.out.println("│  5. Exit                         │");
            System.out.println("└─────────────────────────────────┘");
            System.out.print("Enter your choice: ");
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1":
                    System.out.print("\nEnter password to check: ");
                    String val = scanner.nextLine();
                    if (val.isEmpty()) { System.out.println("[!] Password cannot be empty."); break; }
                    Password toCheck = new Password(val);
                    checker.evaluate(toCheck);
                    System.out.println("\n" + toCheck);
                    checker.printFeedback(toCheck);
                    history.add(toCheck);
                    break;

                case "2":
                    System.out.print("\nEnter desired password length (min 8): ");
                    int length;
                    try {
                        length = Integer.parseInt(scanner.nextLine().trim());
                    } catch (NumberFormatException e) {
                        System.out.println("[!] Invalid number. Using default length of 12.");
                        length = 12;
                    }
                    Password generated = generator.generate(length);
                    checker.evaluate(generated);
                    System.out.println("\n[✓] Generated Password:");
                    System.out.println("    " + generated);
                    checker.printFeedback(generated);
                    history.add(generated);
                    break;

                case "3":
                    history.display();
                    break;

                case "4":
                    history.clear();
                    break;

                case "5":
                    System.out.println("\nGoodbye! Stay secure.");
                    running = false;
                    break;

                default:
                    System.out.println("[!] Invalid choice. Please enter 1-5.");
            }
        }

        scanner.close();
    }
}
