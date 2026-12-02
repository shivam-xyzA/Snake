package snake;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Main_Menu{

    private final Sounds sounds;
    Actions action = new Actions();
    ImageOpener ima_opener = new ImageOpener();
    JPanel add_theme;
    JButton play, control;

    //Adding menu button with the helps of image
    public JPanel add_startMenu(int window_width,int window_height,Runnable PlayButtonClick,Runnable ControlButtonClick){

        sounds.stop_sound();

        //panel for fitting image
        add_theme =  new JPanel();
        add_theme.setBackground(Color.green);
        add_theme.setLayout(null);
        add_theme.setPreferredSize(new Dimension(window_width,window_height));

        //For closing menu panel and opening another panel-------------------------------->
        add_theme.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int pos_x = e.getX();
                int pos_y = e.getY();
                System.out.println(pos_x + "," + pos_y);

                //for play button
                if (pos_x > 277 && pos_x < 521 && pos_y > 168 && pos_y < 238) {
                    PlayButtonClick.run();
                }
                //for resume button
                else if(pos_x > 277 && pos_x < 521 && pos_y > 258 && pos_y < 332) {
                    GamePanel.resume = true;
                    PlayButtonClick.run();
                }
                //for controls button
                else if(pos_x > 277 && pos_x < 521 && pos_y > 350 && pos_y < 420) {
                    ControlButtonClick.run();
                }
            }

        });




        //Resizing the image
        ImageIcon theme_image = ima_opener.open_image("/Resource pack/startmenu.jpg");
        if(theme_image != null){
            Image scaledImage = theme_image.getImage().getScaledInstance(window_width, window_height, Image.SCALE_SMOOTH);
            System.out.println("Image scaled to: " + scaledImage);
            theme_image = new ImageIcon(scaledImage);
        }

        //Label to add image in panel
        JLabel add_image = new JLabel(theme_image);
        add_image.setBounds(0, 0, window_width, window_height);
        add_theme.add(add_image);

        //playing BG sound of main menu
        sounds.continue_sound("menuBGsound.wav");


        //Adding actions
        action.mainMenu_action(add_theme);

        return  add_theme;
    }
    //just to create Sound class object😁
    Main_Menu(Sounds sounds){
        this.sounds = sounds;

    }

}
