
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
     *
     */
    public void runDFA(String string) {
        ArrayList<String> originalString = new ArrayList<>(Arrays.asList(string.split("")));
        ArrayList<String> queue = new ArrayList<>(Arrays.asList(string.split("")));
        ArrayList<State> path = new ArrayList<>();
        ArrayList<Transition> transitionPath = new ArrayList<>();
        path.add(startState);

        while (!queue.isEmpty()) {
            boolean transFound = false;
            for (Transition transition : path.get(path.size() - 1).getOutgoingTransitions()) {
                if (transition.getCharacter().equals(queue.get(0))) {
                    path.add(transition.getTerminus());
                    transitionPath.add(transition);
                    queue.remove(0);
                    transFound = true;
                    break;
                }
            }

            if (!transFound) {
                System.out.println("No path exists. Machine rejects string.\n");
                return;
            }
        }

        if (path.getLast() instanceof AcceptState) {
            System.out.println("\nA path exists to an accept state!");
            for (int i = 0; i < path.size(); ++i) {
                System.out.print("\n" + path.get(i).getLabel());
                if (i != path.size() - 1) {
                    System.out.print("-" + transitionPath.get(i).getCharacter() + "-> (");
                    for (int j = i + 1; j < originalString.size(); ++j) {
                        System.out.print(originalString.get(j));
                    }
                    System.out.print(")");
                }
            }
            System.out.println("\nMachine accepts\n");
            return;
        }
        System.out.println("No path ends at Accept State. Machine rejects string.\n");

    }

    public void runNFA(String string) {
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
        threadManager.submit(mainBranch);
        threadManager.awaitAll();

        if (NfaSimulator.pathFound) {
            System.out.println("At least one path to an accept state was found. Machine accepts string.\n");
        } else {
            System.out.println("No path to an accept state was found. Machine rejects string.\n");
        }
    }

    @Override
    public void close() {
        threadManager.close();
    }
}
