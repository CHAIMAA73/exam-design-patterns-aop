package ma.enset.display;

public class EcranHdmi implements Hdmi {
    @Override
    public void display(String content) {
        System.out.println("[Écran HDMI]\n" + content);
    }
}