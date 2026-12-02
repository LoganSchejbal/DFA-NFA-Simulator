
import java.util.ArrayList;
import java.util.concurrent.locks.ReentrantLock;

public class NfaSimulator implements Runnable {

    private ArrayList<String> originalString;
    private ArrayList<String> queue;
    private ArrayList<State> path;
    private ArrayList<Transition> transitionPath;
    private final ThreadManager threadManager;
    private static ReentrantLock printLock = new ReentrantLock(true);
    public static boolean pathFound;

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

    @Override
    public void run() {
        while (!queue.isEmpty()) {

            ArrayList<Transition> eligibleTransitions = new ArrayList<>();
            for (Transition transition : path.getLast().getOutgoingTransitions()) {
                if (transition.getCharacter().equals(queue.get(0))) {
                    eligibleTransitions.add(transition);
                }
            }

            if (!eligibleTransitions.isEmpty()) {
                queue.remove(0);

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

                path.add(eligibleTransitions.get(0).getTerminus());
                transitionPath.add(eligibleTransitions.get(0));
            } else {
                print();
                return;
            }
        }

        print();
    }

    private void print() {
        printLock.lock();
        try {
            if (queue.isEmpty() && path.getLast() instanceof AcceptState) {
                System.out.println("Path ends at an accept state. Branch ID: " + Thread.currentThread().getName());
                for (int i = 0; i < path.size(); ++i) {
                    System.out.print(path.get(i).getLabel());
                    if (i != path.size() - 1) {
                        System.out.print("-" + transitionPath.get(i).getCharacter() + "-> (");
                        for (int j = i + 1; j < originalString.size(); ++j) {
                            System.out.print(originalString.get(j));
                        }
                        System.out.print(")\n");
                    } else {
                        System.out.println();
                    }
                }

                pathFound = true;
            } else if (queue.isEmpty() && !(path.getLast() instanceof AcceptState)) {
                System.out.println("Path does not end at an accept State. Branch ID: " + Thread.currentThread().getName());
                for (int i = 0; i < path.size(); ++i) {
                    System.out.print(path.get(i).getLabel());
                    if (i != path.size() - 1) {
                        System.out.print("-" + transitionPath.get(i).getCharacter() + "-> (");
                        for (int j = i + 1; j < originalString.size(); ++j) {
                            System.out.print(originalString.get(j));
                        }
                        System.out.print(")\n");
                    } else {
                        System.out.println();
                    }
                }
            } else {
                System.out.println("No path exists. Branch ID: " + Thread.currentThread().getName());
                for (int i = 0; i < path.size(); ++i) {
                    System.out.print(path.get(i).getLabel());
                    if (i != path.size() - 1) {
                        System.out.print("-" + transitionPath.get(i).getCharacter() + "-> (");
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
