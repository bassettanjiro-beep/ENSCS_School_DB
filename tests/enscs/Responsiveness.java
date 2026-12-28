package enscs;

import enscs.ui.Glass;
import java.awt.*;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.*;

/** Exercises the real event queue without a display or a live database socket. */
public final class Responsiveness {
    private static void checkRequests() throws Exception {
        CountDownLatch reading=new CountDownLatch(1),release=new CountDownLatch(1);
        CompletableFuture<String> done=new CompletableFuture<>();
        List<String> delivered=new ArrayList<>();
        AtomicBoolean skippedRan=new AtomicBoolean();
        try(DbTasks tasks=new DbTasks()) {
            SwingUtilities.invokeAndWait(()->tasks.read(()->{
                reading.countDown();
                release.await(5,TimeUnit.SECONDS);
                return "old page";
            },delivered::add,done::completeExceptionally));
            Verify.require(reading.await(5,TimeUnit.SECONDS),"first query started");
            SwingUtilities.invokeAndWait(()->{
                tasks.read(()->{skippedRan.set(true);return "queued page";},delivered::add,done::completeExceptionally);
                tasks.action(()->"save",delivered::add,done::completeExceptionally);
                tasks.read(()->"last page",value->{
                    if(SwingUtilities.isEventDispatchThread())done.complete(value);
                    else done.completeExceptionally(new AssertionError("callback outside EDT"));
                },done::completeExceptionally);
                release.countDown();
            });
            Verify.require(done.get(5,TimeUnit.SECONDS).equals("last page"),"latest query");
            Verify.require(!skippedRan.get() && delivered.equals(List.of("save")),"ignore stale reads and retain writes");
        } finally {release.countDown();}
    }

    private static void wheel(JScrollPane pane,double rotation,int modifiers) {
        pane.dispatchEvent(new MouseWheelEvent(pane,MouseWheelEvent.MOUSE_WHEEL,System.currentTimeMillis(),
            modifiers,10,10,10,10,0,false,MouseWheelEvent.WHEEL_UNIT_SCROLL,3,(int)rotation,rotation));
    }
    private static void checkScroll() throws Exception {
        var finish=new CompletableFuture<Integer>();
        SwingUtilities.invokeAndWait(()->{
            JPanel content=new JPanel();
            content.setPreferredSize(new Dimension(1200,1500));
            JScrollPane pane=new JScrollPane(content);
            Glass.scroll(pane,false);
            pane.setSize(400,300);Verify.layout(pane);
            JScrollBar v=pane.getVerticalScrollBar(),h=pane.getHorizontalScrollBar();
            wheel(pane,0.5,MouseWheelEvent.SHIFT_DOWN_MASK);
            Verify.require(h.getValue()==24 && v.getValue()==0,"precision horizontal wheel");
            wheel(pane,1,0);wheel(pane,1,0);
            Verify.require(v.getValue()==0,"wheel movement spread across frames");
            Timer settled=new Timer(300,e->finish.complete(v.getValue()));
            settled.setRepeats(false);settled.start();
        });
        Verify.require(finish.get(5,TimeUnit.SECONDS)==96,"wheel notches accumulate");
    }
    public static void main(String[] args) throws Exception {
        checkRequests();
        if(!Boolean.getBoolean("enscs.reduceMotion"))checkScroll();
        System.out.println("Navigation, stale query suppression and scrolling checks passed.");
    }
}
