package enscs.ui;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.Icon;

/** Small vector icons. Coordinates are in a 24-unit square, independent of display scale. */
public enum Symbol implements Icon {
    USER, PEOPLE, BOOK, CLASS, FILE, CALENDAR, CLOCK, SEARCH, PLUS, EDIT, DELETE,
    REFRESH, EXIT, DOWN, RIGHT, LEFT, OPEN, LOCK, EYE, HIDE, ARROW, CLOSE, CAP;

    public int getIconWidth() { return 18; }
    public int getIconHeight() { return 18; }
    public void paintIcon(Component c,Graphics g,int x,int y) {
        draw(g,x,y,18,c.getForeground());
    }
    public void draw(Graphics graphics,int x,int y,int size,Color color) {
        Graphics2D g=Glass.graphics(graphics);
        g.translate(x,y);
        g.scale(size/24.0,size/24.0);
        g.setColor(color);
        g.setStroke(new BasicStroke(1.7f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        switch(this) {
            case USER -> { g.drawOval(8,3,8,8); g.drawArc(4,14,16,13,0,180); }
            case PEOPLE -> {
                g.drawOval(5,4,7,7);g.drawArc(2,14,13,12,0,180);
                g.drawArc(12,4,7,7,-90,180);g.drawArc(12,14,10,12,0,85);
            }
            case CAP -> {
                line(g,2,9,12,4,22,9,12,14,2,9); line(g,6,11,6,17,12,20,18,17,18,11);
                line(g,22,9,22,16);
            }
            case BOOK -> {
                line(g,12,6,8,4,2,4,2,18,8,18,12,20,16,18,22,18,22,4,16,4,12,6,12,20);
            }
            case CLASS -> {
                g.drawRoundRect(3,3,18,14,3,3);line(g,12,17,12,21);line(g,8,21,16,21);
                line(g,7,8,17,8);line(g,7,12,13,12);
            }
            case FILE -> {
                line(g,5,3,14,3,19,8,19,21,5,21,5,3);line(g,14,3,14,8,19,8);
                line(g,9,12,15,12);line(g,9,16,13,16);
            }
            case CALENDAR -> {
                g.drawRoundRect(3,5,18,16,4,4);line(g,7,3,7,7);line(g,17,3,17,7);
                line(g,3,10,21,10);line(g,7,14,9,14);line(g,13,14,15,14);
            }
            case CLOCK -> { g.drawOval(3,3,18,18);line(g,12,7,12,12,16,14); }
            case SEARCH -> { g.drawOval(3,3,14,14);line(g,15,15,21,21); }
            case PLUS -> { line(g,12,4,12,20);line(g,4,12,20,12); }
            case EDIT -> { line(g,4,16,16,4,20,8,8,20,3,21,4,16);line(g,13,7,17,11); }
            case DELETE -> {
                line(g,3,6,21,6);line(g,9,6,9,3,15,3,15,6);line(g,5,6,6,21,18,21,19,6);
                line(g,10,10,10,17);line(g,14,10,14,17);
            }
            case REFRESH -> {
                g.drawArc(4,4,16,16,30,149);g.drawArc(4,4,16,16,210,149);
                line(g,20,4,20,9,15,9);line(g,4,20,4,15,9,15);
            }
            case EXIT -> {
                line(g,10,4,4,4,4,20,10,20);line(g,10,12,22,12);line(g,17,7,22,12,17,17);
            }
            case DOWN -> line(g,6,9,12,15,18,9);
            case RIGHT -> line(g,9,6,15,12,9,18);
            case LEFT -> line(g,15,6,9,12,15,18);
            case OPEN -> { line(g,5,19,19,5);line(g,7,5,19,5,19,17); }
            case LOCK -> { g.drawRoundRect(4,10,16,11,4,4);g.drawArc(7,2,10,14,0,180);line(g,12,14,12,17); }
            case EYE,HIDE -> {
                Path2D p=new Path2D.Double();
                p.moveTo(2,12);p.quadTo(12,-2,22,12);p.quadTo(12,26,2,12);g.draw(p);
                g.drawOval(9,9,6,6);
                if(this==HIDE)line(g,3,3,21,21);
            }
            case ARROW -> { line(g,3,12,21,12);line(g,14,5,21,12,14,19); }
            case CLOSE -> { line(g,6,6,18,18);line(g,18,6,6,18); }
        }
        g.dispose();
    }
    private static void line(Graphics2D g,int... points) {
        Path2D p=new Path2D.Float();
        p.moveTo(points[0],points[1]);
        for(int i=2;i<points.length;i+=2)p.lineTo(points[i],points[i+1]);
        g.draw(p);
    }
}
