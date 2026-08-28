
public class Main {
    public static void main (String[] args)throws InterruptedException {
        ThreadPool pool = new ThreadPool(2,2);
        System.out.println(Thread.currentThread().getName());
        for(int i=0;i<5;i++){
            int taskID=i;
            pool.execute(()->{
                System.out.println(
                        "Task taskID=" + taskID + ": "
                                + Thread.currentThread().getName()
                                + " processing"
                );
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                System.out.println("任务 " + taskID + " 完成");

            });
        }

        pool.shutdown();
        System.out.println("已调用shutdown");


        try {
            pool.execute(() -> System.out.println("不应执行"));
        } catch (IllegalStateException e) {
            System.out.println("关闭后拒绝新任务：" + e.getMessage());
        }

        pool.awaitTermination();
        System.out.println("线程池已完全关闭");


        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
    }
}