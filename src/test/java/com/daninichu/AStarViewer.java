package com.daninichu;

import com.daninichu.util.ArrayGrid;
import com.daninichu.util.BitGrid;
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

        obstacles = new BitGrid(W, H);

        a = new Point(4, 4);
        b = new Point(W / 2, H / 2);
    }

    static final int SCREEN_W = 1440;
    static final int SCREEN_H = 900;
    static final int TILE_SIZE = 8;
    static final int W = (int) Math.ceil(1.0 * SCREEN_W / TILE_SIZE);
    static final int H = (int) Math.ceil(1.0 * SCREEN_H / TILE_SIZE);
    static final int[][] CARDINALS = new int[][]{{0, -1}, {-1, 0}, {1, 0}, {0, 1}};
    static final int[][] DIAGONALS = new int[][]{{-1, -1}, {1, -1}, {-1, 1}, {1, 1}};
    static final double SQRT_2 = Math.sqrt(2.0);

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

        for(int y = 0; y < H; y++){
            for(int x = 0; x < W; x++){
                if(obstacles.get(x, y)){
                    g2.setColor(new Color(100, 100, 100));
                    fillRect(g2, x, y);
                } else if(visited.get(x, y)){
                    g2.setColor(new Color(0, 0, 200, 100));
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

    static void fillRect(Graphics2D g2, int x, int y){
        g2.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
    }

    Node aStar(Point a, Point b){
        visited = new BitGrid(obstacles);
        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingDouble(o -> o.fCost));
        ArrayGrid<Node> nodes = new ArrayGrid<>(W, H);

        Node current = new Node(a.x, a.y, 0, 0, null);
        pq.add(current);
        nodes.set(a, current);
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
            for(int[] dir : CARDINALS){
                int adjX = x + dir[0];
                int adjY = y + dir[1];
                if(!visited.inBounds(adjX, adjY) || visited.get(adjX, adjY))
                    continue;
                double gCost = current.gCost + 1;
                search(nodes, pq, adjX, adjY, b.x, b.y, gCost, current);
            }
            for(int[] dir : DIAGONALS){
                int adjX = x + dir[0];
                int adjY = y + dir[1];
                if(!visited.inBounds(adjX, adjY))
                    continue;
                if(visited.get(adjX, y) || visited.get(x, adjY) || visited.get(adjX, adjY))
                    continue;
                double gCost = current.gCost + SQRT_2;
                search(nodes, pq, adjX, adjY, b.x, b.y, gCost, current);
            }
        }
        return null;
    }

    static void search(ArrayGrid<Node> nodes, PriorityQueue<Node> pq, int x, int y, int targetX, int targetY, double gCost, Node parent){
        Node node = nodes.get(x, y);
        if(node == null || gCost < node.gCost){
            double hCost = Point2D.distance(x, y, targetX, targetY);
            node = new Node(x, y, gCost, gCost + hCost, parent);
            pq.add(node);
            nodes.set(x, y, node);
        }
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
