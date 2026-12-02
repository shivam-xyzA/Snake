package snake;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class Save {

    public static Path score_file = Path.of("scores.txt");
    public static Path save_gameX = Path.of("saveGameX.txt");
    public static Path save_gameY = Path.of("saveGameY.txt");

    private int max_score;

    public Save(int score, ArrayList <Integer> x, ArrayList <Integer> y) {

        System.out.println("Save constructor");

        //Creating txt files and saving 0 in it
       createsFile(score_file);
       createsFile(save_gameX);

       //Saving only highest score
        max_score = Integer.parseInt(readTXT(score_file));
        if(max_score < score) {
            saveScore(score);
        }

        saveGame(x, y);

    }


    //Saving snake`s body parts coordinates in txt files
    public void saveGame(ArrayList <Integer> x, ArrayList <Integer> y){

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(save_gameX.toString()))){
            for(int i = 0; i < x.size(); i++) {
                writer.write(x.get(i).toString());
                writer.newLine();
            }
        } catch (IOException e){
            System.out.println("Error writting X coordinates");
        }


        try (BufferedWriter writer = new BufferedWriter(new FileWriter(save_gameY.toString()))){
            for(int i = 0; i < y.size(); i++) {
                writer.write(y.get(i).toString());
                writer.newLine();
            }
        } catch (IOException e){
            System.out.println("Error writting Y coordinates");
        }

    }

    //This method creats file in starting if it doesn`t exixt and write 0 in it
    public void createsFile(Path file){
        if(Files.notExists(file)) {
            try {
                Files.writeString(file, "0");
                System.out.println("Files created");
            } catch (IOException e) {
                System.out.println("Error creating file");
            }
        }
    }

    //to save score
    public void saveScore(int score){
        String score_string = Integer.toString(score);

        try{
            Files.writeString(score_file,score_string);
            System.out.println("Score saved");
        } catch (IOException e){
            System.out.println("Error writting score");
        }
    }

    //to read txt files
    public String readTXT(Path file){
        String content = "";
        try{
            content = Files.readString(file);
        } catch (IOException e){
            System.out.println("Error reading file");
        }

        return content;
    }

}
