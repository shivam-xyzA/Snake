package snake;

import javax.swing.*;
import java.awt.event.*;
import java.io.IOException;
import java.nio.file.Files;

public class Actions{

    Sounds sounds = new Sounds();
    MouseAdapter mouseAdapter;

    private boolean playZ = false,controlZ = false,musicZ = false,exitZ = false;
    static Boolean move_right = true, move_left = false, move_up = false, move_down = false;
    boolean escape = false;

    public void mainMenu_action(JPanel panel){

        mouseAdapter = new MouseAdapter(){
            @Override
            public void mouseClicked(MouseEvent e) {
                int pos_x = e.getX();
                int pos_y = e.getY();
                System.out.println(pos_x + "," + pos_y);

                //for exit button
                if(pos_x > 277 && pos_x < 521 && pos_y > 440 && pos_y < 510) {
                    eraseData();//to erase extra stuff
                    System.exit(0);//this closes the window
                }

            }

            //To add sound effect when cursor goes on buttons
            @Override
            public void mouseMoved(MouseEvent e) {

                int pos_x = e.getX();
                int pos_y = e.getY();

                //for play button
                if (pos_x > 277 && pos_x < 521 && pos_y > 168 && pos_y < 238) {
                    if(playZ == false) {
                        sounds.effects_sound("clickMenuButton.wav");
                        playZ = true;
                    }
                } else playZ = false;

                //for resume button
                if(pos_x > 277 && pos_x < 521 && pos_y > 258 && pos_y < 332) {
                    if(controlZ == false) {
                        sounds.effects_sound("clickMenuButton.wav");
                        controlZ = true;
                    }
                }else controlZ = false;

                //for controls button
                if(pos_x > 277 && pos_x < 521 && pos_y > 350 && pos_y < 420) {
                    if(musicZ == false) {
                        sounds.effects_sound("clickMenuButton.wav");
                        musicZ = true;
                    }
                }else musicZ = false;

                //for exit button
                if(pos_x > 277 && pos_x < 521 && pos_y > 440 && pos_y < 510) {
                    if(exitZ == false) {
                        sounds.effects_sound("clickMenuButton.wav");
                        exitZ = true;
                    }
                }else exitZ = false;

            }
        };

        panel.addMouseListener(mouseAdapter);
        panel.addMouseMotionListener(mouseAdapter);

    }

    //method to erase data
    public void eraseData(){
        try{
            Files.deleteIfExists(Save.save_gameX);
            Files.deleteIfExists(Save.save_gameY);
        } catch (IOException e){
            System.err.println("Error while trying to erase data");
        }
    }

    //to check kayboard input so snake can move as that
    public void move_snake(JPanel gamePanel){
        gamePanel.setFocusable(true);
        gamePanel.requestFocusInWindow();

        gamePanel.addKeyListener(new KeyAdapter(){
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode() == KeyEvent.VK_LEFT) {
                    move_right = false;move_left=true;move_up=false;move_down=false;
                }
                else if(e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    move_right = true;move_left=false;move_up=false;move_down=false;
                }
                else if(e.getKeyCode() == KeyEvent.VK_UP) {
                    move_right = false;move_left=false;move_up=true;move_down=false;
                }
                else if(e.getKeyCode() == KeyEvent.VK_DOWN) {
                    move_right = false;move_left=false;move_up=false;move_down=true;
                }
                else if(e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    escape = true;
                    if(!GamePanel.game_over) GamePanel.first_play = false;
                }
            }
        });
    }
}
