import java.util.Scanner;

public class Main {
    public static void main (String args[]) {
        Tree tree = new Tree();
        tree.load("TreeSource.csv");

        Scanner in = new Scanner(System.in);

        while (true) {
            // Interaction 1: ask what the user wants to do
            System.out.print("\nWhat would you like to do? (put, get, delete, quit): ");
            if (!in.hasNextLine()) break;
            String action = in.nextLine().trim().toLowerCase();

            if (action.equals("quit")) break;
            if (!action.equals("put") && !action.equals("get") && !action.equals("delete")) {
                System.out.println("Please type put, get, delete or quit.");
                continue;
            }

            // Interaction 2: ask for the student ID (and name for put)
            Integer ID = askForID(in);
            if (ID == null) continue;

            switch (action) {
                case "put" -> {
                    if (!tree.get(ID).name.isEmpty()) {
                        System.out.println("ID " + ID + " is already taken by " + tree.get(ID).name + ".");
                        break;
                    }
                    System.out.print("Enter the student's name: ");
                    if (!in.hasNextLine()) return;
                    String name = in.nextLine().trim();
                    if (name.isEmpty()) {
                        System.out.println("Name cannot be blank.");
                        break;
                    }
                    tree.put(new BinNode(ID, new Value(name)));
                    System.out.println("Added " + name + " (" + ID + ").");
                }
                case "get" -> {
                    String name = tree.get(ID).name;
                    if (name.isEmpty()) System.out.println("No student with ID " + ID + ".");
                    else System.out.println(ID + ": " + name);
                }
                case "delete" -> {
                    String name = tree.get(ID).name;
                    if (name.isEmpty()) {
                        System.out.println("No student with ID " + ID + ".");
                    } else {
                        tree.delete(ID);
                        System.out.println("Deleted " + name + " (" + ID + ").");
                    }
                }
            }
        }
        System.out.println("Goodbye.");
    }

    // Reads a student ID; returns null if the input is not a number
    static Integer askForID(Scanner in) {
        System.out.print("Enter the student ID: ");
        if (!in.hasNextLine()) return null;
        String text = in.nextLine().trim();
        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException e) {
            System.out.println("'" + text + "' is not a valid ID.");
            return null;
        }
    }
}
