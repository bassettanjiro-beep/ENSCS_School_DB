package enscs;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import static enscs.ui.Glass.*;
import static enscs.ui.Glass.Style.*;

/** Modal dialogs keep Swing keyboard navigation and the desktop window manager. */
final class Dialogs {
    private Dialogs() {}
    static JTextArea message(String text) {
        JTextArea content=new JTextArea(text,3,34);
        content.setEditable(false);content.setOpaque(false);content.setLineWrap(true);
        content.setWrapStyleWord(true);content.setFont(font(15,false));content.setForeground(INK);
        return content;
    }
    static JPanel content(String title,JComponent body,Pill confirm,boolean cancel,Runnable dismiss) {
        Backdrop backdrop=new Backdrop(new BorderLayout());backdrop.setBorder(pad(17,17));
        Card card=new Card(new BorderLayout(0,22));
        card.setBorder(new EmptyBorder(26,29,29,29));
        card.add(label(title,24,true,INK),BorderLayout.NORTH);card.add(body);
        JPanel actions=panel(new FlowLayout(FlowLayout.RIGHT,7,0));
        if(cancel)actions.add(new Pill("Cancel",null,LIGHT,dismiss));
        actions.add(confirm);card.add(actions,BorderLayout.SOUTH);
        backdrop.add(card);return backdrop;
    }
    static boolean show(JFrame owner,String title,JComponent body,String action,boolean cancel) {
        JDialog dialog=new JDialog(owner,title,true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        boolean[] result={false};
        Pill confirm=new Pill(action,null,action.equals("Delete")?DANGER:DARK,()->{
            result[0]=true;dialog.dispose();
        });
        dialog.setContentPane(content(title,body,confirm,cancel,dialog::dispose));
        if(!action.equals("Delete"))dialog.getRootPane().setDefaultButton(confirm);
        dialog.getRootPane().registerKeyboardAction(e->dialog.dispose(),KeyStroke.getKeyStroke("ESCAPE"),
            JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();dialog.setResizable(false);dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);return result[0];
    }
}
