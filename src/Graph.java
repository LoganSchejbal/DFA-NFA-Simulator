
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Represents an NFA and provides conversion to GNFA and regular-expression
 * form.
 */
public class Graph implements AutoCloseable {

    private String name;
    private State startState;
    private ArrayList<State> states;
    private final ThreadManager threadManager
            = new ThreadManager(ThreadManager.DEFAULT_MAX_THREADS);

    /**
     * Builds a graph from the project's comma-separated NFA format.
     *
     * @param graphString state and transition definitions
     * @param name the user-visible graph name
     */
    public Graph(String graphString, String name) {
        this.name = name;
        //Split
        String[] tokens = graphString.split(",");
        states = new ArrayList<>();

        for (String token : tokens) {
            //Transition Definition
            //q0-b->q0
            if (token.contains("-")) {
                String[] transitionDef = token.split("[->]");
                String OriginState = transitionDef[0];
                String terminalState = transitionDef[3];
                String character = transitionDef[1];
                State origin = null;
                State terminus = null;

                //Find origin
                for (State state : states) {
                    if (state.getActualLabel().equals(OriginState)) {
                        origin = state;
                        break;
                    }
                }

                //Find temrinus
                for (State state : states) {
                    if (state.getActualLabel().equals(terminalState)) {
                        terminus = state;
                        break;
                    }
                }

                //Cannot find state
                if (origin != null && terminus != null) {
                    Transition transition = new Transition(character, origin, terminus);
                    origin.addOutgoingTransition(transition);
                    terminus.addIncomingTransition(transition);
                }

            } //State Definition
            else {
                char finalChar = token.charAt(token.length() - 1);
                State newState;

                //Accept State
                if (finalChar == 'f') {
                    newState = new AcceptState(token.substring(0, token.length() - 1));
                } //Regular state
                else {
                    newState = new State(token);
                }
                //Assign start state
                if (token.equals("q0") || token.equals("q0f")) {
                    startState = newState;
                }
                states.add(newState);
            }
        }
    }

    /**
     * Returns the graph in the project's serialized graph format.
     *
     * @return the state and transition definitions
     */
    @Override
    public String toString() {
        String graph = "";
        for (State state : states) {
            graph += state.getLabel() + ",";
        }
        for (int i = 0; i < states.size(); ++i) {
            graph += states.get(i).toString();
        }

        return graph.substring(0, graph.length() - 1);
    }

    /**
     * Returns the graph's user-visible name.
     *
     * @return the graph name
     */
    public String getName() {
        return name;
    }

    /**
     * Runs a string on the graph simulating a DFA
     *
     * @param string a String that will be tested on the graph
     */
    public void runDFA(String string) {

        //Variable setup
        ArrayList<String> originalString = new ArrayList<>(Arrays.asList(string.split("")));
        ArrayList<String> queue = new ArrayList<>(Arrays.asList(string.split("")));
        ArrayList<State> path = new ArrayList<>();
        ArrayList<Transition> transitionPath = new ArrayList<>();
        path.add(startState);

        //Loop that goes through each character individually
        while (!queue.isEmpty()) {
            boolean transFound = false; //Flag signifying a path was found

            //Checks for an eligible transition to the next state
            for (Transition transition : path.get(path.size() - 1).getOutgoingTransitions()) {
                if (transition.getCharacter().equals(queue.get(0))) {
                    path.add(transition.getTerminus());
                    transitionPath.add(transition);
                    queue.remove(0);
                    transFound = true;
                    break;
                }
            }

            //Kicks out of loop if there is nowhere else to go
            if (!transFound) {
                System.out.println(Colors.COLOR_RED + "No path exists. Machine rejects string.\n" + Colors.COLOR_RESET);
                return;
            }
        }

        //Prints out the path
        if (path.getLast() instanceof AcceptState) {
            System.out.println("\nA path exists to an accept state!");
            for (int i = 0; i < path.size(); ++i) {
                System.out.print("\n" + Colors.COLOR_GREEN + path.get(i).getLabel() + Colors.COLOR_RESET);
                if (i != path.size() - 1) {
                    System.out.print("-" + Colors.COLOR_GREEN + transitionPath.get(i).getCharacter() + Colors.COLOR_RESET + "-> (");
                    for (int j = i + 1; j < originalString.size(); ++j) {
                        System.out.print(originalString.get(j));
                    }
                    System.out.print(")");
                }
            }
            System.out.println(Colors.COLOR_GREEN + "\nMachine accepts\n" + Colors.COLOR_RESET);
            return;
        }
        System.out.println(Colors.COLOR_RED + "No path ends at Accept State. Machine rejects string.\n" + Colors.COLOR_RED);

    }

    /**
     * Runs the string on the graph simulating an NFA Utilizes threads (Limit
     * can be set in App)
     *
     * @param string what the NFA is accepting/rejecting
     */
    public void runNFA(String string) {
        //Variable setup
        ArrayList<State> path = new ArrayList<>();
        path.add(startState);
        NfaSimulator.pathFound = false;
        NfaSimulator mainBranch = new NfaSimulator(
                new ArrayList<>(Arrays.asList(string.split(""))),
                new ArrayList<>(Arrays.asList(string.split(""))),
                path,
                new ArrayList<>(),
                threadManager
        );

        //Split into a new thread to begin checking branches
        threadManager.submit(mainBranch);
        threadManager.awaitAll();

        //When all finish, print accept/reject
        if (NfaSimulator.pathFound) {
            System.out.println(Colors.COLOR_GREEN + "At least one path to an accept state was found. Machine accepts string.\n" + Colors.COLOR_RESET);
        } else {
            System.out.println(Colors.COLOR_RED + "No path to an accept state was found. Machine rejects string.\n" + Colors.COLOR_RESET);
        }
    }

    /**
     * Closes the threads at exit
     *
     * @see java.lang.AutoCloseable#close()
     */
    @Override
    public void close() {
        threadManager.close();
    }
}
