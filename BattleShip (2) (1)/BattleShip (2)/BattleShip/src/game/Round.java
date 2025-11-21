/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package game;

import java.awt.Color;
import static java.awt.Color.BLUE;
import static java.awt.Color.CYAN;
import static java.awt.Color.GREEN;
import static java.awt.Color.ORANGE;
import static java.awt.Color.RED;
import static java.awt.Color.YELLOW;
import java.util.ArrayList;
import java.util.Arrays;

/**
 *
 * @author Usuario
 */
public class Round {

    private ArrayList<ArrayList<int[]>> clientPositions;
    private ArrayList<Ship> atackedClientShips;
    private ArrayList<Ship> atackedEnemyShips;
    private ArrayList<Ship> clientShips;
    private ArrayList<ArrayList<int[]>> enemyPositions;
    private ArrayList<Ship> enemyShips;
    private Turn turn;

    public Round(ArrayList<ArrayList<int[]>> clientPositions, ArrayList<Ship> clientShips, ArrayList<ArrayList<int[]>> enemyPositions, ArrayList<Ship> enemyShips) {
        this.clientPositions = clientPositions;
        this.clientShips = clientShips;
        this.enemyPositions = enemyPositions;
        this.enemyShips = enemyShips;
        this.turn = null;
    }

    public int positionAtacked(int[] position) {
        int[] atacked = shipPosition(position);
        //No hay barco en esa posición
        if (atacked == null) {
            return -1;
        }
        //Si hay barco en esa posición
        int numberShip = atacked[0];
        int numberPosition = atacked[1];
        Ship temp = this.enemyShips.get(numberShip);
        boolean temp2 = temp.getAtackedPositions().get(numberPosition);
        //El barco ya fue atacado
        if (temp2) {
            System.out.println("Ya estaba atacada.");
            return 0;
        } else { //El barco acaba de ser atacado
            this.enemyShips.get(numberShip).getAtackedPositions().set(numberPosition, true);
            System.out.println("Ataque válido.");
        }
        if(shipAtacked(temp)){
            atackedEnemyShips.add(temp);
        }
        return 1;
    }

    public int[] shipPosition(int[] position) {
        int[] temp = new int[2];
        int shipIndex = 0; //barco 
        for (Ship s : this.enemyShips) {
            int posIndex = 0; //posición del barco
            for (int[] pos : s.getPositions()) {
                if (Arrays.equals(pos, position)) {
                    temp[0] = shipIndex;
                    temp[1] = posIndex;
                    return temp;
                }
                posIndex++;
            }
            shipIndex++;
        }
        return null;
    }

    //Verificar que todas las posiciones ya hayan sido atacadas
    public boolean shipAtacked(Ship ship) {
        for (boolean a : ship.getAtackedPositions()) {
            if (a == false) {
                return false;
            }
        }
        ship.setEstado(true);
        return true;
    }

    public boolean allAtacked() {
        for(Ship s: this.enemyShips){
            if(!s.getEstado()){
                return false;
            }
            return true;
        }
        return true;
    }

    
    public ArrayList<ArrayList<int[]>> getShipPositions() {
        return clientPositions;
    }

    public ArrayList<Ship> getShips() {
        return this.clientShips;
    }

    public void setShipPositions(ArrayList<ArrayList<int[]>> shipPositions) {
        this.clientPositions = shipPositions;
    }

    public void setShips(ArrayList<Ship> ships) {
        this.clientShips = ships;
    }

    

    /*
    public static Round generateDefaultEnemyRound() {

        Round r = new Round();

        // Como Round() añade barcos por defecto en su constructor,
        // limpiamos la lista para añadir aquí los barcos explícitos que queremos.
        r.getShips().clear();

        // ---------------------
        // Barco de tamaño 5
        // ---------------------
        Ship s5 = new Ship(5, CYAN);
        s5.getPositions().add(new int[]{4, 1});
        s5.getPositions().add(new int[]{5, 1});
        s5.getPositions().add(new int[]{6, 1});
        s5.getPositions().add(new int[]{7, 1});
        s5.getPositions().add(new int[]{8, 1});
        r.getShips().add(s5);

        // ---------------------
        // Barco de tamaño 4
        // ---------------------
        Ship s4 = new Ship(4, BLUE);
        s4.getPositions().add(new int[]{1, 1});
        s4.getPositions().add(new int[]{1, 2});
        s4.getPositions().add(new int[]{1, 3});
        s4.getPositions().add(new int[]{1, 4});
        r.getShips().add(s4);

        // ---------------------
        // Barco de tamaño 3
        // ---------------------
        Ship s3_1 = new Ship(3, GREEN);
        s3_1.getPositions().add(new int[]{3, 6});
        s3_1.getPositions().add(new int[]{4, 6});
        s3_1.getPositions().add(new int[]{5, 6});
        r.getShips().add(s3_1);

        // ---------------------
        // Segundo barco de tamaño 3
        // ---------------------
        Ship s3_2 = new Ship(3, YELLOW);
        s3_2.getPositions().add(new int[]{7, 2});
        s3_2.getPositions().add(new int[]{7, 3});
        s3_2.getPositions().add(new int[]{7, 4});
        r.getShips().add(s3_2);

        // ---------------------
        // Barco de tamaño 2
        // ---------------------
        Ship s2 = new Ship(2, ORANGE);
        s2.getPositions().add(new int[]{9, 8});
        s2.getPositions().add(new int[]{10, 8});
        r.getShips().add(s2);

        // Opcional: definir selectionShip por defecto (si lo necesitas)
        if (!r.getShips().isEmpty()) {
            r.setSelectionShip(r.getShips().get(0));
        }

        return r;

    }
    
     */
}
