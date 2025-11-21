package barco;


// TurnManager.java
import javax.swing.*;

public class TurnManager {
    private boolean myTurn = false;
    private final GameWindow window;

    public TurnManager(GameWindow w){ this.window = w; }

    public synchronized boolean isMyTurn(){ return myTurn; }
    public synchronized void setMyTurn(boolean v){
    myTurn = v;
    SwingUtilities.invokeLater(() -> {
        if (window.isGameOver()) {
            window.setStatus("Juego terminado.");
        } else {
            window.setStatus(v ? "Tu turno: ataca en el tablero enemigo" : "Turno del rival: espera su ataque");
        }
    });
}

}
