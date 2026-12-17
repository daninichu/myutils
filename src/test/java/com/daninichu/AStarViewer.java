package com.daninichu;

import com.daninichu.util.BitGrid;
import com.daninichu.util.Grids;
import com.daninichu.util.Stopwatch;

import javax.swing.*;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.PriorityQueue;
import java.util.Set;

class AStarViewer extends AbstractViewer{
    public static void main(String[] args){
        SwingUtilities.invokeLater(AStarViewer::new);
    }

    AStarViewer(){
        super("A* Viewer", SCREEN_W, SCREEN_H);

        grid = new BitGrid(
                (int) Math.ceil(1.0 * SCREEN_W / TILE_SIZE),
                (int) Math.ceil(1.0 * SCREEN_H / TILE_SIZE)
        );
        a = new Point(4, 4);
        b = new Point(grid.width/2, grid.height/2);
    }

    static final int SCREEN_W = 1440;
    static final int SCREEN_H = 900;

    static final int TILE_SIZE = 6;

    BitGrid grid;
    Point a, b, current;

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        for(int y = 0; y < grid.height; y++){
            for(int x = 0; x < grid.width; x++){
                if(grid.get(x, y)){
                    g2.setColor(new Color(100, 100, 100));
                    g2.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                }
//                g2.setColor(new Color(255, 255, 255, 20));
//                g2.drawRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }

        Stopwatch stopwatch = new Stopwatch();
        Node current = aStar(a, b);
        System.out.println(n);
        System.out.println(stopwatch.millis()+"ms");

        while(current != null){
            renderPoint(g2, new Color(200, 100, 200, 100), new Point(current.x, current.y));
            g2.setColor(Color.WHITE);
            current = current.parent;
        }
        renderPoint(g2, new Color(100, 100, 255), b);
        renderPoint(g2, new Color(255, 100, 100), a);
    }

    void renderPoint(Graphics2D g2, Color color, Point p){
        g2.setColor(color);
        g2.fillRect(p.x * TILE_SIZE, p.y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
    }

        int n;
    Node aStar(Point a, Point b){
        PriorityQueue<Node> pq = new PriorityQueue<>();
        Set<Point> visited = new HashSet<>();
        Node current = new Node(a.x, a.y, 0, h(a.x, a.y, b.x, b.y), null);
        pq.add(current);
        n = 0;
        while(!pq.isEmpty()){
            n=Math.max(n,pq.size());
            current = pq.poll();
            if(current.x == b.x && current.y == b.y){
                return current;
            }
            if(!visited.add(new Point(current.x, current.y))){
                continue;
            }
            for(Point adj : Grids.neighbors(current.x, current.y)){
                if(!grid.inBounds(adj.x, adj.y) || grid.get(adj.x, adj.y)){
                    continue;
                }
                if(visited.contains(adj)){
                    continue;
                }
                int gCost = current.gCost + 1;
                int hCost = h(adj.x, adj.y, b.x, b.y);
                Node node = new Node(adj.x, adj.y, gCost, gCost + hCost, current);
                pq.add(node);
            }
        }
        return null;
    }

    int h(int x1, int y1, int x2, int y2){
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    static class Node implements Comparable<Node>{
        int x, y, gCost, fCost;
        Node parent;

        Node(int x, int y, int gCost, int fCost, Node parent){
            this.x = x;
            this.y = y;
            this.gCost = gCost;
            this.fCost = fCost;
            this.parent = parent;
        }

        public int compareTo(Node o){
            return fCost - o.fCost;
        }

        @Override
        public String toString(){
            return "(" + x + ", " + y + ", " + parent + ")";
        }
    }

    @Override
    public void mouseDragged(MouseEvent e){
        int x = (int) Math.floor(1.0 * e.getX() / TILE_SIZE);
        int y = (int) Math.floor(1.0 * e.getY() / TILE_SIZE);
        if(current != null){
            if(grid.inBounds(x, y) && !grid.get(x, y)){
                current.x = x;
                current.y = y;
            }
        } else if(grid.inBounds(x, y) && (x != a.x || y != a.y) && (x != b.x || y != b.y)){
            switch(e.getButton()){
                case MouseEvent.BUTTON1 -> grid.set(x, y, true);
                case MouseEvent.BUTTON3 -> grid.set(x, y, false);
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
