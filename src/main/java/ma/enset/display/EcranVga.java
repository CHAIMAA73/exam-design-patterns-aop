package ma.enset.display;

// Afficheur existant qui n'implémente PAS l'interface HDMI : il a sa propre méthode
public class EcranVga {
    public void print(byte[] signal) {
        System.out.println("[Écran VGA]\n" + new String(signal));
    }
}