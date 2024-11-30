package client.observer;

/**
 * Interface for classes that need to do something every five seconds.
 * Use with the {@code FiveSecGenerator} class.
 */
public interface FiveSecObserver {

    /**
     * This method should be called every five seconds.
     */
    void onFiveSec();
}
