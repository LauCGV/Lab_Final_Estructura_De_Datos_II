package barco;

// ClientApp.java
import comun.Config;
import javax.swing.*;
import java.io.*;
import java.net.*;

public class ClientApp {

    private GameWindow window;
    private TurnManager turns;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private volatile boolean opponentReady = false;
    private volatile boolean iAmReady = false;
    public JFrame login;
    public Object[] opciones = {"Regresar al lobby"};

    public void iniciar(JFrame login) {
        final String fhost = Config.SERVER_IP;
        new Thread(() -> networkConnect(fhost)).start();
        this.login = login;
        //SwingUtilities.invokeLater(() -> new ClientApp().start(fhost));

    }

    


    /*public static void main(String[] args) {
        String host = args.length>0 ? args[0] : "localhost";
        final String fhost = host;
        SwingUtilities.invokeLater(() -> new ClientApp().start(fhost));
    }*/
    private void start() {
        String host = Config.SERVER_IP;
        System.out.println("Battleship – Servidor (Jugador 2");
        window = new GameWindow("Battleship – Cliente (Jugador 2)");
        turns = new TurnManager(window);

        window.setAutoPlaceAction(() -> {
            window.getMyBoard().autoPlaceFleet();
            window.getMyPanel().repaint();
            window.setStatus("Flota colocada. Presiona 'Estoy listo'.");
        });
        window.getEnemyPanel().setAttackClickListener((x, y) -> {
            if (!turns.isMyTurn()) {
                return;
            }
            if (window.getEnemyMirror().getGrid()[x][y] == 2 || window.getEnemyMirror().getGrid()[x][y] == 3) {
                return;
            }
            out.println(Protocol.attack(x, y));
        });
        window.setReadyAction(() -> {
            iAmReady = true;
            out.println(Protocol.ready());
            window.setStatus("Esperando al rival...");
            if (opponentReady) {
                beginBattle();
            }
        });

    }

    private void networkConnect(String host) {
        try {
            socket = new Socket(host, 5000);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            System.out.println("Conectado al servidor. Autoubica tu flota y presiona 'Estoy listo'.");
            //window.setStatus("");
            new Thread(() -> readerLoop()).start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void readerLoop() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                final String msg = line.trim();
                SwingUtilities.invokeLater(() -> handleMessage(msg));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleMessage(String msg) {
        try {
            if (msg.equals("ENTRAR")) {
                this.login.dispose();
                start();
            }
            
            if (msg.equals("READY")) {
                opponentReady = true;
                if (iAmReady) {
                    beginBattle();
                }
                return;
            }
            if (msg.startsWith("ATTACK ")) {
                String[] p = msg.split(" ");
                int x = Integer.parseInt(p[1]);
                int y = Integer.parseInt(p[2]);
                Board.AttackResult ar = window.getMyBoard().receiveAttack(x, y);
                window.getMyPanel().repaint();
                out.println(Protocol.result(ar.type, x, y));
                System.out.println("Cliente: recibió ATTACK " + x + " " + y + " -> result: " + ar.type);
                if ("MISS".equals(ar.type)) {
                    turns.setMyTurn(true);
                } else {
                    turns.setMyTurn(false);
                }
                if ("SUNK_ALL".equals(ar.type)) {
                    // mi flota quedó destruida -> yo (cliente) perdí
                    handleGameOver(false, true);
                }
                return;
            }

            if (msg.startsWith("RESULT ")) {
                String[] p = msg.split(" ");
                String type = p[1];
                int x = Integer.parseInt(p[2]);
                int y = Integer.parseInt(p[3]);
                int val = "MISS".equals(type) ? 3 : 2;
                window.getEnemyMirror().getGrid()[x][y] = val;
                window.getEnemyPanel().markEnemyCell(x, y, type);
                window.getEnemyPanel().repaint();
                System.out.println("Cliente: recibió RESULT " + type + " " + x + " " + y);
                if ("MISS".equals(type)) {
                    turns.setMyTurn(false);
                } else {
                    turns.setMyTurn(true);
                }
                if ("SUNK_ALL".equals(type)) {
                    // le hundí toda la flota al enemigo -> yo (cliente) gané
                    handleGameOver(true, true);
                }
                return;
            }

// Manejar GAMEOVER entrante
            if (msg.equals("GAMEOVER WIN")) {

                int seleccion = JOptionPane.showOptionDialog(
                        null,
                        "Perdiste, ¿Deseas volver al lobby?",
                        "Fin de la partida",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.INFORMATION_MESSAGE,
                        null,
                        opciones,
                        opciones[0]
                );

                if (seleccion == 0) {
                    System.exit(0);
                    this.window.dispose();
                    
                }
                System.out.println("Cliente: recibió GAMEOVER WIN");
                // remitente dice que ganó -> yo perdí
                handleGameOver(false, false);
                return;
            }
            if (msg.equals("GAMEOVER LOSE")) {

                int seleccion = JOptionPane.showOptionDialog(
                        null,
                        "Ganaste, ¿Deseas volver al lobby?",
                        "Fin de la partida",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.INFORMATION_MESSAGE,
                        null,
                        opciones,
                        opciones[0]
                );

                if (seleccion == 0) {
                    System.exit(0);
                    this.window.dispose();
                    
                }
                System.out.println("Cliente: recibió GAMEOVER LOSE");
                // remitente dice que perdió -> yo gané
                handleGameOver(true, false);
                return;
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void declareWinner(boolean iWon) {
        if (iWon) {
            window.setStatus("¡Has ganado! Juego terminado.");
            out.println(Protocol.gameoverLose());
        } else {
            window.setStatus("Has perdido. Juego terminado.");
            out.println(Protocol.gameoverWin());
        }
        turns.setMyTurn(false);
    }

    private void handleGameOver(boolean iWon, boolean notifyOpponent) {
        SwingUtilities.invokeLater(() -> {
            if (iWon) {
                window.setStatus("¡Has ganado! Juego terminado.");
            } else {
                window.setStatus("Has perdido. Juego terminado.");
            }
            window.setGameOver(true);
            turns.setMyTurn(false);
        });
        if (notifyOpponent && out != null) {
            if (iWon) {
                System.out.println("Cliente: enviando GAMEOVER WIN al servidor");
                out.println(Protocol.gameoverWin());
            } else {
                System.out.println("Cliente: enviando GAMEOVER LOSE al servidor");
                out.println(Protocol.gameoverLose());
            }
        }
    }

    private void beginBattle() {
        window.setStatus("Ambos listos. ¡Empieza la batalla! Turno del servidor. Espera.");
        turns.setMyTurn(false); // servidor comienza
    }
}
