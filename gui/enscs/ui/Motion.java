package enscs.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/** Time-based easing keeps the same duration even when the EDT skips a frame. */
final class Motion {
    private Motion() {}
    static boolean enabled() {return !Boolean.getBoolean("enscs.reduceMotion");}
    static float ease(long started,int millis) {
        float remaining=Math.max(0,1-(System.nanoTime()-started)/(millis*1_000_000f));
        return 1-remaining*remaining*remaining;
    }
    private static int mix(int a,int b,float t){return Math.round(a+(b-a)*t);}
    static Color blend(Color a,Color b,float t) {
        return new Color(mix(a.getRed(),b.getRed(),t),mix(a.getGreen(),b.getGreen(),t),
            mix(a.getBlue(),b.getBlue(),t),mix(a.getAlpha(),b.getAlpha(),t));
    }

    static void smoothWheel(JScrollPane pane) {
        pane.setWheelScrollingEnabled(false);
        Wheel wheel=new Wheel(pane);
        pane.addMouseWheelListener(wheel);
        pane.addHierarchyListener(e->{
            if((e.getChangeFlags()&HierarchyEvent.SHOWING_CHANGED)!=0 && !pane.isShowing())wheel.stop();
        });
    }

    private static final class Wheel implements MouseWheelListener {
        private final JScrollPane pane;
        private final Timer timer=new Timer(15,e->step());
        private JScrollBar bar;
        private int start,end,last;
        private long started;
        Wheel(JScrollPane pane){this.pane=pane;}
        void stop(){timer.stop();bar=null;}

        @Override public void mouseWheelMoved(MouseWheelEvent e) {
            if(e.isConsumed() || !pane.isEnabled())return;
            JScrollBar axis=pane.getVerticalScrollBar();
            if(e.isShiftDown() || !axis.isVisible())axis=pane.getHorizontalScrollBar();
            if(!axis.isVisible() || axis.getValueIsAdjusting())return;
            double rotation=e.getPreciseWheelRotation();
            if(rotation==0)return;
            int direction=rotation>0?1:-1;
            int block=Math.max(1,axis.getBlockIncrement(direction));
            double pixels=e.getScrollType()==MouseWheelEvent.WHEEL_BLOCK_SCROLL
                ?block:(double)e.getScrollAmount()*axis.getUnitIncrement(direction);
            if(pixels<=0)return;
            int delta=direction*Math.max(1,(int)Math.round(Math.abs(rotation)*pixels));
            int current=axis.getValue();
            boolean extending=axis==bar && last==current && Integer.signum(end-current)==direction;
            // Preserve rapid wheel notches, but discard residual momentum on reversal.
            int origin=extending?end:current;
            int target=Math.max(axis.getMinimum(),Math.min(axis.getMaximum()-axis.getVisibleAmount(),origin+delta));
            e.consume();
            if(target==current){stop();return;}
            // Precision trackpads already deliver a stream of small, eased deltas.
            if(rotation!=Math.rint(rotation)) {
                stop();axis.setValue(target);return;
            }
            bar=axis;start=last=current;end=target;
            started=System.nanoTime();
            timer.start();
        }
        private void step() {
            if(bar==null || !bar.isVisible() || bar.getValueIsAdjusting() || bar.getValue()!=last) {
                stop();return;
            }
            last=mix(start,end,ease(started,135));
            bar.setValue(last);
            if(last==end)stop();
        }
    }
}
