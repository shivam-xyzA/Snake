package snake;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;

public class ControlPanel extends JPanel {

    Color text_color = new Color(180, 245, 255);

    static int set_diff = 1;
    static String diffname = "MEDIUM";
    final Sounds sound;
    private Runnable menuPanel;

    JButton back_button,diff_button;

    public ControlPanel(int width,int height,Sounds sound,Runnable MenuButtonClick) {

        System.out.println("ControlPanel Constructor");
        setPreferredSize(new Dimension(width,height));

        this.menuPanel = MenuButtonClick;
        this.sound = sound;//defing Sound class object
        sound.effects_sound("appleBite.wav");

    }

    //Painting control panel
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setPaint(new GradientPaint(
                0, 0, new Color(20, 43, 50),       // #142B32, top
                0, getHeight(), new Color(11, 25, 31) // #0B191F, bottom
        ));
        g2.fillRect(0, 0, getWidth(), getHeight());

        //adding fake buttons to a positions
        backButton(g2);
        difficulty(185,400,200,50,g2);
        showScore(g2);

        g2.dispose();
    }

    //Gradient color for button
    public void buttonsColor(int x,int y,int width,int height,Graphics2D g2){
        g2.setPaint(new GradientPaint(
                x,y, new Color(12, 17, 19),       // #142B32, top
                x+width,y+height, new Color(46, 55, 58) // #0B191F, bottom
        ));

    }

    //only for back button
    private void backButton(Graphics2D g2){

        addTextLabel("BACK",350,515,100,50,g2);

        back_button = new JButton();
        addHideButton(back_button,350,515,100,50);
        back_button.addActionListener(e -> menuPanel.run());

    }

    //adding a hide buttton with fake buttons created wiht graphics2D
    public void addHideButton(JButton hideButton,int x, int y , int width ,int height){

        hideButton.setOpaque(false);
        hideButton.setContentAreaFilled(false);
        hideButton.setBorderPainted(false);
        hideButton.setFocusPainted(false);

        hideButton.setBounds(x,y,width,height);
        this.add(hideButton);
    }

    //Adding test to fake buttons
    public void addTextLabel(String name, int x, int y, int width, int height, Graphics2D g2){
        buttonsColor(x,y,width,height,g2);
        g2.fillRoundRect(x, y, width, height, 10, 10);

        g2.setColor(text_color);
        g2.setFont(new Font("Arial", Font.ITALIC, 30));
        g2.drawString( name, x+10,y+height-15);

    }

    //only for setting defficulty buttons
    public void difficulty(int x,int y,int width,int height,Graphics2D g2){

        addTextLabel("DIFFICULTY",x,y,width,height,g2);

        addTextLabel(diffname, x+width+20,y,width,height,g2);
        diff_button = new JButton();
        addHideButton(diff_button,x+width+20,y,width,height);
        diff_button.addActionListener(e -> {
            if(set_diff == 1) {
                diffname = "HARD";
                GamePanel.wall_collision = true;
                GamePanel.body_collision = true;
                set_diff = 2;
            }
            else if(set_diff == 2) {
                diffname = "PEACEFULL";
                GamePanel.wall_collision = false;
                GamePanel.body_collision = false;
                set_diff = 0;
            }
            else if(set_diff == 0) {
                diffname = "MEDIUM";
                GamePanel.wall_collision = false;
                GamePanel.body_collision = true;
                set_diff = 1;
            }
            else System.out.println("Difficulty Error");
        });
        repaint();
    }

    //only for adding score bar in control panel
    public void showScore(Graphics2D g2){
        String check_score = "0";
        try{
           check_score = Files.readString(Save.score_file);
        } catch (IOException e){
            System.out.println("Error writting score");
        }
        addTextLabel("HIGHEST SCORE: " + check_score,225,90,350,50,g2);


    }

}
