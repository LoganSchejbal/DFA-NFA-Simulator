
/**
 * A directed edge between two states, labeled with an input symbol or regular
 * expression.
 */
public class Transition {

    private String character;
    private State origin;
    private State terminus;

    /**
     * Creates a transition between two states.
     *
     * @param character the transition label
     * @param origin the state where the transition starts
     * @param terminus the state where the transition ends
     */
    public Transition(String character, State origin, State terminus) {
        this.character = character;
        this.origin = origin;
        this.terminus = terminus;
    }

    /**
     * Returns this transition's label.
     *
     * @return the transition label
     */
    public String getCharacter() {
        return character;
    }

    /**
     * Returns the state where this transition starts.
     *
     * @return the origin state
     */
    public State getOrigin() {
        return origin;
    }

    /**
     * Returns the state where this transition ends.
     *
     * @return the terminus state
     */
    public State getTerminus() {
        return terminus;
    }

    /**
     * Removes this transition from both endpoint states.
     */
    public void deleteTransition() {
        origin.deleteOutgoingTransition(this);
        terminus.deleteIncomingTransition(this);
    }
}
