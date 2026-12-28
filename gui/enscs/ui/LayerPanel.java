package enscs.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Cache the static artwork underneath Swing controls. Only the texture stretches
 * while resizing. The controls always use their real layout and device scale.
 */
abstract class LayerPanel extends JPanel {
    private BufferedImage layer;
    private int requestedWidth,requestedHeight;
    private final Timer settled=new Timer(100,e->{
        layer=null;
        repaint();
    });

    LayerPanel(LayoutManager layout,boolean opaque) {
        super(layout);
        setOpaque(opaque);
        settled.setRepeats(false);
    }

    protected abstract void paintLayer(Graphics2D g,int width,int height);

    @Override protected final void paintComponent(Graphics graphics) {
        int w=getWidth(),h=getHeight();
        if(w<1 || h<1)return;
        Graphics2D g=(Graphics2D)graphics;
        if(isPaintingForPrint()) {
            // Printing and high resolution exports should always use vector artwork.
            Graphics2D copy=Glass.graphics(g);
            paintLayer(copy,w,h);
            copy.dispose();
            return;
        }
        // Limit large textures on HiDPI monitors. Text and controls stay native.
        double scale=Math.min(g.getTransform().getScaleX(),Math.sqrt(3_000_000.0/w/h));
        int pw=Math.max(1,(int)Math.round(w*scale)),ph=Math.max(1,(int)Math.round(h*scale));
        if(layer==null) {
            layer=new BufferedImage(pw,ph,isOpaque()?BufferedImage.TYPE_INT_RGB:BufferedImage.TYPE_INT_ARGB_PRE);
            Graphics2D canvas=layer.createGraphics();
            canvas.scale((double)pw/w,(double)ph/h);
            canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            canvas.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_PURE);
            paintLayer(canvas,w,h);
            canvas.dispose();
        } else if(pw!=requestedWidth || ph!=requestedHeight) {
            if(pw!=layer.getWidth() || ph!=layer.getHeight())settled.restart();
            else settled.stop();
        }
        requestedWidth=pw;
        requestedHeight=ph;
        g.drawImage(layer,0,0,w,h,null);
    }

    @Override public void removeNotify() {
        settled.stop();
        layer=null;
        super.removeNotify();
    }
}
