package ma.enset.display;

// Pattern Adapter : permet de brancher un écran VGA sur l'interface standard HDMI
public class VgaHdmiAdapter implements Hdmi {
    private final EcranVga ecranVga;

    public VgaHdmiAdapter(EcranVga ecranVga) {
        this.ecranVga = ecranVga;
    }

    @Override
    public void display(String content) {
        // Conversion de l'appel HDMI (String) vers l'appel VGA (byte[])
        ecranVga.print(content.getBytes());
    }
}