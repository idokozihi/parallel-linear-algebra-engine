package scheduling;

import java.util.concurrent.PriorityBlockingQueue;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class TiredExecutor {

    private final TiredThread[] workers;
    private final PriorityBlockingQueue<TiredThread> idleMinHeap = new PriorityBlockingQueue<>();
    private final AtomicInteger inFlight = new AtomicInteger(0);

    public TiredExecutor(int numThreads) {
        // TODO
        workers = new TiredThread[numThreads]; // placeholder
        for (int i = 0; i < numThreads; i++) {
            TiredThread t = new TiredThread(i, Math.random() + 0.5);
            idleMinHeap.add(t);
            workers[i] = t;
            t.start();
        }
    }

    public void submit(Runnable task) throws InterruptedException {
        // TODO
        TiredThread worker = idleMinHeap.take();
        inFlight.incrementAndGet();
        Runnable wrapped = () -> {
            try {
                task.run();
            } catch (Exception e) {
            } finally {
                taskFinished(worker);
            }
        };
        worker.newTask(wrapped);
    }


    public void taskFinished(TiredThread worker) {
        synchronized (inFlight) {
            inFlight.decrementAndGet();
            inFlight.notifyAll();
        }
        idleMinHeap.add(worker);
    }

    public void submitAll(Iterable<Runnable> tasks) throws InterruptedException {
        // TODO: submit tasks one by one and wait until all finish
        for (Runnable task : tasks) {
            submit(task);
        }
        synchronized (inFlight) {
            while (inFlight.get() > 0) {
                inFlight.wait(100);
            }
        }
    }

    public void shutdown() throws InterruptedException {
        // TODO

        for (TiredThread w : workers) {
            w.shutdown();
        }
        for (TiredThread w : workers) {
            w.join(1000);
            if(w.isAlive()){
                w.interrupt();
            }
        }

    }

     public synchronized String getWorkerReport() {
    //  TODO: return readable statistics for each worker
     String report = "";
     for (TiredThread w : workers) {
     report += "Worker " + w.getWorkerId()
    + ": timeUsed=" + w.getTimeUsed()
     + ", timeIdle=" + w.getTimeIdle()
     + ", fatigue=" + w.getFatigue()
    + "\n";
    }
      return report;
     }

   
}
