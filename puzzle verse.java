import java.util.*;

public class PuzzleVerse {

    static class Puzzle {
        String category, question, answer;
        int points;

        Puzzle(String category, String question, String answer, int points) {
            this.category = category;
            this.question = question;
            this.answer = answer;
            this.points = points;
        }
    }

    static class Player {
        String name, country;
        int score;
        HashSet<Integer> solved = new HashSet<>();
        HashSet<Integer> hinted = new HashSet<>();

        Player(String name, String country) {
            this.name = name;
            this.country = country;
        }
    }

    static ArrayList<Puzzle> puzzles = new ArrayList<>();
    static LinkedHashMap<String, Player> players = new LinkedHashMap<>();
    static Scanner sc = new Scanner(System.in);

    static String ask(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    static void loadPuzzles() {
        puzzles.add(new Puzzle("Riddle", "What has keys but cannot open locks?", "piano", 10));
        puzzles.add(new Puzzle("Math", "Next number: 2, 6, 12, 20, ?", "30", 20));
        puzzles.add(new Puzzle("Word", "Unscramble: VAJA", "java", 10));
        puzzles.add(new Puzzle("Logic", "If all bloops are razzies and all razzies are lazzies, "
                + "are all bloops lazzies? (yes/no)", "yes", 30));
    }

    static void register() {
        String name = ask("Enter player name: ");
        String country = ask("Enter country: ");
        if (name.isEmpty() || country.isEmpty()) {
            System.out.println("Name and country cannot be empty.");
        } else if (players.containsKey(name.toLowerCase())) {
            System.out.println("Player name already taken.");
        } else {
            players.put(name.toLowerCase(), new Player(name, country));
            System.out.println(name + " from " + country + " registered.");
        }
    }

    static void listPuzzles() {
        for (int i = 0; i < puzzles.size(); i++) {
            Puzzle p = puzzles.get(i);
            System.out.println("#" + (i + 1) + " [" + p.category + "] " + p.points + " points");
        }
    }

    static void solve() {
        Player player = players.get(ask("Your name: ").toLowerCase());
        if (player == null) {
            System.out.println("Please register first.");
            return;
        }
        String input = ask("Puzzle number: ");
        int n = input.matches("\\d{1,6}") ? Integer.parseInt(input) : 0;
        if (n < 1 || n > puzzles.size()) {
            System.out.println("No such puzzle.");
            return;
        }
        if (player.solved.contains(n)) {
            System.out.println("You have already solved this puzzle.");
            return;
        }
        Puzzle p = puzzles.get(n - 1);
        System.out.println("Question: " + p.question);
        String reply = ask("Your answer (or type HINT): ");
        if (reply.equalsIgnoreCase("hint")) {
            player.hinted.add(n);
            System.out.println("Hint: answer starts with '" + p.answer.charAt(0) + "'");
            reply = ask("Your answer: ");
        }
        if (reply.equalsIgnoreCase(p.answer)) {
            int earned = player.hinted.contains(n) ? p.points / 2 : p.points;
            player.score += earned;
            player.solved.add(n);
            System.out.println("Correct! You earned " + earned + " points.");
        } else {
            System.out.println("Wrong answer. Try again later.");
        }
    }

    static void leaderboard() {
        if (players.isEmpty()) {
            System.out.println("No players registered yet.");
            return;
        }
        ArrayList<Player> ranked = new ArrayList<>(players.values());
        ranked.sort((a, b) -> b.score - a.score);
        System.out.println("\n--- GLOBAL LEADERBOARD ---");
        TreeMap<String, Integer> countries = new TreeMap<>();
        int rank = 0;
        for (int i = 0; i < ranked.size(); i++) {
            Player p = ranked.get(i);
            if (i == 0 || p.score < ranked.get(i - 1).score) rank = i + 1;
            System.out.println(rank + ". " + p.name + " (" + p.country + ") - " + p.score + " points");
            countries.merge(p.country, p.score, Integer::sum);
        }
        System.out.println("\n--- COUNTRY SCORES ---");
        countries.forEach((c, s) -> System.out.println(c + ": " + s + " points"));
    }

    public static void main(String[] args) {
        loadPuzzles();
        System.out.println("===== PUZZLE VERSE - GLOBAL PUZZLE CHALLENGE PLATFORM =====");
        while (true) {
            System.out.println("\n1. Register Player");
            System.out.println("2. View Puzzles");
            System.out.println("3. Solve Puzzle");
            System.out.println("4. View Leaderboard");
            System.out.println("5. Exit");
            switch (ask("Enter your choice: ")) {
                case "1": register(); break;
                case "2": listPuzzles(); break;
                case "3": solve(); break;
                case "4": leaderboard(); break;
                case "5":
                    System.out.println("Thanks for playing Puzzle Verse!");
                    return;
                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }
    }
}
