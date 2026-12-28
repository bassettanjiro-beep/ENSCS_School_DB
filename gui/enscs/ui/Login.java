package enscs.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.*;
import static enscs.ui.Glass.*;
import static enscs.ui.Glass.Style.*;

/** The sign-in view exposes only the credentials and the sign-in event. */
public final class Login extends Backdrop {
    public final JTextField user=new JTextField();
    public final JPasswordField pass=new JPasswordField();
    public final JLabel error=label(" ",13,true,RED);
    public final JButton submit;

    public Login(Runnable signIn) {
        super(new GridBagLayout());
        GridBagConstraints c=new GridBagConstraints();
        c.insets=new Insets(0,0,0,76);
        JPanel mast=panel(new BorderLayout(0,16));
        mast.setPreferredSize(new Dimension(415,458));
        JPanel intro=panel(new BorderLayout(0,6));
        intro.add(brand(),BorderLayout.NORTH);
        JLabel title=label("School records",54,true,INK);
        title.setBorder(new EmptyBorder(22,0,0,0));intro.add(title);
        intro.add(label("National School of Cyber Security",18,false,SUB),BorderLayout.SOUTH);
        mast.add(intro,BorderLayout.NORTH);mast.add(new StackArt());
        add(mast,c);
        Card form=new Card(new GridBagLayout(),Finish.FROST,36);
        form.setBorder(new EmptyBorder(48,44,52,44));
        c.insets=new Insets(0,0,0,0);add(form,c);
        c.fill=GridBagConstraints.HORIZONTAL;c.gridx=0;
        c.weightx=1;c.gridy=0;
        c.ipadx=0;
        form.add(label("Welcome back",34,true,INK),c);
        c.insets=new Insets(7,0,12,0);c.gridy++;
        form.add(label("Sign in to your ENSCS account.",15,false,SUB),c);
        JPanel username=field(user,Symbol.USER,"Enter your username");
        JPanel password=field(pass,Symbol.LOCK,"Enter your password");
        char hidden=pass.getEchoChar();
        Pill toggle=new Pill("",Symbol.EYE,CLEAR,null);
        toggle.setToolTipText("Show password");
        toggle.getAccessibleContext().setAccessibleName("Show password");
        toggle.setBorder(pad(7,5));
        toggle.addActionListener(e->{
            boolean show=pass.echoCharIsSet();
            pass.setEchoChar(show?(char)0:hidden);toggle.setIcon(show?Symbol.HIDE:Symbol.EYE);
            toggle.setToolTipText(show?"Hide password":"Show password");
            toggle.getAccessibleContext().setAccessibleName(toggle.getToolTipText());
        });
        password.add(toggle,BorderLayout.EAST);
        for(JPanel p:new JPanel[]{username,password}) {
            JLabel l=label(p==username?"Username":"Password",14,true,INK);
            l.setLabelFor(p==username?user:pass);
            c.insets=new Insets(19,0,8,0);c.gridy++;form.add(l,c);
            c.insets=new Insets(0,0,0,0);c.gridy++;
            p.setPreferredSize(new Dimension(358,51));form.add(p,c);
        }
        error.setPreferredSize(new Dimension(358,40));c.gridy++;form.add(error,c);
        submit=new Pill("Sign in",Symbol.ARROW,DARK,signIn);
        submit.setFont(font(15,true));submit.setHorizontalTextPosition(SwingConstants.LEFT);
        submit.setPreferredSize(new Dimension(358,50));c.gridy++;form.add(submit,c);
        user.addActionListener(e->pass.requestFocusInWindow());
        pass.addActionListener(e->submit.doClick());
    }

    /** Layered glass tiles echo the ENSCS mark. Drawn as projected, rounded squares. */
    private static final class StackArt extends JComponent {
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g=Glass.graphics(graphics);
            g.scale(getWidth()/415.,getHeight()/285.);
            g.translate(201,137);
            g.scale(.94,.94);
            g.scale(1,.2);
            glow(g,5,573,177,new Color(103,71,0,112));
            g.scale(1,1/.2);
            for(int i=0;i<2;i++){
                g.rotate(-.16);
                g.setColor(alpha(WHITE,172));g.setStroke(new BasicStroke(1.3f));
                g.drawOval(-198,-82,396,164);
                g.setColor(i==0?INK:new Color(0xFFCE35));g.fillOval(i==0?187:-197,10,10,10);
            }
            g.rotate(.32);
            for(int i=2;i>=0;i--) {
                Graphics2D layer=Glass.graphics(g);
                layer.translate(0,(i-1)*54);
                layer.scale(1,.51);
                layer.rotate(Math.PI/4);
                Color a=i==2?new Color(0x666760):i==1?new Color(0xFFEF94):alpha(WHITE,216);
                Color b=i==2?new Color(0x191A1A):i==1?new Color(0xFFC624):new Color(255,245,190,74);
                for(int y=19;y>=0;y--) {
                    layer.setPaint(new GradientPaint(-96,0,y==0?a:b,98,0,y==0?b:a));
                    layer.fillRoundRect(-99+y,-99+y,198,198,43,43);
                }
                layer.setStroke(new BasicStroke(2.3f));
                layer.setColor(alpha(WHITE,i==2?95:238));layer.drawRoundRect(-99,-99,198,198,43,43);
                if(i==0) {
                    layer.setColor(alpha(WHITE,165));
                    layer.drawRoundRect(-93,-93,186,186,36,36);
                    layer.rotate(-Math.PI/4);
                    layer.scale(1,1/.51);
                    Symbol.CAP.draw(layer,-32,-32,64,INK);
                }
                layer.dispose();
            }
            g.dispose();
        }
    }
}
