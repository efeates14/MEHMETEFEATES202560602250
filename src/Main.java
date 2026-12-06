import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        Expedition game = new Expedition();
        boolean running = true;

        System.out.println("------------------");
        System.out.println("RELIC EXPEDITION");
        System.out.println("------------------");

        while (running) {
            printMenu();
            System.out.print("Your choice: ");
            int choice = input.nextInt();

            switch (choice) {
                case 1:
                    startGame(input, game);
                    break;
                case 2:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 1 or 2.");
                    break;
            }
        }

        System.out.println("Goodbye!");
        input.close();
    }

    public static void printMenu() {
        System.out.println();
        System.out.println("----- MAIN MENU -----");
        System.out.println("1. New game");
        System.out.println("2. Exit");
    }

    public static void startGame(Scanner input, Expedition game) {
        int rows = readSize(input, "Number of rows (5-12): ");
        int cols = readSize(input, "Number of columns (5-12): ");

        if (game.startNewGame(rows, cols)) {
            System.out.println();
            System.out.println("A new " + rows + "x" + cols + " expedition has started!");
            printRules();
            playGame(input, game);
        } else {
            System.out.println("The game could not be started.");
        }
    }
    public static void printRules() {
        System.out.println();
        System.out.println("GOAL: collect all 3 relics and reach the exit before your energy runs out.");
        System.out.println("Every move costs 1 energy.");
        System.out.println("  S = start        X = exit");
        System.out.println("  R = relic        H = hazard (2 extra energy every time)");
        System.out.println("  C = supply cache (+5 energy, once)");
        System.out.println("  . = empty        @ = you");
    }

    public static void printMoveMenu() {
        System.out.println("1. Up   2. Down   3. Left   4. Right");
    }

    // plays one game until it ends with VICTORY, DEFEAT or ABANDONED.
    public static void playGame(Scanner input, Expedition game) {
        boolean playing = true;

        while (playing) {
            System.out.println();
            System.out.println(game.renderMap());
            System.out.println();
            System.out.println("Energy: " + game.getEnergy() + "/" + game.getMaxEnergy()
                    + "   Relics: " + game.getCollectedRelics() + "/" + game.getRequiredRelics()
                    + "   Moves: " + game.getMoves());
            printMoveMenu();
            System.out.print("Your move: ");
            int choice = input.nextInt();

            String direction = "";
            switch (choice) {
                case 1:
                    direction = "U";
                    break;
                case 2:
                    direction = "D";
                    break;
                case 3:
                    direction = "L";
                    break;
                case 4:
                    direction = "R";
                    break;
                default:
                    System.out.println("Invalid move. Please enter a number from 1 to 4.");
                    break;
            }

            if (choice >= 1 && choice <= 4) {
                int relicsBefore = game.getCollectedRelics();
                int energyBefore = game.getEnergy();
                String result = game.move(direction);

                switch (result) {
                    case "BLOCKED":
                        System.out.println("You cannot leave the map. Try another direction.");
                        break;
                    case "MOVED":
                        printFeedback(game, relicsBefore, energyBefore);
                        break;
                    case "VICTORY":
                    case "DEFEAT":
                    case "ABANDONED":
                        printFeedback(game, relicsBefore, energyBefore);
                        playing = false;
                        break;
                    default:
                        System.out.println("That move is not possible.");
                        break;
                }
            }
        }

        printOutcome(game);
    }

    // tells the player what happened on the last move.
    public static void printFeedback(Expedition game, int relicsBefore, int energyBefore) {
        if (game.getCollectedRelics() > relicsBefore) {
            System.out.println("You found a relic!");
        }
        int change = game.getEnergy() - energyBefore;
        if (change < -1) {
            System.out.println("Ouch, a hazard! It cost you " + (-change - 1) + " extra energy.");
        } else if (change > 0) {
            System.out.println("Supply cache! Your energy has been restored.");
        }
    }

    public static void printOutcome(Expedition game) {
        System.out.println();
        System.out.println(game.renderMap());
        System.out.println();
        switch (game.getStatus()) {
            case "VICTORY":
                System.out.println("*** VICTORY! You escaped with all the relics. ***");
                break;
            case "DEFEAT":
                System.out.println("*** DEFEAT! You ran out of energy. ***");
                break;
            case "ABANDONED":
                System.out.println("*** ABANDONED! You left without all the relics. ***");
                break;
            default:
                break;
        }
        printStatus(game);
    }

    // Asks again until the number is between 5 and 12.
    public static int readSize(Scanner input, String prompt) {
        System.out.print(prompt);
        int value = input.nextInt();
        while (value < 5 || value > 12) {
            System.out.println("Please enter a number between 5 and 12.");
            System.out.print(prompt);
            value = input.nextInt();
        }
        return value;
    }

    public static void printStatus(Expedition game) {
        System.out.println("Status   : " + game.getStatus());
        System.out.println("Position : (" + game.getRow() + ", " + game.getColumn() + ")");
        System.out.println("Energy   : " + game.getEnergy() + " / " + game.getMaxEnergy());
        System.out.println("Relics   : " + game.getCollectedRelics() + " / " + game.getRequiredRelics());
        System.out.println("Moves    : " + game.getMoves());
        System.out.println("Score    : " + game.getScore());
    }
}
