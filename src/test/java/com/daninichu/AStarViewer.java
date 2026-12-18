package com.daninichu;

import com.daninichu.util.ArrayGrid;
import com.daninichu.util.BitGrid;
import com.daninichu.util.Grids;
import com.daninichu.util.Stopwatch;

import javax.swing.*;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.util.Comparator;
import java.util.PriorityQueue;

class AStarViewer extends AbstractViewer{
    public static void main(String[] args){
        SwingUtilities.invokeLater(AStarViewer::new);
    }

    AStarViewer(){
        super("A* Viewer", SCREEN_W, SCREEN_H);

        obstacles = new BitGrid(
                (int) Math.ceil(1.0 * SCREEN_W / TILE_SIZE),
                (int) Math.ceil(1.0 * SCREEN_H / TILE_SIZE)
        );
        visited = new BitGrid(obstacles.width, obstacles.height);

        a = new Point(4, 4);
        b = new Point(obstacles.width/2, obstacles.height/2);
    }

    static final int SCREEN_W = 1440;
    static final int SCREEN_H = 900;

    static final int TILE_SIZE = 8;
    static final int[][] DIRECTIONS = new int[][]{
            {0, 1},
            {1, 0},
            {0, -1},
            {-1, 0}
    };

    BitGrid obstacles, visited;
    Point a, b, current;

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        Stopwatch stopwatch = new Stopwatch();
        Node current = aStar(a, b);
        for(int i = 0; i < 100; i++){
            current = aStar(a, b);
        }
        System.out.println(stopwatch.millis()+"ms");

        g2.setColor(new Color(100, 100, 100));
        for(int y = 0; y < obstacles.height; y++){
            for(int x = 0; x < obstacles.width; x++){
                if(obstacles.get(x, y)){
                    fillRect(g2, x, y);
                }
            }
        }
        g2.setColor(new Color(0, 0, 200, 100));
        for(int y = 0; y < obstacles.height; y++){
            for(int x = 0; x < obstacles.width; x++){
                if(visited.get(x, y)){
                    fillRect(g2, x, y);
                }
            }
        }
        g2.setColor(new Color(200, 100, 200, 100));
        while(current != null){
            fillRect(g2, current.x, current.y);
            current = current.parent;
        }

        g2.setColor(new Color(100, 100, 255));
        fillRect(g2, b.x, b.y);
        g2.setColor(new Color(255, 100, 100));
        fillRect(g2, a.x, a.y);
    }

    private static void fillRect(Graphics2D g2, int x, int y){
        g2.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
    }

    Node aStar(Point a, Point b){
        visited.clear();
        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingDouble(o -> o.fCost));
        ArrayGrid<Node> g = new ArrayGrid<>(obstacles.width, obstacles.height);

        Node current = new Node(a.x, a.y, 0, 0, null);
        pq.add(current);
        g.set(a, current);
        while(!pq.isEmpty()){
            current = pq.poll();
            int x = current.x;
            int y = current.y;
            if(visited.get(x, y)){
                continue;
            }
            if(x == b.x && y == b.y){
                return current;
            }
            visited.set(x, y);
            for(int[] dir : DIRECTIONS){
                int adjX = x + dir[0];
                int adjY = y + dir[1];
                if(!obstacles.inBounds(adjX, adjY) || obstacles.get(adjX, adjY) || visited.get(adjX, adjY)){
                    continue;
                }
                double gCost = current.gCost + Point2D.distance(x, y, adjX, adjY);
                Node node = g.get(adjX, adjY);
                if(node == null || gCost < node.gCost){
                    double hCost = Point2D.distance(adjX, adjY, b.x, b.y);
                    node = new Node(adjX, adjY, gCost, gCost + hCost, current);
                    g.set(adjX, adjY, node);
                    pq.add(node);
                }
            }
        }
        return null;
    }

    static class Node{
        final int x, y;
        final double gCost, fCost;
        final Node parent;

        Node(int x, int y, double gCost, double fCost, Node parent){
            this.x = x;
            this.y = y;
            this.gCost = gCost;
            this.fCost = fCost;
            this.parent = parent;
        }
    }

    @Override
    public void mouseDragged(MouseEvent e){
        int x = (int) Math.floor(1.0 * e.getX() / TILE_SIZE);
        int y = (int) Math.floor(1.0 * e.getY() / TILE_SIZE);
        if(current != null){
            if(obstacles.inBounds(x, y) && !obstacles.get(x, y)){
                current.x = x;
                current.y = y;
            }
        } else if(obstacles.inBounds(x, y) && (x != a.x || y != a.y) && (x != b.x || y != b.y)){
            switch(e.getButton()){
                case MouseEvent.BUTTON1 -> obstacles.set(x, y, true);
                case MouseEvent.BUTTON3 -> obstacles.set(x, y, false);
            }
        }
        mouseMoved(e);
        repaint();
    }

    @Override
    public void mousePressed(MouseEvent e){
        int x = (int) Math.floor(1.0 * e.getX() / TILE_SIZE);
        int y = (int) Math.floor(1.0 * e.getY() / TILE_SIZE);
        if(a.x == x && a.y == y){
            current = a;
        } else if(b.x == x && b.y == y){
            current = b;
        } else{
            current = null;
        }
        mouseDragged(e);
    }
}
