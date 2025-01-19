package client.subject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Instances of this class call the {@code run()} methods of all members of their {@code observerList},
 * after {@code start()} has been run.
 */
public class FiveSecSubject {
    private volatile List<Runnable> observerList = new ArrayList<>();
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
     * {@code Runnable} interface.
     */
    public FiveSecSubject(List<Runnable> observerList) {
        this.observerList = observerList;
    }

    /**
     * Constructor for {@code FiveSecSubject}.
     * @param observers any amount of {@code Runnable}s.
     */
    public FiveSecSubject(Runnable... observers) {
        this.observerList.addAll(Arrays.asList(observers));
    }

    /**
     * Starts a new virtual {@code Thread} that calls the {@code run()} methods of
     * the members of the {@code observerList} every 5000 milliseconds.
     */
    public void start() {
        t = Thread.ofVirtual().start(() -> {
            while (!Thread.interrupted()) {
                try {
                    Thread.sleep(5000);
                    notifyObservers();
                } catch (InterruptedException e) {
                    e.getStackTrace();
                }
            }
        });
    }

    /**
     * Stops the regular calling of the {@code run} methods.
     */
    public void stop() {
        t.interrupt();
    }

    /**
     * Calls the {@code run} methods of all members of the {@code observerList}.
     */
    private void notifyObservers() {
        for (Runnable observer : observerList) {
            observer.run();
        }
    }

    /**
     * Getter for the {@code observerList}.
     * @return The {@code List} of {@code Runnable}s.
     */
    public List<Runnable> getObserverList() {
        return observerList;
    }

    /**
     * Setter for the {@code observerList}.
     * @param observerList The new {@code List} of observers.
     */
    public void setObserverList(List<Runnable> observerList) {
        this.observerList = observerList;
    }

    /**
     * Adds a {@code Runnable} to the {@code observerList}.
     * @param o The {@code Runnable} to be added.
     */
    public void addObserver(Runnable o) {
        observerList.add(o);
    }

    /**
     * Removes a {@code Runnable} from the {@code observerList}.
     * @param o The {@code Runnable} to be removed.
     */
    public void removeObserver(Runnable o) {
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
