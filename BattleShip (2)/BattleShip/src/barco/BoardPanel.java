package barco;


// BoardPanel.java panel de la matriz 
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class BoardPanel extends JPanel {
    private final Board board; // tablero propio
    private final boolean enemyView; // true si este panel representa al enemigo
    private int cellSize = 32;
    private final boolean[][] enemyMarks; // para el panel enemigo: 2=hit,3=miss
    private AttackClickListener attackListener;

    public interface AttackClickListener { 
        void onAttackClick(int x, int y); 
    }

    public BoardPanel(Board board, boolean enemyView) {
        this.board = board;
        this.enemyView = enemyView;
        this.enemyMarks = new boolean[Board.SIZE][Board.SIZE]; // true si ya atacado
        setPreferredSize(new Dimension(Board.SIZE*cellSize, Board.SIZE*cellSize));
        setBackground(new Color(10, 30, 80));
        addMouseListener(new MouseAdapter(){
            @Override public void mouseClicked(MouseEvent e){
                int x = e.getX() / cellSize;
                int y = e.getY() / cellSize;
                if (x<0||x>=Board.SIZE||y<0||y>=Board.SIZE) return;
                if (enemyView && attackListener != null) {
                    // No atacar una celda ya marcada
                    if (!enemyMarks[x][y]) attackListener.onAttackClick(x, y);
                }
            }
        });
    }

    public void setAttackClickListener(AttackClickListener l){ this.attackListener = l; }

    public void markEnemyCell(int x, int y, String result){
        // Marcar visualmente en el panel enemigo
        enemyMarks[x][y] = true;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        // fondo
        g2.setColor(new Color(20, 60, 120));
        g2.fillRect(0,0,Board.SIZE*cellSize,Board.SIZE*cellSize);
        // cuadricula
        g2.setColor(new Color(220,220,220));
        for (int i=0;i<=Board.SIZE;i++){
            g2.drawLine(i*cellSize,0,i*cellSize,Board.SIZE*cellSize);
            g2.drawLine(0,i*cellSize,Board.SIZE*cellSize,i*cellSize);
        }
        // dibujar celdas
        for (int x=0;x<Board.SIZE;x++){
            for (int y=0;y<Board.SIZE;y++){
                int state = board.getGrid()[x][y];
                int px = x*cellSize; int py = y*cellSize;
                if (enemyView){
                    // En el panel enemigo no se ven sus barcos; solo desconocido/miss/hit si hemos atacado
                    if (state==2 && enemyMarks[x][y]){
                        g2.setColor(Color.RED);
                        g2.fillRect(px+1, py+1, cellSize-2, cellSize-2);
                    } else if (state==3 && enemyMarks[x][y]){
                        g2.setColor(Color.WHITE);
                        g2.fillRect(px+1, py+1, cellSize-2, cellSize-2);
                    } else {
                        g2.setColor(new Color(10,30,80)); // desconocido
                        g2.fillRect(px+1, py+1, cellSize-2, cellSize-2);
                    }
                } else {
                    // Propio: mostrar barcos, impactos y fallos
                    if (state==0){ g2.setColor(new Color(30,144,255)); } // agua
                    else if (state==1){ g2.setColor(Color.GRAY); } // barco
                    else if (state==2){ g2.setColor(Color.RED);} // impacto
                    else if (state==3){ g2.setColor(Color.WHITE);} // fallo
                    g2.fillRect(px+1, py+1, cellSize-2, cellSize-2);
                }
            }
        }
    }
}
