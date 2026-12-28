package enscs.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.Arrays;
import java.util.List;

/** Shared, dependency-free Swing styling for forms, dashboards and tables. */
public final class Glass {
    private Glass() {}
    // Ruby Emerald Harmony. Tints keep the glass translucent and the text readable.
    public static final Color RUBY=new Color(0xBB030C), SCARLET=new Color(0xC71622),
        EMERALD=new Color(0x006F59), JADE=new Color(0x258570), PEARL=new Color(0xFAF8F8),
        INK=new Color(0x102F2A), SUB=new Color(0x4B635E), WHITE=Color.WHITE,
        MINT=new Color(0xBDF5DF), SELECTED=new Color(0xBDE6DA), LINE=alpha(EMERALD,39);
    private static final List<String> FAMILIES=Arrays.asList(
        GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
    private static String family(String... names) {
        for(String name:names) if(FAMILIES.contains(name))return name;
        return Font.SANS_SERIF;
    }
    private static final String REGULAR=family("Inter","Segoe UI","Helvetica Neue","Arial"),
        MEDIUM=family("Inter Medium","Segoe UI Semibold",REGULAR),
        DISPLAY=family("Inter Display Medium","Inter Medium","Segoe UI Semibold",REGULAR);

    public static Font font(int size,boolean strong) {
        String face=size>=22?DISPLAY:strong?MEDIUM:REGULAR;
        return new Font(face,strong && face.equals(REGULAR)?Font.BOLD:Font.PLAIN,size);
    }
    public static Graphics2D graphics(Graphics g) {
        Graphics2D copy=(Graphics2D)g.create();
        copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        copy.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        copy.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_PURE);
        return copy;
    }
    public static Color alpha(Color c,int a) {return new Color(c.getRed(),c.getGreen(),c.getBlue(),a);}
    public static Border pad(int y,int x){return new EmptyBorder(y,x,y,x);}
    public static JLabel label(String text,int size,boolean bold,Color color) {
        JLabel l=new JLabel(text);l.setFont(font(size,bold));l.setForeground(color);return l;
    }
    public static JPanel panel(LayoutManager layout) {
        JPanel p=new JPanel(layout);p.setOpaque(false);return p;
    }
    public static JPanel row(int gap,Component... children) {
        JPanel p=panel(new FlowLayout(FlowLayout.LEFT,gap,0));
        for(Component child:children)p.add(child);
        return p;
    }

    public static JLabel brand() {
        JLabel l=label("ENSCS",24,true,INK);
        l.setIconTextGap(10);
        l.setIcon(new Icon() {
            public int getIconWidth(){return 35;}
            public int getIconHeight(){return 36;}
            public void paintIcon(Component c,Graphics graphics,int x,int y) {
                Graphics2D g=Glass.graphics(graphics);g.translate(x,y);
                for(int i=2;i>=0;i--) {
                    int top=i*8+1;
                    g.setColor(i==1?RUBY:EMERALD);
                    g.fillPolygon(new int[]{0,17,34,17},new int[]{top+8,top,top+8,top+16},4);
                }
                g.dispose();
            }
        });
        return l;
    }

    /** Paint smooth pools of light underneath translucent components. */
    public static void glow(Graphics2D g,float x,float y,float radius,Color color) {
        g.setPaint(new RadialGradientPaint(x,y,radius,new float[]{0,.5f,1},
            new Color[]{color,alpha(color,color.getAlpha()/2),alpha(color,0)}));
        g.fill(new Ellipse2D.Float(x-radius,y-radius,2*radius,2*radius));
    }
    public static class Backdrop extends LayerPanel {
        public Backdrop(LayoutManager layout){super(layout,true);}
        @Override protected void paintLayer(Graphics2D g,int w,int h) {
            g.setPaint(new GradientPaint(0,0,new Color(0xF5F7F6),w*.35f,h,PEARL));
            g.fillRect(0,0,w,h);
            glow(g,w*.03f,h*1.03f,w*.46f,alpha(SCARLET,65));
            glow(g,w*.62f,h*1.23f,w*.48f,alpha(JADE,76));
            glow(g,w*.99f,h*.26f,w*.44f,alpha(JADE,82));
            glow(g,w*.42f,h*.25f,w*.31f,alpha(WHITE,206));
            glow(g,w*.02f,h*.12f,w*.34f,alpha(JADE,31));
        }
    }

