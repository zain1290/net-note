package client.subject;

import client.observer.FiveSecObserver;

import java.util.ArrayList;
import java.util.List;

public class FiveSecSubject {
    private List<FiveSecObserver> observerList = new ArrayList<>();

    public FiveSecSubject() {}

    public FiveSecSubject(List<FiveSecObserver> observerList) {
        this.observerList = observerList;
    }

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

    private void notifyObservers() {
        for (FiveSecObserver observer : observerList) {
            observer.onFiveSec();
        }
    }
}
