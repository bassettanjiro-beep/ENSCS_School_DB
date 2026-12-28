package enscs;

import javax.swing.SwingUtilities;
import java.util.concurrent.*;
import java.util.function.Consumer;

/**
 * One queue per window, matching the lifetime of its single JDBC connection.
 * The EDT owns submissions. Rapid navigation supersedes older page reads,
 * while login, edits, saves and logout always finish in order.
 */
final class DbTasks implements AutoCloseable {
    private final ExecutorService worker=Executors.newSingleThreadExecutor(r->{
        Thread thread=new Thread(r,"ENSCS database");
        thread.setDaemon(true);
        return thread;
    });
    private volatile long revision;

    <T> void read(Callable<T> job, Consumer<T> success, Consumer<Exception> failure) {
        submit(job,success,failure,true);
    }
    <T> void action(Callable<T> job, Consumer<T> success, Consumer<Exception> failure) {
        submit(job,success,failure,false);
    }
    private <T> void submit(Callable<T> job, Consumer<T> success, Consumer<Exception> failure,
                            boolean replaceable) {
        long request=++revision;
        worker.execute(()->{
            if(replaceable && request!=revision)return;
            Runnable deliver;
            try {
                T result=job.call();
                deliver=()->success.accept(result);
            } catch(Exception error) {
                deliver=()->failure.accept(error);
            }
            Runnable callback=deliver;
            SwingUtilities.invokeLater(()->{
                if(!replaceable || request==revision)callback.run();
            });
        });
    }
    @Override public void close(){
        revision++;
        worker.shutdown();
    }
}
