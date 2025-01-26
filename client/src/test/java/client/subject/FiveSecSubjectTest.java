package client.subject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FiveSecSubjectTest {

    FiveSecSubject sut;



    @BeforeEach
    void setUp() {
        sut = new FiveSecSubject();
    }

    @Test
    void threadFunctionalityTest() throws InterruptedException {
        AtomicBoolean bool = new AtomicBoolean(false);
        sut.addObserver(() -> bool.set(true));
        sut.start();
        Thread.sleep(6000);
        assertTrue(bool.get());
        sut.stop();
    }
}