
import java.util.ArrayList;
import java.util.Comparator;

/**
 * Represents an NFA and provides conversion to GNFA and regular-expression
 * form.
 */
public class Graph {

    private String name;
    private State startState;
    private ArrayList<State> states;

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
}