    public enum Finish { FROST, SMOKE, MILK }
    /** Translucent gradient body, fine reflective rim, and a soft ambient shadow. */
    public static class Card extends LayerPanel {
        private final Finish finish;
        private final int radius;
        public Card(LayoutManager layout,Finish finish,int radius) {
            super(layout,false);this.finish=finish;this.radius=radius;
        }
        public Card(LayoutManager layout) {this(layout,Finish.FROST,27);}
        @Override protected void paintLayer(Graphics2D g,int w,int h) {
            int arc=radius*2;
            boolean dark=finish==Finish.SMOKE;
            for(int i=1;i<=4;i++) {
                g.setColor(alpha(INK,5));
                g.fillRoundRect(5-i,6-i,w-10+i*2,h-12+i*2,arc,arc);
            }
            Shape body=new RoundRectangle2D.Float(3.5f,2.5f,w-7,h-9,arc,arc);
            Color top=dark?alpha(EMERALD,254):alpha(WHITE,finish==Finish.MILK?238:176);
            Color bottom=dark?new Color(0x003D35):alpha(PEARL,finish==Finish.MILK?218:160);
            g.setPaint(new GradientPaint(w*.15f,0,top,w*.8f,h,bottom));g.fill(body);
            Shape old=g.getClip();g.clip(body);
            if(dark) {
                glow(g,w*.72f,-6,w*.47f,alpha(MINT,58));
                glow(g,w*.22f,h*1.08f,w*.5f,alpha(JADE,98));
            } else {
                glow(g,w*.16f,0,Math.max(1,w*.4f),alpha(WHITE,133));
            }
            if(finish!=Finish.MILK) {
                // A band of reflected light on the top edge of the glass.
                Graphics2D shine=(Graphics2D)g.create();
                shine.translate(w*.72,3);
                shine.scale(1,.28);
                glow(shine,0,0,Math.max(1,Math.min(w*.45f,190)),alpha(WHITE,dark?76:140));
                glow(shine,0,0,Math.max(1,Math.min(w*.22f,96)),alpha(WHITE,dark?104:176));
                shine.dispose();
                g.setPaint(new GradientPaint(0,0,alpha(WHITE,dark?25:44),0,h*.5f,alpha(WHITE,0)));
                g.fill(body);
            }
            g.setClip(old);
            g.setPaint(new GradientPaint(0,0,alpha(WHITE,dark?115:254),w*.45f,h,alpha(WHITE,dark?24:140)));
            g.setStroke(new BasicStroke(1.35f));g.draw(body);
            if(finish!=Finish.MILK) {
                g.setPaint(new RadialGradientPaint(w*.72f,3,Math.max(1,w*.3f),
                    new float[]{0,1},new Color[]{WHITE,alpha(WHITE,0)}));
                g.setStroke(new BasicStroke(2.1f));g.draw(body);
            }
        }
    }

