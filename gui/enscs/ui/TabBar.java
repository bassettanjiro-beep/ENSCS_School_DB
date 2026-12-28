package enscs.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import static enscs.ui.Glass.*;

/** The active highlight follows the user's current selection, even mid-transition. */
public final class TabBar extends Card {
    private final Timer frames=new Timer(15,e->advance());
    private Pill current;
    private long started;
    private int startX,startWidth;
    private final RoundRectangle2D.Float highlight=new RoundRectangle2D.Float();

    public TabBar(){super(new FlowLayout(FlowLayout.CENTER,1,0),Finish.MILK,30);}

    public void select(Pill tab) {
        if(current==tab)return;
        boolean animate=current!=null && Motion.enabled() && isShowing() && tab.getWidth()>0;
        if(animate) {
            startX=frames.isRunning()?Math.round(highlight.x):current.getX();
            startWidth=frames.isRunning()?Math.round(highlight.width):current.getWidth();
        }
        if(current!=null)current.setSelected(false);
        current=tab;
        current.setSelected(true);
        if(animate) {
            started=System.nanoTime();
            frames.start();advance();
        } else frames.stop();
    }

    private void advance() {
        float t=Motion.ease(started,165);
        int h=current.getHeight();
        highlight.setRoundRect(startX+(current.getX()-startX)*t,current.getY(),
            startWidth+(current.getWidth()-startWidth)*t,h,h,h);
        if(t>=1)frames.stop();
        repaint();
    }
    @Override protected void paintChildren(Graphics graphics) {
        if(!frames.isRunning() || isPaintingForPrint()) {
            super.paintChildren(graphics);
            return;
        }
        // Repaint only the tab strip. Clip the white text to the moving pill.
        Graphics2D g=Glass.graphics(graphics);
        g.setColor(EMERALD);g.fill(highlight);
        g.setColor(INK);paintLabels(g);
        g.clip(highlight);g.setColor(WHITE);paintLabels(g);
        g.dispose();
    }
    private void paintLabels(Graphics2D g) {
        for(Component child:getComponents()) {
            AbstractButton tab=(AbstractButton)child;
            g.setFont(tab.getFont());
            FontMetrics fm=g.getFontMetrics();
            g.drawString(tab.getText(),tab.getX()+(tab.getWidth()-fm.stringWidth(tab.getText()))/2,
                tab.getY()+(tab.getHeight()+fm.getAscent()-fm.getDescent())/2);
        }
    }
    @Override public void removeNotify(){frames.stop();super.removeNotify();}
}
