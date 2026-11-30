package ui.board;

import javafx.scene.control.Button;

public class CellView extends Button {

    private final int x;
    private final int y;

    public CellView(int x, int y) {
        this.x = x;
        this.y = y;
        // TODO: Configurar tamaño, estilo base y manejador de clic.
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setAnnouncedAttack(boolean announced) {
        // TODO: Aplicar o quitar resaltado visual de ataque anunciado.
    }
}
