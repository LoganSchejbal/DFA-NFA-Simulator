
/**
 * A state that marks an accepting state in an NFA or GNFA.
 */
public class AcceptState extends State {

    /**
     * Creates an accepting state with the given label.
     *
     * @param label the state label without the accepting-state suffix
     */
    public AcceptState(String label) {
        super(label);
    }

    @Override
    public String getLabel() {
        return super.getActualLabel() + "f";
    }
}
