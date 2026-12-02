package snake;

import javax.swing.*;
import java.net.URL;

public class ImageOpener {


    //To open any image
    public ImageIcon open_image(String path){

        URL imageURL = getClass().getResource(path);
        if(imageURL != null){
            ImageIcon icon = new ImageIcon(imageURL);
            System.out.println("Resource loaded");
            return icon;
        }
        return null;
    }

}
