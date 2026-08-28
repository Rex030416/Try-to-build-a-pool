
import java.util.*;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;

public class ThreadPool {
    private final BlockingDeque<Runnable> taskQueue;
    private final Object lifeCycleLock=new Object();
    //private final int workerCount;
    private volatile boolean shutdown;
    private static final Runnable STOP_TASK=()->{};
    private final List<Thread> workers=new ArrayList<>();
    private volatile boolean stopNow;


    public ThreadPool(int workerCount, int queueCapacity){

        this.taskQueue=new LinkedBlockingDeque<>(queueCapacity);

        if(workerCount<=0){
            throw new IllegalArgumentException("workerCount must >0 ");
        }
        if(queueCapacity<=0){
            throw new IllegalArgumentException("queueCapacity must >0 ");
        }

        //this.workerCount=workerCount;
        for(int i=0;i<workerCount;i++){
            Thread worker=new Thread(
                    new Worker(),
                    "my-pool-worker"+i
            );


            workers.add(worker);
            worker.start();


        }
    }


    public void execute(Runnable task){
        if(task==null){
            throw new IllegalArgumentException("Task must not be null");
        }

        synchronized (lifeCycleLock) {
            if (shutdown) {
                throw new IllegalStateException("ThreadPool has been shutdown");
            }

            if(!taskQueue.offer(task)){
                throw new IllegalStateException("This Task Queue is full");
            }
        }


    }

    private class Worker implements Runnable{

        @Override
        public void run(){
            while(!stopNow&&(!shutdown||!taskQueue.isEmpty())){
                try{

                    Runnable task=taskQueue.poll(100, TimeUnit.MILLISECONDS);
                    if(task!=null){
                        task.run();
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }catch (RuntimeException e){
                    e.printStackTrace();
                }

            }
        }

    }

    public void shutdown(){
        synchronized (lifeCycleLock){
            if(shutdown){
                return;
            }
            shutdown=true;


        }

    }


    public List<Runnable> shutdownNow() {
        List<Runnable> unexecutedTasks = new ArrayList<>();

        synchronized (lifeCycleLock) {
            if (stopNow) {
                return unexecutedTasks;
            }

            shutdown = true;
            stopNow = true;

            taskQueue.drainTo(unexecutedTasks);


        }

        for (Thread worker : workers) {
            worker.interrupt();
        }

        return unexecutedTasks;
    }

    public void awaitTermination() throws InterruptedException{
        for(Thread worker:workers){
            worker.join();
        }
    }


}
