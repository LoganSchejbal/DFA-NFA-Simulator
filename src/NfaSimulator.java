
import java.util.ArrayList;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Scans through an NFA graph object using threads to accept/reject a string
 * NfaSimulator
 */
public class NfaSimulator implements Runnable {

    private ArrayList<String> originalString;
    private ArrayList<String> queue;
    private ArrayList<State> path;
    private ArrayList<Transition> transitionPath;
    private final ThreadManager threadManager;
    private static ReentrantLock printLock = new ReentrantLock(true);
    public static boolean pathFound;

    /**
     * initializes object
     *
     * @param orignalString arraylist holding the full string
     * @param queue arraylist holding the remaining characters in the string
     * @param path arraylist holding the previous states leading to this branch
     * @param transitionPath arraylist holding all the previous transitions
     * leading to this branch
     * @param threadManager ThreadManager that controls all the threads
     */
    public NfaSimulator(
            ArrayList<String> orignalString,
            ArrayList<String> queue,
            ArrayList<State> path,
            ArrayList<Transition> transitionPath,
            ThreadManager threadManager
    ) {
        this.originalString = orignalString;
        this.queue = queue;
        this.path = path;
        this.transitionPath = transitionPath;
        this.threadManager = threadManager;
    }

    /**
     * Thread runnable Searches for a new path and splits into 2 threads
     * whenever 2+ possible paths exist
     */
    @Override
    public void run() {
        //Runs through each remaining character in the string
        while (!queue.isEmpty()) {

            //Searches for all transitions possible to go to
            ArrayList<Transition> eligibleTransitions = new ArrayList<>();
            for (Transition transition : path.getLast().getOutgoingTransitions()) {
                if (transition.getCharacter().equals(queue.get(0))) {
                    eligibleTransitions.add(transition);
                }
            }

            //Begins preparing for the next step or transition in the graph
            if (!eligibleTransitions.isEmpty()) {
                queue.remove(0);

                //Splits task into new thread if more than one path exists
                for (int i = 1; i < eligibleTransitions.size(); ++i) {
                    ArrayList<State> branchPath = new ArrayList<>(path);
                    branchPath.add(eligibleTransitions.get(i).getTerminus());

                    ArrayList<Transition> branchTransitionPath = new ArrayList<>(transitionPath);
                    branchTransitionPath.add(eligibleTransitions.get(i));

                    NfaSimulator branch = new NfaSimulator(originalString,
                            new ArrayList<>(queue),
                            branchPath,
                            branchTransitionPath,
                            threadManager
                    );

                    threadManager.submit(branch);
                }

                //Prepares this thread to continue with the first path found
                path.add(eligibleTransitions.get(0).getTerminus());
                transitionPath.add(eligibleTransitions.get(0));
            } else {
                print();
                return;
            }
        }

        print();
    }

    /**
     * Produces a timeline of path transitions and prints to console
     */
    private void print() {
        printLock.lock(); //Ensures only one thread prints at a time to avoid multiple threads overlapping
        try {
            //Accept print
            if (queue.isEmpty() && path.getLast() instanceof AcceptState) {
                System.out.println("Path ends at an accept state. Branch ID: " + Thread.currentThread().getName());
                for (int i = 0; i < path.size(); ++i) {
                    System.out.print(Colors.COLOR_GREEN + path.get(i).getLabel() + Colors.COLOR_RESET);
                    if (i != path.size() - 1) {
                        System.out.print("-" + Colors.COLOR_GREEN + transitionPath.get(i).getCharacter() + Colors.COLOR_RESET + "-> (");
                        for (int j = i + 1; j < originalString.size(); ++j) {
                            System.out.print(originalString.get(j));
                        }
                        System.out.print(")\n");
                    } else {
                        System.out.println();
                    }
                }

                pathFound = true;
                //Queue is empty but reject
            } else if (queue.isEmpty() && !(path.getLast() instanceof AcceptState)) {
                System.out.println("Path does not end at an accept State. Branch ID: " + Thread.currentThread().getName());
                for (int i = 0; i < path.size(); ++i) {
                    System.out.print(Colors.COLOR_GREEN + path.get(i).getLabel() + Colors.COLOR_RESET);
                    if (i != path.size() - 1) {
                        System.out.print("-" + Colors.COLOR_GREEN + transitionPath.get(i).getCharacter() + Colors.COLOR_RESET + "-> (");
                        for (int j = i + 1; j < originalString.size(); ++j) {
                            System.out.print(originalString.get(j));
                        }
                        System.out.print(")\n");
                    } else {
                        System.out.println();
                    }
                }
            } //Reject 
            else {
                System.out.println("No path exists. Branch ID: " + Thread.currentThread().getName());
                for (int i = 0; i < path.size(); ++i) {
                    System.out.print(Colors.COLOR_GREEN + path.get(i).getLabel() + Colors.COLOR_RESET);
                    if (i != path.size() - 1) {
                        System.out.print("-" + Colors.COLOR_GREEN + transitionPath.get(i).getCharacter() + Colors.COLOR_RESET + "-> (");
                        for (int j = i + 1; j < originalString.size(); ++j) {
                            System.out.print(originalString.get(j));
                        }
                        System.out.print(")\n");
                    } else {
                        System.out.println();
                    }
                }
            }
        } finally {
            printLock.unlock();
        }
    }
}