    public enum Style { DARK, CLEAR, LIGHT, ACCENT, DANGER, GHOST }
    public static class Pill extends JButton {
        private final Style style;
        private final Timer fade=new Timer(15,e->advanceHover());
        private boolean hovered;
        private float hover,from;
        private long started;
        public Pill(String text,Symbol icon,Style style,Runnable action) {
            super(text,icon);this.style=style;
            setFont(font(13,true));setIconTextGap(7);
            setContentAreaFilled(false);setFocusPainted(false);setOpaque(false);
            setBorder(pad(10,text.isEmpty()?10:16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setRolloverEnabled(true);
            getModel().addChangeListener(e->{
                boolean next=getModel().isRollover()&&isEnabled();
                if(next==hovered)return;
                hovered=next;
                if(!isShowing() || !Motion.enabled() || !isEnabled()) {
                    fade.stop();
                    hover=next?1:0;
                    return;
                }
                from=hover;
                started=System.nanoTime();
                fade.start();
            });
            if(action!=null)addActionListener(e->action.run());
        }
        private void advanceHover() {
            float progress=Motion.ease(started,115);
            hover=from+((hovered?1:0)-from)*progress;
            if(progress>=1)fade.stop();
            repaint();
        }
        @Override public void removeNotify() {
            fade.stop();hovered=false;hover=0;
            super.removeNotify();
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g=Glass.graphics(graphics);
            int w=getWidth(),h=getHeight();
            boolean dark=isSelected()||style==Style.DARK,ghost=style==Style.GHOST;
            Color base=dark?EMERALD:switch(style) {
                case ACCENT -> RUBY;
                case DANGER,LIGHT -> alpha(WHITE,185);
                case GHOST -> alpha(WHITE,28);
                default -> alpha(WHITE,0);
            };
            if(hover>0) {
                Color tint=dark?JADE:ghost?alpha(WHITE,60):style==Style.ACCENT?SCARLET:WHITE;
                base=Motion.blend(base,tint,hover);
            }
            if(getModel().isPressed())base=dark?INK:style==Style.ACCENT?RUBY:ghost?alpha(INK,145):SELECTED;
            Color fg=dark||ghost||style==Style.ACCENT?WHITE:style==Style.DANGER?RUBY:INK;
            if(!isEnabled()){base=alpha(base,85);fg=new Color(0x75847F);}
            g.setColor(base);g.fillRoundRect(0,0,w,h,h,h);
            if(hasFocus() || ghost || style==Style.LIGHT || style==Style.DANGER) {
                g.setColor(hasFocus()?(dark||ghost||style==Style.ACCENT?MINT:JADE):ghost?alpha(WHITE,64):LINE);
                g.setStroke(new BasicStroke(hasFocus()?2:1));
                g.drawRoundRect(1,1,w-2,h-2,h,h);
            }
            // Keep disabled icons and text legible on a translucent surface.
            String text=getText();
            Icon icon=getIcon();
            FontMetrics fm=g.getFontMetrics(getFont());
            int tw=fm.stringWidth(text),iw=icon==null?0:icon.getIconWidth();
            int gap=iw==0 || tw==0?0:getIconTextGap();
            int x=(w-iw-gap-tw)/2;
            boolean after=getHorizontalTextPosition()==SwingConstants.LEFT;
            if(icon instanceof Symbol symbol)symbol.draw(g,x+(after?tw+gap:0),(h-iw)/2,iw,fg);
            g.setColor(fg);g.setFont(getFont());
            g.drawString(text,x+(after?0:iw+gap),(h+fm.getAscent()-fm.getDescent())/2);
            g.dispose();
        }
    }
    public static Pill iconButton(Symbol icon,String tip,Style style,Runnable action) {
        Pill b=new Pill("",icon,style,action);b.setToolTipText(tip);
        b.getAccessibleContext().setAccessibleName(tip);return b;
    }
    public static JPanel field(JTextField input,Symbol icon,String hint) {
        input.setBorder(null);input.setOpaque(false);input.setFont(font(14,false));input.setForeground(INK);
        input.setSelectionColor(SELECTED);input.setSelectedTextColor(INK);
        JPanel p=new JPanel(new BorderLayout(9,0)) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g=Glass.graphics(graphics);
                surface(g,getWidth(),getHeight(),input.hasFocus());
                if(input.getDocument().getLength()==0 && !input.hasFocus()) {
                    g.setColor(SUB);g.setFont(input.getFont());
                    g.drawString(hint,input.getX()+1,(getHeight()+g.getFontMetrics().getAscent()-3)/2);
                }
                g.dispose();
            }
        };
        p.setBorder(pad(0,14));p.setOpaque(false);
        if(icon!=null){JLabel l=new JLabel(icon);l.setForeground(SUB);p.add(l,BorderLayout.WEST);}
        p.add(input);
        input.addFocusListener(new FocusAdapter(){
            public void focusGained(FocusEvent e){p.repaint();}
            public void focusLost(FocusEvent e){p.repaint();}
        });
        return p;
    }
    private static void surface(Graphics2D g,int w,int h,boolean focus) {
        int arc=Math.min(32,h);
        g.setColor(alpha(WHITE,196));g.fillRoundRect(1,1,w-2,h-2,arc,arc);
        g.setColor(focus?JADE:LINE);
        g.setStroke(new BasicStroke(focus?1.65f:1));
        g.drawRoundRect(1,1,w-2,h-2,arc,arc);
    }
    public static void combo(JComboBox<?> box,int width,int height) {
        box.setOpaque(false);box.setFont(font(13,true));box.setForeground(INK);
        box.setBackground(PEARL);box.setBorder(pad(1,7));
        box.setUI(new BasicComboBoxUI(){
            @Override protected JButton createArrowButton() {
                JButton b=new JButton(Symbol.DOWN);b.setBorder(null);b.setContentAreaFilled(false);
                b.setForeground(INK);b.setFocusable(false);return b;
            }
            @Override public void paintCurrentValueBackground(Graphics g,Rectangle r,boolean focus){}
            @Override public void paint(Graphics graphics,JComponent c) {
                Graphics2D g=Glass.graphics(graphics);
                surface(g,c.getWidth(),c.getHeight(),c.hasFocus());
                super.paint(g,c);g.dispose();
            }
        });
        box.setRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int i,boolean sel,boolean focus){
                super.getListCellRendererComponent(list,value,i,sel,focus);
                setOpaque(i>=0);setBorder(pad(i<0?0:8,8));
                setForeground(INK);setBackground(sel?SELECTED:PEARL);return this;
            }
        });
        box.setPreferredSize(new Dimension(width,height));
    }
    public static void scroll(JScrollPane pane,boolean dark) {
        pane.setBorder(null);pane.setOpaque(false);pane.getViewport().setOpaque(false);
        if(Motion.enabled())Motion.smoothWheel(pane);
        for(JScrollBar bar:List.of(pane.getVerticalScrollBar(),pane.getHorizontalScrollBar())) {
            bar.setOpaque(false);bar.setUnitIncrement(16);
            bar.setUI(new BasicScrollBarUI(){
                private JButton empty(){JButton b=new JButton();b.setPreferredSize(new Dimension());return b;}
                @Override protected JButton createDecreaseButton(int direction){return empty();}
                @Override protected JButton createIncreaseButton(int direction){return empty();}
                @Override protected void paintTrack(Graphics g,JComponent c,Rectangle r){}
                @Override protected void paintThumb(Graphics graphics,JComponent c,Rectangle r) {
                    Graphics2D g=Glass.graphics(graphics);
                    g.setColor(alpha(dark?WHITE:INK,isThumbRollover()?118:58));
                    g.fillRoundRect(r.x+3,r.y+3,r.width-6,r.height-6,8,8);g.dispose();
                }
            });
            bar.setPreferredSize(new Dimension(12,12));
        }
    }
}
