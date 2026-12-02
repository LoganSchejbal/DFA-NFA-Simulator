
import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;

public class App {

    public static void main(String[] args) throws Exception {
        System.out.println("=".repeat(25));
        System.out.println("NFA Convertor");
        System.out.println("    - Runs a string on a DFA");
        System.out.println("    - Runs a string on a NFA");
        System.out.println("By: Logan Schejbal");
        System.out.println("=".repeat(25));

        ArrayList<Graph> graphList = new ArrayList<>();
        Scanner input = new Scanner(System.in);

        while (true) {
            //Main Menu
            System.out.println("Please enter a number to select a menu option:");
            System.out.println(Colors.COLOR_YELLOW + "1. Create a Graph" + Colors.COLOR_RESET);
            System.out.println(Colors.COLOR_YELLOW + "2. Run DFA" + Colors.COLOR_RESET);
            System.out.println(Colors.COLOR_YELLOW + "3. Run NFA" + Colors.COLOR_RESET);
            System.out.println(Colors.COLOR_YELLOW + "4. Print Graph" + Colors.COLOR_RESET);
            System.out.println(Colors.COLOR_YELLOW + "5. Exit" + Colors.COLOR_RESET);

            int menuSelection;
            try {
                menuSelection = input.nextInt();
                input.nextLine();
            } catch (Exception e) {
                System.out.println(Colors.COLOR_RED + "ERROR: Invalid Input" + Colors.COLOR_RESET);
                input.nextLine();
                continue;
            }

            //Sub menus
            switch (menuSelection) {

                //Graph Creation
                case 1:
                    System.out.println("Please enter a graph or file:");
                    System.out.println(Colors.COLOR_YELLOW + "NOTE: " + Colors.COLOR_RESET + "To input a file, type a / before the filename");
                    String graphName = input.nextLine();
                    //Identify and read files
                    if (graphName.startsWith("/")) {
                        try (Scanner file = new Scanner(new File(graphName.substring(1)))) {
                            while (file.hasNextLine()) {
                                System.out.println("Please enter a name for this graph:");
                                Graph graph = new Graph(file.nextLine(), input.nextLine());
                                graphList.add(graph);
                            }
                        } catch (Exception e) {
                            System.out.println(Colors.COLOR_RED + "ERROR: Unable to read or open file" + Colors.COLOR_RESET);
                        }
                        //Just a single string
                    } else {
                        System.out.println("Please enter a name for this graph");
                        Graph graph = new Graph(graphName, input.nextLine());
                        graphList.add(graph);
                    }
                    break;

                //Run DFA
                case 2:
                    int idx = new ListSelection(graphList, input).getSelection();
                    //No graph safety
                    if (idx == -1) {
                        System.out.println(Colors.COLOR_RED + "ERROR: No graphs exist" + Colors.COLOR_RESET);
                    }

                    System.out.println("Please enter a string to test:");
                    String dfaString = input.next();

                    //Run string on DFA
                    graphList.get(idx).runDFA(dfaString);
                    break;

                //Run NFA
                case 3:
                    idx = new ListSelection(graphList, input).getSelection();
                    //No graph safety
                    if (idx == -1) {
                        System.out.println(Colors.COLOR_RED + "ERROR: No graphs exist" + Colors.COLOR_RESET);
                    }

                    System.out.println("Please enter a string to test:");
                    String nfaString = input.next();

                    //Run string on NFA
                    graphList.get(idx).runNFA(nfaString);
                    break;

                //Graph print
                case 4:
                    idx = new ListSelection(graphList, input).getSelection();
                    //No graph safety
                    if (idx == -1) {
                        System.out.println(Colors.COLOR_RED + "ERROR: No graphs exist" + Colors.COLOR_RESET);
                    }
                    System.out.println(graphList.get(idx));
                    break;

                //Exit
                case 5:
                    System.out.println("Goodbye");
                    for (Graph graph : graphList) {
                        graph.close();
                    }
                    input.close();
                    System.exit(1);

                //Invalid inputs
                default:
                    System.out.println(Colors.COLOR_RED + "ERROR: Invalid Input" + Colors.COLOR_RESET);
            }
        }
    }
}
