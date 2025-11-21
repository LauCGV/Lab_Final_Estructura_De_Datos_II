/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package game;

import static java.awt.Color.BLUE;
import static java.awt.Color.CYAN;
import static java.awt.Color.GREEN;
import static java.awt.Color.ORANGE;
import static java.awt.Color.YELLOW;
import java.util.ArrayList;
import java.util.Arrays;

/**
 *
 * @author Usuario
 */
public class CreateMove {
    private ArrayList<Ship> ships;
    private Ship selectionShip;
    
    public CreateMove(){
        this.ships = new ArrayList<>();
        createShips();
        this.selectionShip = ships.get(0);
    }
    
    //Crear los barcos del jugador
    public void createShips() {
        this.ships.add(new Ship(2, ORANGE));
        this.ships.add(new Ship(3, YELLOW));
        this.ships.add(new Ship(3, GREEN));
        this.ships.add(new Ship(4, BLUE));
        this.ships.add(new Ship(5,CYAN));
    }
    
    //Obtener las posiciones que ya están ocupadas
    public ArrayList<int[]> positionsReady(int[] shipPosition) {
        if (!addPositionShip(shipPosition)) {
            return null;
        }
        return selectionShip.getPositions();
    }

    //Añadir una nueva posición al barco seleccionado
    public boolean addPositionShip(int[] newPosition) {
        ArrayList<int[]> temp = selectionShip.getPositions();
        //Determinar si es la primera posición ingresada
        if (temp.isEmpty()) {
            return firstPositionShip(newPosition);
        }
        //Añadir las posiciones restantes a partir de la última
        return lastPositionShip(newPosition);

    }

    //Añadir la primera posición
    public boolean firstPositionShip(int[] firstPosition) {
        for (Ship s : ships) {
            //No tener en cuenta el propio barco
            if (s == selectionShip) {
                continue;
            }
            //Comprobar que ningun otro barco contenga la posición seleccionada
            for (int[] pos : s.getPositions()) {
                if (Arrays.equals(firstPosition, pos)) {
                    return false;
                }
            }
        }
        //Añadir la nueva posición a la lista de posiciones del barco seleccionado
        selectionShip.getPositions().add(firstPosition);
        selectionShip.getAtackedPositions().add(false);
        return true;
    }

    //Añadir la última posición 
    public boolean lastPositionShip(int[] lastPosition) {
        boolean vertical = false;
        boolean horizontal = false;
        int[] firstPosition = selectionShip.getPositions().get(0);
        int distance = 0;
        
        //Verificar si es vertical u horizontal
        if (firstPosition[0] == lastPosition[0]) {
            distance = Math.abs(firstPosition[1] - lastPosition[1]);
            horizontal = true;
        }
        if (firstPosition[1] == lastPosition[1]) {
            distance = Math.abs(firstPosition[0] - lastPosition[0]);
            vertical = true;
        }

        if (!vertical && !horizontal) {
            return false;
        }
        //Verificar que cumpla con el debido tamaño del barco
        if (distance != selectionShip.getSize() - 1) {
            return false;
        }
        
        //Verificar que las posiciones intermedias no se superpongan con las de otro barco
        if (!middlePositionShipFree(firstPosition, lastPosition)) {
            return false;
        }
        
        //Añadir las posiciones a la nueva lista de barcos
        selectionShip.getPositions().add(lastPosition);
        selectionShip.getAtackedPositions().add(false);
        return true;
    }

    //Añadir las posiciones intermedias 
    public boolean middlePositionShipFree(int[] firstPosition, int[] lastPosition) {
        int firstRow = firstPosition[0];
        int firstColum = firstPosition[1];
        int lastRow = lastPosition[0];
        int lastColum = lastPosition[1];

        //Verificar que cada casilla vertical esté vacía
        if (firstColum == lastColum) {
            int start = Math.min(firstRow, lastRow);
            int end = Math.max(firstRow, lastRow);
            for (int r = start + 1; r < end; r++) {
                int[] pos = new int[]{r, firstColum};
                if (positionOcuppited(pos)) {
                    return false;
                }
            }
            //Añadir las posiciones a la lista del barco seleccionado
            for (int r = start + 1; r < end; r++) {
                selectionShip.getPositions().add(new int[]{r, firstColum});
                selectionShip.getAtackedPositions().add(false);
            }
        }

        //Verificar que cada sailla horizontal esté vacía
        if (firstRow == lastRow) {
            int start = Math.min(firstColum, lastColum);
            int end = Math.max(firstColum, lastColum);
            for (int c = start + 1; c < end; c++) {
                int[] pos = new int[]{firstRow, c};
                if (positionOcuppited(pos)) {
                    return false;
                }
            }
            for (int c = start + 1; c < end; c++) {
                selectionShip.getPositions().add(new int[]{firstRow, c});
                selectionShip.getAtackedPositions().add(false);
            }
        }
        return true;
    }

    public boolean positionOcuppited(int[] position) {
        for (Ship s : this.ships) {
            for (int[] pos : s.getPositions()) {
                if (Arrays.equals(pos, position)) {
                    return true;
                }
            }
        }
        return false;
    }

    //Verificar que el barco tenga todas sus posiciones
    public boolean allShipsAreCorrect() {
        for (Ship ship : this.ships) {
            if (ship.getPositions().size() != ship.getSize()) {
                return false;
            }
        }
        return true;
    }
    
    public void cleanPositions(){       
        for (Ship s: this.ships){
            s.getPositions().clear();
            s.getAtackedPositions().clear();
        }
    }

    public ArrayList<Ship> getShips() {
        return this.ships;
    }

    public Ship getSelectionShip() {
        return selectionShip;
    }

    public void setShips(ArrayList<Ship> ships) {
        this.ships = ships;
    }

    public void setSelectionShip(Ship selectionShip) {
        this.selectionShip = selectionShip;
    }
}
