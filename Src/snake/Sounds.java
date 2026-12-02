package snake;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;

public class Sounds {

    private final ArrayList<Clip> clips = new ArrayList<>();


    //method to play any sound by its path and also ask for playing music in loop or not
    public void play_sound(String path,boolean con){

        try {
            URL musicPath = Sounds.class.getResource(path);
            if (musicPath == null) return;

            AudioInputStream input = AudioSystem.getAudioInputStream(musicPath);
            Clip newClip = AudioSystem.getClip();
            newClip.open(input);
            clips.add(newClip);

            if (con) {
                newClip.loop(Clip.LOOP_CONTINUOUSLY);
            } else {
                newClip.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    //to stop every sound that are playing in BG
    public void stop_sound() {
        for (Clip c : clips) {
            c.stop();
            c.close();
        }
        clips.clear();
    }

    //To play music in loop
    public void continue_sound(String musicname){

        System.out.println("Playing menu bgSound");
        play_sound("/Sounds/"+musicname,true);

    }

    //To play sound only for one time
    public void effects_sound(String musicname){
        play_sound("/Sounds/"+musicname,false);

    }

}
