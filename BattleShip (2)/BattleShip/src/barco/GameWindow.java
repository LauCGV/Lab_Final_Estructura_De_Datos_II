package barco;


// GameWindow.java
import javax.swing.*;
import java.awt.*;

public class GameWindow extends JFrame {
    private final Board myBoard;
    private final Board enemyMirrorBoard; // espejo local del tablero enemigo (solo para marcar hits/miss)
    private final BoardPanel myPanel;
    private final BoardPanel enemyPanel;
    private final JLabel statusLabel;
    private final JButton autoPlaceBtn;
    public final JButton readyBtn;
    private boolean gameOver = false; // nueva bandera

    public GameWindow(String title){
        super(title);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        myBoard = new Board();
        enemyMirrorBoard = new Board(); // usaremos MISS(3)/HIT(2) para reflejar respuesta en el panel enemigo
        // limpiar espejo
        for (int x=0;x<Board.SIZE;x++) for (int y=0;y<Board.SIZE;y++) enemyMirrorBoard.getGrid()[x][y] = 0;
        myPanel = new BoardPanel(myBoard, false);
        enemyPanel = new BoardPanel(enemyMirrorBoard, true);
        statusLabel = new JLabel("Coloca tu flota con Autoubicar y presiona 'Estoy listo'");
        autoPlaceBtn = new JButton("Autoubicar barcos");
        readyBtn = new JButton("Estoy listo");
        buildUI();
    }

    public void setGameOver(boolean v) {
        this.gameOver = v;
        // opcional: deshabilitar botones
        // autoPlaceBtn.setEnabled(!v);
        // readyBtn.setEnabled(!v);
    }
    
     public boolean isGameOver(){ return gameOver; }

    // modifica setAutoPlaceAction / setReadyAction si quieres bloquear cuando gameOver true
    public void setAutoPlaceAction(Runnable r){ autoPlaceBtn.addActionListener(e -> { if (!gameOver) r.run(); }); }
    public void setReadyAction(Runnable r){ readyBtn.addActionListener(e -> { if (!gameOver) r.run(); }); }

    private void buildUI(){
        JPanel root = new JPanel(new BorderLayout());
        JPanel boards = new JPanel(new GridLayout(1,2,8,8));
        boards.add(wrap("Mi tablero", myPanel));
        boards.add(wrap("Tablero enemigo", enemyPanel));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(autoPlaceBtn);
        controls.add(readyBtn);
        root.add(boards, BorderLayout.CENTER);
        root.add(controls, BorderLayout.NORTH);
        root.add(statusLabel, BorderLayout.SOUTH);
        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel wrap(String title, JComponent comp){
        JPanel p = new JPanel(new BorderLayout());
        p.add(comp, BorderLayout.CENTER);
        p.setBorder(BorderFactory.createTitledBorder(title));
        return p;
    }

    public Board getMyBoard(){ return myBoard; }
    public Board getEnemyMirror(){ return enemyMirrorBoard; }
    public BoardPanel getMyPanel(){ return myPanel; }
    public BoardPanel getEnemyPanel(){ return enemyPanel; }

    public void setStatus(String s){ statusLabel.setText(s); }
    
}
