package ma.enset.display;

public class VideoProjecteurHdmi implements Hdmi {
    @Override
    public void display(String content) {
        System.out.println("[Vidéoprojecteur HDMI] Projection de " + content.lines().count() + " lignes :\n" + content);
    }
}