package client.subject;

import client.observer.FiveSecObserver;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Instances of this class call the {@code onFiveSec()} methods of all members of their {@code observerList},
 * after {@code start()} has been run.
 */
public class FiveSecSubject {
    private List<FiveSecObserver> observerList = new ArrayList<>();
    private Thread t;

    /**
     * Parameterless constructor for {@code FiveSecSubject}.
     */
    public FiveSecSubject() {
        // Empty
    }

    /**
     * Constructor for {@code FiveSecSubject}.
     * @param observerList a list of observers of this class. All must implement the
     * {@code FiveSecObserver} interface. The executing thread is started.
     */
    public FiveSecSubject(List<FiveSecObserver> observerList) {
        this.observerList = observerList;
        this.start();
    }

    /**
     * Constructor for {@code FiveSecSubject}.
     * @param observers any amount of {@code FiveSecObservers}. The executing thread
     * is started.
     */
    public FiveSecSubject(FiveSecObserver... observers) {
        this.observerList.addAll(Arrays.asList(observers));
        this.start();
    }

    /**
     * Starts a new virtual {@code Thread} that calls the {@code onFiveSec()} methods of
     * the members of the {@code observerList} every 5000 milliseconds.
     */
    public void start() {
        if (t != null) {
            throw new IllegalStateException("Thread already started");
        }
        t = Thread.ofVirtual().start(() -> {
            while (!Thread.interrupted()) {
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
     * Stops the regular calling of the {@code onFiveSec} methods.
     */
    public void stop() {
        t.interrupt();
    }

    /**
     * Calls the {@code onFiveSec} methods of all members of the {@code observerList}.
     */
    private void notifyObservers() {
        for (FiveSecObserver observer : observerList) {
            observer.onFiveSec();
        }
    }

    /**
     * Getter for the {@code observerList}.
     * @return The {@code List} of {@code FiveSecObservers}.
     */
    public List<FiveSecObserver> getObserverList() {
        return observerList;
    }

    /**
     * Setter for the {@code observerList}.
     * @param observerList The new {@code List} of observers.
     */
    public void setObserverList(List<FiveSecObserver> observerList) {
        this.observerList = observerList;
    }

    /**
     * Adds a {@code FiveSecObserver} to the {@code observerList}.
     * @param o The {@code FiveSecObserver} to be added.
     */
    public void addObserver(FiveSecObserver o) {
        observerList.add(o);
    }

    /**
     * Removes a {@code FiveSecObserver} from the {@code observerList}.
     * @param o The {@code FiveSecObserver} to be removed.
     */
    public void removeObserver(FiveSecObserver o) {
        observerList.remove(o);
    }

    /**
     * Compares self with another object.
     * @param o Object to compare to.
     * @return {@code true} iff
     * the object is an instance of the same class and
     * the object has an identical list of observers.
     * Returns {@code false} otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FiveSecSubject that = (FiveSecSubject) o;
        return Objects.equals(observerList, that.observerList);
    }

    /**
     * Generates a hashcode. The parallel {@code Thread} is ignored in generation.
     * @return A hashcode.
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(observerList);
    }
}
