package barco;

// ServerApp.java
import javax.swing.*;
import java.io.*;
import java.net.*;

public class ServerApp {

    private GameWindow window;
    private TurnManager turns;
    private ServerSocket serverSocket;
    private Socket client;
    private BufferedReader in;
    private PrintWriter out;
    private volatile boolean opponentReady = false;
    private volatile boolean iAmReady = false;
    public JFrame salaEspera;
    public Object[] opciones = {"Regresar al lobby"};

    public void iniciar(JFrame salaEspera ) {
        new Thread(() -> networkAccept()).start();
        this.salaEspera = salaEspera;
        
        //SwingUtilities.invokeLater(() -> new ServerApp().start());
    }

    /*
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ServerApp().start());
    }*/
    public Socket getClient() {
        return client;
    }

    

    public void start() {
        System.out.println("Battleship – Servidor (Jugador 1)");
        window = new GameWindow("Battleship – Servidor (Jugador 1)");
        turns = new TurnManager(window);

        window.setAutoPlaceAction(() -> {
            window.getMyBoard().autoPlaceFleet();
            window.getMyPanel().repaint();
            window.setStatus("Flota colocada. Presiona 'Estoy listo'.");
        });
        window.getEnemyPanel().setAttackClickListener((x, y) -> {
            if (!turns.isMyTurn()) {
                return; // no atacar si no es turno
            }            // Evitar ataques repetidos usando el espejo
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

    private void networkAccept() {
        try {
            serverSocket = new ServerSocket(5000);
            System.out.println("Servidor escuchando en puerto 5000. Esperando cliente...");
            //window.setStatus("Servidor escuchando en puerto 5000. Esperando cliente...");
            client = serverSocket.accept();
            in = new BufferedReader(new InputStreamReader(client.getInputStream()));
            out = new PrintWriter(client.getOutputStream(), true);
            out.println(Protocol.entrar());
            this.salaEspera.dispose();
            start();
            System.out.println("Cliente conectado. Autoubica tu flota y presiona 'Estoy listo'.");
            //window.setStatus("Cliente conectado. Autoubica tu flota y presiona 'Estoy listo'.");
            // Hilo lector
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
            
            if (msg.equals("READY")) {
                opponentReady = true;
                if (iAmReady) {
                    beginBattle();
                }
                return;
            }
            // en handleMessage reemplaza el bloque ATTACK por:
            if (msg.startsWith("ATTACK ")) {
                String[] p = msg.split(" ");
                int x = Integer.parseInt(p[1]);
                int y = Integer.parseInt(p[2]);
                Board.AttackResult ar = window.getMyBoard().receiveAttack(x, y);
                window.getMyPanel().repaint();
                out.println(Protocol.result(ar.type, x, y));
                System.out.println("Servidor: recibió ATTACK " + x + " " + y + " -> result: " + ar.type);

                if ("MISS".equals(ar.type)) {
                    // si el rival falló, ahora es mi turno
                    turns.setMyTurn(true);
                } else {
                    // si acertó, sigue el turno del atacante (cliente)
                    turns.setMyTurn(false);
                }

                if ("SUNK_ALL".equals(ar.type)) {
                    // mi flota quedó destruida -> yo (servidor) perdí
                    handleGameOver(false, true); // notificar al cliente que ganó
                }
                return;
            }

// en el bloque RESULT:
            if (msg.startsWith("RESULT ")) {
                String[] p = msg.split(" ");
                String type = p[1];
                int x = Integer.parseInt(p[2]);
                int y = Integer.parseInt(p[3]);
                int val = "MISS".equals(type) ? 3 : 2;
                window.getEnemyMirror().getGrid()[x][y] = val;
                window.getEnemyPanel().markEnemyCell(x, y, type);
                window.getEnemyPanel().repaint();
                System.out.println("Servidor: recibió RESULT " + type + " " + x + " " + y);

                if ("MISS".equals(type)) {
                    turns.setMyTurn(false);
                } else {
                    turns.setMyTurn(true);
                }
                if ("SUNK_ALL".equals(type)) {
                    // le hundí toda la flota al enemigo -> yo (servidor) gané
                    handleGameOver(true, true); // notificar al cliente que perdió
                }
                return;
            }

// manejar mensajes GAMEOVER entrantes
            if (msg.equals("GAMEOVER WIN")) {
                System.out.println("Servidor: recibió GAMEOVER WIN (el remitente dice que ganó)");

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

                // Si recibo GAMEOVER WIN del cliente, entonces cliente me dice que el cliente ganó -> yo perdí
                handleGameOver(false, false); // ya fue notificado por el rival, no re-notificar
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
                System.out.println("Servidor: recibió GAMEOVER LOSE (el remitente dice que perdió)");
                // Si el cliente dice que perdió, entonces yo gané
                handleGameOver(true, false);
                return;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void beginBattle() {
        window.setStatus("Ambos listos. ¡Empieza la batalla! Tu turno (Servidor).");
        turns.setMyTurn(true); // servidor comienza
    }

    // dentro de ServerApp (añadir método privado)
    private void handleGameOver(boolean iWon, boolean notifyOpponent) {
        // iWon == true -> servidor (yo) gané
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
            // enviar el mensaje apropiado al cliente
            if (iWon) {
                System.out.println("Servidor: enviando GAMEOVER WIN al cliente");
                out.println(Protocol.gameoverWin()); // le decimos al cliente que el servidor ganó
            } else {
                System.out.println("Servidor: enviando GAMEOVER LOSE al cliente");
                out.println(Protocol.gameoverLose()); // le decimos al cliente que el servidor perdió
            }
        }
    }

    private void declareWinner(boolean iWon) {
        if (iWon) {
            window.setStatus("¡Has ganado! Juego terminado.");
            out.println(Protocol.gameoverLose()); // al cliente
        } else {
            window.setStatus("Has perdido. Juego terminado.");
            out.println(Protocol.gameoverWin()); // al cliente
        }
        turns.setMyTurn(false);
    }

}
