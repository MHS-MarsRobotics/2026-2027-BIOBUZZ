import java.io.File;
import javax.imageio.ImageIO;
import java.awt.Image;

public class TestImage {
    public static void main(String[] args) throws Exception {
        File f = new File("src/main/resources/BIOBUZZ.png");
        System.out.println("File exists: " + f.exists());
        Image img = ImageIO.read(f);
        System.out.println("Image: " + img);
    }
}
