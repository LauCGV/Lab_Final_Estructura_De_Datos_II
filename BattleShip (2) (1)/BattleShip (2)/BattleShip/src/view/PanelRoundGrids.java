/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

/**
 *
 * @author Usuario
 */
import game.Round;
import game.Ship;
import java.awt.*;
import static java.awt.Color.RED;
import java.awt.event.*;
import javax.swing.*;

public class PanelRoundGrids extends JPanel implements MouseListener {

    private final int filas = 10;
    private final int columnas = 10;
    private int tamCelda;
    private Image fondo;
    private Round round;
    private boolean myField;
    private boolean oppopnentField;
    private int[] posToColor;
    private Color colorAtacked;
    //GANADOR

    public PanelRoundGrids() {
        addMouseListener(this);
        this.setPreferredSize(new Dimension(columnas * tamCelda, filas * tamCelda));
        this.fondo = new ImageIcon(getClass().getResource("/imagenes/fondoMarMorado.png")).getImage();
        this.myField = true;
        this.oppopnentField = false;
        this.colorAtacked = Color.RED;
        //this.round = new Round();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(fondo, 0, 0, getWidth(), getHeight(), this);
        drawClientField(g);
        drawOpponentField(g);
    }

    public void drawClientField(Graphics g) {

        int inicio_x = (int) (getWidth() * 0.1);
        int inicio_y = (int) (getHeight() * 0.15);
        tamCelda = Math.min(getWidth() / columnas, getHeight() / filas);
        tamCelda = (int) (tamCelda * 0.7);

        Graphics2D g2 = (Graphics2D) g;

        g2.setColor(Color.PINK);         // Color del relleno
        g2.fillRect(inicio_x, inicio_y, tamCelda * 10, tamCelda * 10);

        g2.setColor(Color.BLACK);       // Color del borde
        g2.setStroke(new BasicStroke(3));
        g2.drawRect(inicio_x, inicio_y, tamCelda * 10, tamCelda * 10);

        // Dibujar la cuadrícula
        g2.setStroke(new BasicStroke(3));
        g2.setColor(Color.RED);
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                int x = c * tamCelda;
                int y = f * tamCelda;

                g2.drawRect(x + inicio_x, y + inicio_y, tamCelda, tamCelda);
            }
        }
        int posicionTextX = (int) (getWidth() * 0.076);
        int posicionTextY = (int) (getHeight() * 0.13);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        for (int f = 0; f < filas; f++) {
            g.drawString("" + (f + 1), posicionTextX, (f * tamCelda) + inicio_y + tamCelda / 2);
        }
        for (int c = 0; c < columnas; c++) {
            g.drawString("" + (char) ('A' + c), (c * tamCelda) + inicio_x + tamCelda / 2, posicionTextY);
        }
    }

    public void drawOpponentField(Graphics g) {

        int inicio_x = (int) (getWidth() * 0.55);
        int inicio_y = (int) (getHeight() * 0.15);
        tamCelda = Math.min(getWidth() / columnas, getHeight() / filas);
        tamCelda = (int) (tamCelda * 0.7);

        Graphics2D g2 = (Graphics2D) g;

        Color celeste = new Color(135, 206, 250);
        g2.setColor(celeste);         // Color del relleno
        g2.fillRect(inicio_x, inicio_y, tamCelda * 10, tamCelda * 10);

        g2.setColor(Color.BLACK);       // Color del borde
        g2.setStroke(new BasicStroke(3));
        g2.drawRect(inicio_x, inicio_y, tamCelda * 10, tamCelda * 10);

        // Dibujar la cuadrícula
        g2.setStroke(new BasicStroke(3));
        g2.setColor(Color.BLUE);
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                int x = c * tamCelda;
                int y = f * tamCelda;

                g2.drawRect(x + inicio_x, y + inicio_y, tamCelda, tamCelda);
            }
        }
        int posicionTextX = (int) (getWidth() * 0.52);
        int posicionTextY = (int) (getHeight() * 0.13);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        for (int f = 0; f < filas; f++) {
            g.drawString("" + (f + 1), posicionTextX, (f * tamCelda) + inicio_y + tamCelda / 2);
        }
        for (int c = 0; c < columnas; c++) {
            g.drawString("" + (char) ('A' + c), (c * tamCelda) + inicio_x + tamCelda / 2, posicionTextY);
        }
    }

    public int[] selectionInMyField(MouseEvent e) {
        int inicio_x = (int) (getWidth() * 0.1);
        int inicio_y = (int) (getHeight() * 0.15);
        tamCelda = Math.min(getWidth() / columnas, getHeight() / filas);
        tamCelda = (int) (tamCelda * 0.7);
        int posicion_x = e.getX() - inicio_x;
        int posicion_y = e.getY() - inicio_y;

        if (posicion_x < 0 || posicion_y < 0) {
            return null;
        }
        if (posicion_x >= tamCelda * columnas) {
            return null;
        }
        if (posicion_y >= tamCelda * filas) {
            return null;
        }

        int[] temp = new int[2];
        int columna = posicion_x / tamCelda + 1;
        int fila = posicion_y / tamCelda + 1;
        temp[0] = fila;
        temp[1] = columna;

        System.out.println("Click en fila " + fila + ", columna " + columna);
        return temp;
    }

    public int[] selectionInOpponentField(MouseEvent e) {
        int inicio_x = (int) (getWidth() * 0.55);
        int inicio_y = (int) (getHeight() * 0.15);
        tamCelda = Math.min(getWidth() / columnas, getHeight() / filas);
        tamCelda = (int) (tamCelda * 0.7);
        int posicion_x = e.getX() - inicio_x;
        int posicion_y = e.getY() - inicio_y;

        if (posicion_x < 0 || posicion_y < 0) {
            return null;
        }
        if (posicion_x >= tamCelda * columnas) {
            return null;
        }
        if (posicion_y >= tamCelda * filas) {
            return null;
        }

        int[] temp = new int[2];
        int columna = posicion_x / tamCelda + 1;
        int fila = posicion_y / tamCelda + 1;
        temp[0] = fila;
        temp[1] = columna;

        System.out.println("Click en fila " + fila + ", columna " + columna);
        return temp;
    }
    
    private Rectangle getRect(int fila, int columna) {
        int inicio_x = (int) (getWidth() * 0.1);
        int inicio_y = (int) (getHeight() * 0.15);

        tamCelda = Math.min(getWidth() / columnas, getHeight() / filas);
        tamCelda = (int) (tamCelda * 0.7);

        int pixelX = inicio_x + (columna - 1) * tamCelda;
        int pixelY = inicio_y + (fila - 1) * tamCelda;

        return new Rectangle(pixelX, pixelY, tamCelda, tamCelda);
    }
    
    public void colorAtack(int[] position, Graphics g) {
        int fila = position[0];
        int columna = position[1];

        Rectangle r = getRect(fila, columna);

        g.setColor(colorAtacked); // ← COLOR QUE QUIERAS PARA EL PRIMERO
        g.fillRect(r.x, r.y, r.width, r.height);
        g.setColor(colorAtacked);
        g.drawRect(r.x, r.y, r.width, r.height);
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        int[] temp = selectionInOpponentField(e);
        int result = round.positionAtacked(temp);
        if(result == -1){
            System.out.println("No había barco");
            Rectangle rect = getRect(temp[0], temp[1]);
            colorAtacked = Color.GRAY;
            repaint(rect);
            //AQUÍ CAMBIAR TURNO
            return;
        }
        if(result == 1){
            System.out.println("Atacó el barco");
            Rectangle rect = getRect(temp[0], temp[1]);
            colorAtacked = Color.RED;
            repaint(rect);
            //Verificar si ya todo el barco fue atacado
            if(round.allAtacked()){
                
            }
            //AQUÍ CAMBIAR TURNO
            
            return;
        }
       
    }

    public void mousePressed(MouseEvent e) {
    }

    public void mouseReleased(MouseEvent e) {
    }

    public void mouseEntered(MouseEvent e) {
    }

    public void mouseExited(MouseEvent e) {
    }
}
