package snake;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Random;

public class GamePanel extends JPanel {

    Timer timer;
    Actions actions = new Actions();


    int snakeHeadPosX = 400;
    int snakeHeadPosY = 300;
    int eyePosX1,eyePosY1,eyePosX2,eyePosY2;
    int headSizeX =40, headSizeY=40;
    final int appleRadius = 30;
    int applePosX, applePosY;
    boolean createdApple = false;
    static boolean game_over;
    static boolean wall_collision = false,body_collision = true,resume = false,first_play = true;
    int apple_spawn_boundary = 20;
    static int game_speed = 60;
    int score;
    static int resume_score = 0;
    int body_length = score * 6 ,countFrame = 0;
    boolean once = true;


    ArrayList <Integer> bodyCentreX = new ArrayList<>();
    ArrayList <Integer> bodyCentreY = new ArrayList<>();

    int FPS = 1000/game_speed; //start about 60ms

    Save save;
    private final Sounds sound;
    Random random;
    Color body_color = new Color(20, 165, 85);
    Color head_color = new Color(50, 230, 120);

    public GamePanel(int width, int height,Sounds sound,Runnable MenuButtonClick) {

        //If player resume game
        if(resume && game_over == false && first_play == false) {
            score = resume_score;
            body_length = score*6;
            FPS = Math.max(1,1000/game_speed);
            loadGame();
            resume = false;

        }else {//If player click new game
            bodyCentreX.add(snakeHeadPosX + headSizeX / 2);
            bodyCentreY.add(snakeHeadPosY + headSizeY / 2);
            score = 0;
            game_speed = 60;
            FPS = 1000 /game_speed;
        }

        game_over = false;//turn static game_over into false for fresh start

        System.out.println("GamePanel Constructor");
        setPreferredSize(new Dimension(width, height));//Setting panel width and height

        this.sound = sound;//making object of Sound class
        sound.stop_sound();
        sound.effects_sound("appleBite.wav");
        sound.continue_sound("gameBGsound.wav");

        timer = new Timer(FPS,e -> { //Starting a timer with 60FPS in fresh starting
            if(actions.escape){//close gamepanel but save game
                resume_score = score;
                System.out.println("resume_score: " + resume_score);
                save = new Save(score,bodyCentreX,bodyCentreY);

                actions.escape = false;
                timer.stop();
                MenuButtonClick.run();
                return;
            }

            if(game_over == false) moveSnake(width,height);//if game over then snake will stop moving
            setHead();
            actions.move_snake(this);
            collisionWithApple(width,height);
            generate_applePos(width,height);

            //game over when snake touch himself
            if(body_collision) bodyCollision(); //body collision can be on or off

            //snake will not collide with wall if this feature is on
            if(wall_collision) wallCollision(width,height);//wall collision can be on or off
            else noWallCollision(width,height);//tp to oposite wall collision when wall collision is off
            timer.setDelay(FPS);//set FPS

            if(countFrame == 2 && game_over == false) { //giving snake`s body parts position after every 2 tick
                for(int i = body_length; i>0; i--) {
                    bodyCentreX.set(i, bodyCentreX.get(i-1));
                    bodyCentreY.set(i, bodyCentreY.get(i-1));
                }
                countFrame = 0;
            }
            countFrame++;

                repaint();//to redraw updates
        });

        timer.start();
    }

