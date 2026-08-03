import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import scheduling.TiredExecutor;

public class TiredExecutorTest {

    @Test
    public void getWorkerReportTest() {
        TiredExecutor ex = new TiredExecutor(3);
        String report = ex.getWorkerReport();

        assertTrue(report != null);
        assertTrue(!report.isEmpty());
        assertTrue(report.contains("Worker 0"));
        assertTrue(report.contains("Worker 1"));
        assertTrue(report.contains("Worker 2"));
    }

    @Test
    public void ConstructorTest() {
        TiredExecutor ex = new TiredExecutor(2);
        String report = ex.getWorkerReport();

        assertTrue(report.contains("Worker 0"));
        assertTrue(report.contains("Worker 1"));
    }

    @Test
    public void submitAllTest() {
        TiredExecutor ex = new TiredExecutor(2);
        AtomicBoolean s = new AtomicBoolean(false);

        Runnable wrapped = () -> {
            s.set(true);
        };

        List<Runnable> tasks = new ArrayList<>();
        tasks.add(wrapped);
        try {
            ex.submitAll(tasks);
        } catch (InterruptedException e) {
        }
        assertTrue(s.get());
    }

}
