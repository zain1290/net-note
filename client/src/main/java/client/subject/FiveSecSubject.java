package client.subject;

import client.observer.FiveSecObserver;

import java.util.ArrayList;
import java.util.List;

/**
 * Instances of this class call the {@code onFiveSec()} methods of all members of their {@code observerList},
 * after {@code start()} has been run.
 */
public class FiveSecSubject {
    private List<FiveSecObserver> observerList = new ArrayList<>();

    /**
     * Parameterless constructor for {@code FiveSecSubject}.
     */
    public FiveSecSubject() {}

    /**
     * Constructor for {@code FiveSecSubject}.
     * @param observerList a list of observers of this class. All must implement the
     * {@code FiveSecObserver} interface.
     */
    public FiveSecSubject(List<FiveSecObserver> observerList) {
        this.observerList = observerList;
    }

    /**
     * Starts a new virtual {@code Thread} that calls the {@code onFiveSec()} methods of
     * the members of the {@code observerList} every 5000 milliseconds.
     */
    public void start() {
        Thread.ofVirtual().start(() -> {
            while (true) {
                try {
                    Thread.sleep(5000);
                    notifyObservers();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }

    /**
     * Calls the {@code onFiveSec} methods of all members of the {@code observerList}.
     */
    private void notifyObservers() {
        for (FiveSecObserver observer : observerList) {
            observer.onFiveSec();
        }
    }
}