    //painting background
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setPaint(new GradientPaint(
                0, 0, new Color(20, 43, 50),       // #142B32, top
                0, getHeight(), new Color(11, 25, 31) // #0B191F, bottom
        ));
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );


        snakeBody(g2);
        snake_head(g2);
        draw_apple(g2,applePosX,applePosY);
        scoreBar(g2);

        if(game_over) {
            gameOver(g2);
            first_play = true;
        }

    g2.dispose();
    }

    //Draw snake`s body
    public void snakeBody(Graphics2D g2){
            for(int i = 0; i< body_length; i++) {
                g2.setPaint(new GradientPaint(
                        bodyCentreX.get(1), bodyCentreY.get(1), head_color,
                        bodyCentreX.get(bodyCentreX.size()-1), bodyCentreY.get(bodyCentreY.size()-1), body_color
                ));
                g2.fillRoundRect((bodyCentreX.get(i) - 20), (bodyCentreY.get(i) - 20), headSizeX, headSizeY, 10, 10);
            }
    }

    //setting up snake`s eyes with directions
    private void setHead(){
        if(actions.move_right){
            eyePosX1 = bodyCentreX.get(0) + 15;
            eyePosY1 = bodyCentreY.get(0) - 5;
            eyePosX2 = bodyCentreX.get(0) + 15;
            eyePosY2 = bodyCentreY.get(0) + 5;
        }
        else if(actions.move_left){

            eyePosX1 = bodyCentreX.get(0) - 15;
            eyePosY1 = bodyCentreY.get(0) - 5;
            eyePosX2 = bodyCentreX.get(0) - 15;
            eyePosY2 = bodyCentreY.get(0) + 5;
        }
        else if(actions.move_up){
            eyePosX1 = bodyCentreX.get(0) - 5;
            eyePosY1 = bodyCentreY.get(0) - 15;
            eyePosX2 = bodyCentreX.get(0) + 5;
            eyePosY2 = bodyCentreY.get(0) - 15;
        }
        else if(actions.move_down){
            eyePosX1 = bodyCentreX.get(0) - 5;
            eyePosY1 = bodyCentreY.get(0) + 13;
            eyePosX2 = bodyCentreX.get(0) + 5;
            eyePosY2 = bodyCentreY.get(0) + 13;
        }

    }

    //Draw snake head with eyes
    public void snake_head(Graphics2D g2){
        //Making snake head------------------------------>
        g2.setColor(head_color);
        g2.fillRoundRect((bodyCentreX.get(0) - headSizeX/2),(bodyCentreY.get(0) - headSizeY/2),headSizeX,headSizeY,10,10);

        //making eyes
        //Upper eye
        g2.setColor(Color.white);
        g2.fillOval(eyePosX1-2,eyePosY1,7,7);
        g2.setColor(Color.black);
        g2.fillOval(eyePosX1,eyePosY1,5,5);

        //Lower eye
        g2.setColor(Color.white);
        g2.fillOval(eyePosX2-2,eyePosY2,7,7);
        g2.setColor(Color.black);
        g2.fillOval(eyePosX2,eyePosY2,5,5);
    }

    //Draw a design of apple
    private void draw_apple(Graphics2D g2,int X,int Y){
        g2.setColor(Color.red);
        g2.fillOval(X,Y,appleRadius,appleRadius);

        g2.setColor(Color.white);
        g2.fillOval(X+6,Y+4,5,10);

    }


    //moving snake in directions
    public void moveSnake(int width, int height) {

        if(snakeHeadPosX <= width && snakeHeadPosX >= 0 && actions.move_right) {
            bodyCentreX.set(0, bodyCentreX.get(0) + 2);
        }
        else if(snakeHeadPosY <= height && snakeHeadPosY >= 0 && actions.move_down) {
            bodyCentreY.set(0, bodyCentreY.get(0) + 2);

        }
        else if(snakeHeadPosX <= width && snakeHeadPosX >= 0 && actions.move_left) {
            bodyCentreX.set(0, bodyCentreX.get(0) - 2);

        }
        else if(snakeHeadPosY <= height && snakeHeadPosY >= 0 && actions.move_up) {
            bodyCentreY.set(0, bodyCentreY.get(0) - 2);

        }
    }

    //Generating apple random position
    public void generate_applePos(int width, int height) {
        random = new Random();
        if(createdApple == false ){
            applePosX = random.nextInt(apple_spawn_boundary,width-apple_spawn_boundary-30);
            applePosY = random.nextInt(apple_spawn_boundary,height-apple_spawn_boundary-30);
            createdApple = true;
        }
    }

    public void speedControl(int score){
        //Setting game speed
        if(score < 99) game_speed += 2;
    }

    //Checks if snake eats apple or not
    public void collisionWithApple(int width, int height) {
        if(bodyCentreX.get(0) >= applePosX -10 && bodyCentreX.get(0) <= applePosX+ appleRadius +10
                && bodyCentreY.get(0) >= applePosY -10  && bodyCentreY.get(0) <= applePosY+appleRadius+10 ) {
            createdApple = false;
            sound.effects_sound("appleBite.wav");
            score += 1;

            speedControl(score);

            body_length = score *6;
            FPS = 1000/game_speed;

            //Grow the ArrayList by 6 segments at the tail's current position
            for (int i = 0; i < 6; i++) {
                bodyCentreX.add(bodyCentreX.get(bodyCentreX.size() - 1));
                bodyCentreY.add(bodyCentreY.get(bodyCentreY.size() - 1));
            }

            System.out.println("Score: " + score);
        }

    }

    //If wallcollion is off then this method send snake to its oposite side of wall which snake`s collied
    public  void noWallCollision(int width, int height) {
        if(bodyCentreX.get(0) >= width){
            bodyCentreX.set(0, 0);
        }else if(bodyCentreY.get(0) >= height){
            bodyCentreY.set(0, 0);
        }else if(bodyCentreX.get(0) <= 0){
            bodyCentreX.set(0, width);
        }else if(bodyCentreY.get(0) <= 0){
            bodyCentreY.set(0, height);
        }
    }

    //Check if snake body collide with wall
    public  void wallCollision(int width, int height) {
        if(bodyCentreX.get(0) >= width || bodyCentreX.get(0) <= 0
                || bodyCentreY.get(0) >= height  || bodyCentreY.get(0) <= 0 && game_over == false){
            game_over = true;
            save = new Save(score,bodyCentreX,bodyCentreY);
        }
    }

    //Check if snake body collide with himself
    public void bodyCollision(){
        for(int i = 7; i<bodyCentreX.size(); i++){
            if(bodyCentreX.get(0) <= bodyCentreX.get(i) + headSizeX/4 && bodyCentreX.get(0) >= bodyCentreX.get(i) - headSizeX/4 &&
                    bodyCentreY.get(0) <= bodyCentreY.get(i) + headSizeY/4 && bodyCentreY.get(0) >= bodyCentreY.get(i) - headSizeY/4 && game_over == false){
                game_over = true;
                save = new Save(score,bodyCentreX,bodyCentreY);

            }
        }
    }

    //Draw a score bar which continue display score
    public void scoreBar(Graphics2D g2){
        g2.setColor(new Color(244, 238, 224));
        g2.drawRoundRect(695,20,100,25,10,5);

        g2.setColor(new Color(244, 238, 224));
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        g2.drawString("Score: "+score,700,40);
    }

    //Draw game over on screen
    public void gameOver(Graphics2D g2){
        if(once) { // run only once not in a loop
            resume_score = 0;
            score = 0;
            sound.stop_sound();
            sound.effects_sound("gameover.wav");
            once = false;
        }

        g2.setColor(new Color(235, 195, 100));
        g2.drawRoundRect(185,230,465,85,30,15);

        g2.setColor(new Color(235, 195, 100));
        g2.setFont(new Font("Arial", Font.BOLD, 80));
        g2.drawString("Game Over",200,getHeight()/2);
    }

    //function to read positions of snake bodies part
    public void loadGame() {

        try (BufferedReader reader = new BufferedReader(new FileReader(Save.save_gameX.toString()))) {
            String line;
        while ((line = reader.readLine()) != null){
            bodyCentreX.add(Integer.parseInt(line));
        }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(Save.save_gameY.toString()))) {
            String line;
            while ((line = reader.readLine()) != null){
                bodyCentreY.add(Integer.parseInt(line));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

}