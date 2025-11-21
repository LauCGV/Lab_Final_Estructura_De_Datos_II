/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package game;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;

/**
 *
 * @author Usuario
 */
public class Ship {

    private ArrayList<int[]> positions;  
    private int size;
    private Color color;
    private boolean estado;
    private ArrayList<Boolean> atackedPositions;

    public Ship(int size, Color color) {
        this.positions = new ArrayList<>();
        this.atackedPositions = new ArrayList<>();
        this.size = size;
        this.color = color;
        this.estado = false;
    }

    public ArrayList<int[]> getPositions() {
        return positions;
    }

    public int getSize() {
        return size;
    }

    public void setPositions(ArrayList<int[]> positions) {
        this.positions = positions;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public boolean getEstado() {
        return estado;
    }

    public ArrayList<Boolean> getAtackedPositions() {
        return atackedPositions;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public void setAtackedPositions(ArrayList<Boolean> atackedPositions) {
        this.atackedPositions = atackedPositions;
    }
    
    
}
