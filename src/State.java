
import java.util.ArrayList;

/**
 * A state in an NFA or GNFA, including its incoming and outgoing transitions.
 */
public class State {

    private String label;
    private ArrayList<Transition> outgoingTransitions;
    private ArrayList<Transition> incomingTransitions;
    private int transitionValue;

    /**
     * Creates a state with the given label.
     *
     * @param label the state label
     */
    public State(String label) {
        this.label = label;
        outgoingTransitions = new ArrayList<>();
        incomingTransitions = new ArrayList<>();
    }

    /**
     * Creates a state that shares the transition lists of another state.
     *
     * @param state the state to copy
     */
    public State(State state) {
        this.label = state.getActualLabel();
        this.incomingTransitions = state.getIncomingTransitions();
        this.outgoingTransitions = state.getOutgoingTransitions();
    }

    /**
     * Checks whether an outgoing transition reaches the supplied state.
     *
     * @param terminus the state to search for
     * @return {@code true} if a transition reaches {@code terminus}
     */
    public boolean hasTransitionTo(State terminus) {
        for (Transition transition : outgoingTransitions) {
            if (transition.getTerminus() == terminus) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the original state label.
     *
     * @return the state label
     */
    public String getActualLabel() {
        return label;
    }

    /**
     * Returns the display label for this state.
     *
     * @return the display label
     */
    public String getLabel() {
        return label;
    }

    /**
     * Returns the outgoing transitions.
     *
     * @return the outgoing transition list
     */
    public ArrayList<Transition> getOutgoingTransitions() {
        return outgoingTransitions;
    }

    /**
     * Returns the incoming transitions.
     *
     * @return the incoming transition list
     */
    public ArrayList<Transition> getIncomingTransitions() {
        return incomingTransitions;
    }

    /**
     * Returns the transition-ordering score used during state elimination.
     *
     * @return the transition score
     */
    public int getTransitionValue() {
        return transitionValue;
    }

    /**
     * Sets the transition-ordering score used during state elimination.
     *
     * @param value the transition score
     */
    public void setTransitionValue(int value) {
        transitionValue = value;
    }

    /**
     * Adds an incoming transition to this state.
     *
     * @param transition the transition to add
     */
    public void addIncomingTransition(Transition transition) {
        incomingTransitions.add(transition);
    }

    /**
     * Adds an outgoing transition to this state.
     *
     * @param transition the transition to add
     */
    public void addOutgoingTransition(Transition transition) {
        outgoingTransitions.add(transition);
    }

    /**
     * Adds a transition and merges it with an existing transition between the
     * same pair of states when necessary.
     *
     * @param transition the transition to add
     */
    public void addTransition(Transition transition) {
        State terminus = transition.getTerminus();
        Transition outgoingMatch = null;
        Transition incomingMatch = null;

        for (Transition existing : outgoingTransitions) {
            if (existing.getTerminus() == terminus) {
                outgoingMatch = existing;
                break;
            }
        }
        for (Transition existing : terminus.getIncomingTransitions()) {
            if (existing.getOrigin() == this) {
                incomingMatch = existing;
                break;
            }
        }

        if (outgoingMatch == null && incomingMatch == null) {
            outgoingTransitions.add(transition);
            terminus.addIncomingTransition(transition);
        } else {
            if (outgoingMatch != null) {
                outgoingMatch.union(transition.getCharacter());
            }
            if (incomingMatch != null && incomingMatch != outgoingMatch) {
                incomingMatch.union(transition.getCharacter());
            }
            if (outgoingMatch == null) {
                outgoingTransitions.add(incomingMatch);
            } else if (incomingMatch == null) {
                terminus.addIncomingTransition(outgoingMatch);
            }
        }
    }

    @Override
    public String toString() {
        String graph = "";
        for (Transition transition : outgoingTransitions) {
            graph += transition.getOrigin().getActualLabel() + "-" + transition.getCharacter()
                    + "->" + transition.getTerminus().getActualLabel() + ",";
        }
        return graph;
    }

    /**
     * Removes an incoming transition from this state.
     *
     * @param transition the transition to remove
     */
    public void deleteIncomingTransition(Transition transition) {
        for (int i = 0; i < incomingTransitions.size(); ++i) {
            if (incomingTransitions.get(i) == transition) {
                incomingTransitions.remove(i);
            }
        }
    }

    /**
     * Removes an outgoing transition from this state.
     *
     * @param transition the transition to remove
     */
    public void deleteOutgoingTransition(Transition transition) {
        for (int i = 0; i < outgoingTransitions.size(); ++i) {
            if (outgoingTransitions.get(i) == transition) {
                outgoingTransitions.remove(i);
            }
        }
    }
}
