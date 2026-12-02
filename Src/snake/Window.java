package snake;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class Window extends JFrame {

    static final int  window_width = 800;
    static final int window_height = 600;


    static final String window_name = "Snake Game";

    Main_Menu menu;
    ImageOpener img_opener;
    Sounds sound = new Sounds();
    Actions actions = new Actions();

    public void main(String[] args) {
        menu = new Main_Menu(sound);
        img_opener = new ImageOpener();

        setTitle(window_name);
        setSize(window_width, window_height);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        //to delete extra stuff that was saved before closing window
        addWindowListener(new WindowAdapter(){
            @Override
            public void windowClosing(WindowEvent e){

                actions.eraseData();
                dispose();
                System.exit(0);
            }
        });


        setResizable(false);
        setIconImage(img_opener.open_image("/Resource pack/icon.png").getImage());
        getContentPane().setBackground(Color.black);

        menu_window();

        setLocationRelativeTo(null);

        setVisible(true);
        System.out.println("Window created");
    }

    private void menu_window() {
        setContentPane(menu.add_startMenu(window_width, window_height,this::game_window,this::control_window));
        pack();
        refresh();
    }

    private void control_window() {
        setContentPane(new ControlPanel(window_width,window_height,sound,this::menu_window));
        refresh();
    }

    private void game_window() {
        setContentPane(new GamePanel(window_width,window_height,sound,this::menu_window));
        refresh();
    }

    //refresh window while panel changes
    private void refresh(){
        revalidate();
        repaint();
    }


}
