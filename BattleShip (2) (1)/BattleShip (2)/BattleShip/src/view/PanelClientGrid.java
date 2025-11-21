/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import game.CreateMove;
import game.Round;
import game.Ship;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

/**
 *
 * @author Usuario
 */
public class PanelClientGrid extends JPanel implements MouseListener {

    private final int filas = 10;
    private final int columnas = 10;
    private int tamCelda;
    private Image fondo;
    private CreateMove createMove;
    private int cantPos = 0;
    private int[] posToColor;
    private ArrayList<int[]> colorPositions;

    public PanelClientGrid() {
        addMouseListener(this);
        this.fondo = new ImageIcon(getClass().getResource("/imagenes/fondoMarMorado.png")).getImage();
        this.createMove = new CreateMove();
        this.posToColor = new int[2];
        this.colorPositions = new ArrayList<>();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(fondo, 0, 0, 1280, 720, this);
        drawMyField(g);
        if (cantPos == 1) {
            colorTheFirstPosition(posToColor, g);
        }
        if (cantPos == 2) {
            colorPositions(g);
        }

    }

    public void drawMyField(Graphics g) {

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

    private Rectangle getRect(int fila, int columna) {
        int inicio_x = (int) (getWidth() * 0.1);
        int inicio_y = (int) (getHeight() * 0.15);

        tamCelda = Math.min(getWidth() / columnas, getHeight() / filas);
        tamCelda = (int) (tamCelda * 0.7);

        int pixelX = inicio_x + (columna - 1) * tamCelda;
        int pixelY = inicio_y + (fila - 1) * tamCelda;

        return new Rectangle(pixelX, pixelY, tamCelda, tamCelda);
    }

    public void colorTheFirstPosition(int[] position, Graphics g) {
        int fila = position[0];
        int columna = position[1];

        Rectangle r = getRect(fila, columna);

        g.setColor(Color.GRAY); // ← COLOR QUE QUIERAS PARA EL PRIMERO
        g.fillRect(r.x, r.y, r.width, r.height);
        g.setColor(Color.BLACK);
        g.drawRect(r.x, r.y, r.width, r.height);
    }

    public void colorPositions(Graphics g) {
        for (int[] pos : colorPositions) {
            int fila = pos[0];
            int columna = pos[1];

            Rectangle r = getRect(fila, columna);
            Color colorShip = createMove.getSelectionShip().getColor();
            g.setColor(colorShip); // ← COLOR QUE QUIERAS PARA VARIOS
            g.fillRect(r.x, r.y, r.width, r.height);

            g.setColor(colorShip);
            g.drawRect(r.x, r.y, r.width, r.height);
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
    
    public void delatePositions(){
        cantPos = 0;
        posToColor = new int[2];
        colorPositions.clear();
        createMove.cleanPositions();
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        //Mandar la posición del mouse para obtener la posición en la cuadrícula
        int[] temp = selectionInMyField(e);
        if (temp == null) {
            return;
        }
        //Obtener la lista de las posiciones que ya están ocupadas
        ArrayList<int[]> positionsColor = createMove.positionsReady(temp);
        //Verificar que la posición seleccionada no esté ocupada
        if (positionsColor == null) {
            System.out.println("Posición inválida, no se pinta nada.");
            return;
        }
        //Colorear la posición inicial
        if (positionsColor.size() == 1) {
            cantPos = 1;
            posToColor = positionsColor.get(0);
            Rectangle rect = getRect(posToColor[0], posToColor[1]);
            repaint(rect);
        }
        //Colorear todo el barco
        if (positionsColor.size() > 1) {
            cantPos = 2;
            colorPositions = positionsColor;
            for (int[] pos : positionsColor) {
                Rectangle rect = getRect(pos[0], pos[1]);
                repaint(rect);
            }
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

    public CreateMove getCreateMove() {
        return createMove;
    }

}
