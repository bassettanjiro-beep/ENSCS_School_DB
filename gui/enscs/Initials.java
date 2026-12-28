package enscs;

import javax.swing.Icon;
import java.awt.*;
import java.util.Locale;
import static enscs.ui.Glass.*;

/** Deterministic, local avatars for people without profile pictures. */
final class Initials implements Icon {
    private static final int[] TONES={0xFCE289,0xE4DFD2,0xDBE2E4,0xF4D7B7,0xE0E2C9};
    private final String text;
    private final int size;
    private final Color tone;
    Initials(String name,int size) {
        String[] words=name.strip().split("[ _]+");
        text=words[0].isEmpty()?"":(words[0].substring(0,1)+
            (words.length>1?words[words.length-1].substring(0,1):"")).toUpperCase(Locale.ROOT);
        this.size=size;tone=new Color(TONES[Math.floorMod(name.hashCode(),TONES.length)]);
    }
    public int getIconWidth(){return size;}
    public int getIconHeight(){return size;}
    public void paintIcon(Component c,Graphics graphics,int x,int y) {
        Graphics2D g=enscs.ui.Glass.graphics(graphics);
        g.setColor(tone);g.fillOval(x,y,size,size);g.setColor(INK);g.setFont(font(size/3+1,true));
        FontMetrics fm=g.getFontMetrics();
        g.drawString(text,x+(size-fm.stringWidth(text))/2,y+(size+fm.getAscent()-fm.getDescent())/2);
        g.dispose();
    }
}
