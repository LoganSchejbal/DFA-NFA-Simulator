
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Displays the available graphs and reads a graph selection from the user.
 */
public class ListSelection {

    public static final String COLOR_RESET = "\u001B[0m";
    public static final String COLOR_RED = "\u001B[31m";
    public static final String COLOR_GREEN = "\u001B[32m";
    public static final String COLOR_YELLOW = "\u001B[33m";

    private int selection;

    /**
     * Creates a selection prompt for a graph list.
     *
     * @param list the graphs that can be selected
     * @param input the scanner used to read the user's selection
     */
    public ListSelection(ArrayList<Graph> list, Scanner input) {
        while (true) {
            //No graphs
            if (list.isEmpty()) {
                selection = -1;
            } //Graphs exist
            else {
                System.out.println("Please select an item:");
                //Print List
                for (int i = 0; i < list.size(); ++i) {
                    System.out.println(COLOR_YELLOW + (i + 1) + ". " + list.get(i).getName() + COLOR_RESET);
                }

                //Get valid input
                this.selection = Integer.parseInt(input.nextLine()) - 1;
                if (list.size() > selection) {
                    break;
                } else {
                    System.out.println(COLOR_RED + "ERROR: Input is larger than options");
                }
            }
        }
    }

    /**
     * Returns the zero-based index selected by the user.
     *
     * @return the selected graph index
     */
    public int getSelection() {
        return selection;
    }
}
