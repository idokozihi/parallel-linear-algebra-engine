import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import scheduling.TiredThread;

public class TiredThreadTest {

    @Test
    public void newTaskTest() throws InterruptedException {
        TiredThread T = new TiredThread(1, 0);
        T.start();

        AtomicBoolean s = new AtomicBoolean(false);
        Runnable wrapped = () -> {
            s.set(true);
        };

        T.newTask(wrapped);
        while (T.hasPendingTask()) {
        }
        T.shutdown();
        try {
            T.join();
        } catch (InterruptedException e) {
        }

        assertTrue(s.get());
    }

    @Test
    public void shutDownTest() {
        TiredThread T = new TiredThread(1, 0);
        T.start();
        T.shutdown();
        try {
            T.join();
        } catch (InterruptedException e) {
        }
        assertTrue(!T.isAlive());
    }

    @Test
    public void runTest() throws InterruptedException {
        TiredThread T = new TiredThread(1, 0);
        T.start();
        AtomicBoolean s = new AtomicBoolean(false);
        Runnable wrapped = () -> {
            s.set(true);
        };

        T.newTask(wrapped);
        while (T.hasPendingTask()) {
        }
        T.shutdown();
        try {
            T.join();
        } catch (InterruptedException e) {
        }

        assertTrue(s.get());
        assertTrue(T.getTimeUsed() > 0);
        assertTrue(T.getTimeIdle() > 0);
        assertTrue(!T.isBusy());
    }

    @Test
    public void compareToTest() throws InterruptedException {
        TiredThread TA = new TiredThread(1, 2);
        TiredThread TB = new TiredThread(2, 4);
        TB.start();

        AtomicBoolean s = new AtomicBoolean(false);
        Runnable wrapped = () -> {
            s.set(true);
        };

        TB.newTask(wrapped);
        while (TB.hasPendingTask()) {
        }
        TB.shutdown();
        try {
            TB.join();
        } catch (InterruptedException e) {
        }

        int res = TA.compareTo(TB);

        assertTrue(res < 0);
    }

}
