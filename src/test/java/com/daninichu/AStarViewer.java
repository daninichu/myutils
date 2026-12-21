package com.daninichu;

import com.daninichu.util.BitGrid;
import com.daninichu.util.Stopwatch;

import javax.swing.*;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.util.Arrays;

class AStarViewer extends AbstractViewer{
    public static void main(String[] args){
        SwingUtilities.invokeLater(AStarViewer::new);
    }

    AStarViewer(){
        super("A* Viewer", SCREEN_W, SCREEN_H);

        obstacles = new BitGrid(W, H);

        a = new Point(4, 4);
        b = new Point(W / 2, H / 2);
        obstacles.set(b);
    }

    static final int SCREEN_W = 1440;
    static final int SCREEN_H = 900;
    static final int TILE_SIZE = 8;
    static final int W = (int) Math.ceil(1.0 * SCREEN_W / TILE_SIZE);
    static final int H = (int) Math.ceil(1.0 * SCREEN_H / TILE_SIZE);
    static final int[][] CARDINALS = new int[][]{{0, -1}, {-1, 0}, {1, 0}, {0, 1}};
    static final int[][] DIAGONALS = new int[][]{{-1, -1}, {1, -1}, {-1, 1}, {1, 1}};
    static final float SQRT_2 = (float) Math.sqrt(2.0);

    final int[] parents = new int[W * H];
    final float[] g = new float[W * H];
    BitGrid obstacles, visited;
    Point a, b, current;

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        Stopwatch stopwatch = new Stopwatch();
        aStar(a, b);
        for(int i = 0; i < 100; i++){
            aStar(a, b);
        }
        System.out.println(stopwatch.millis()+"ms");
        System.out.println(visited.cardinality());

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

        int start = a.y * W + a.x;
        int current = b.y * W + b.x;
        while(current != start){
            fillRect(g2, current % W, current / W);
            current = parents[current];
        }

        g2.setColor(new Color(100, 100, 255));
        fillRect(g2, b.x, b.y);
        g2.setColor(new Color(255, 100, 100));
        fillRect(g2, a.x, a.y);
    }

    static void fillRect(Graphics2D g2, int x, int y){
        g2.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
    }

    void aStar(Point a, Point b){
        visited = new BitGrid(obstacles);
        Arrays.fill(g, Float.POSITIVE_INFINITY);
        int current = a.y * W + a.x;
        int target = b.y * W + b.x;
        g[current] = 0;
        PriorityQueue pq = new PriorityQueue(1024);

        pq.add(a.x, a.y, 0);
        while(pq.size > 0){
            int x = pq.xs[0];
            int y = pq.ys[0];
            current = y * W + x;
            pq.poll();
            if(visited.get(current)){
                continue;
            }
            visited.set(current);
            if(current == target){
                break;
            }
            float gCost = g[current] + 1;
            for(int[] dir : CARDINALS){
                int adjX = x + dir[0];
                int adjY = y + dir[1];
                if(!visited.inBounds(adjX, adjY))
                    continue;
                int adjI = adjY * W + adjX;
                if(visited.get(adjI))
                    continue;
                search(pq, adjX, adjY, adjI, b.x, b.y, current, gCost);
            }
            gCost = g[current] + SQRT_2;
            for(int[] dir : DIAGONALS){
                int adjX = x + dir[0];
                int adjY = y + dir[1];
                if(!visited.inBounds(adjX, adjY))
                    continue;
                int adjI = adjY * W + adjX;
                if(visited.get(adjX, y) || visited.get(x, adjY) || visited.get(adjI))
                    continue;
                search(pq, adjX, adjY, adjI, b.x, b.y, current, gCost);
            }
        }
    }

    void search(PriorityQueue pq, int x, int y, int i, int targetX, int targetY, int parent, float gCost){
        if(gCost < g[i]){
            float hCost = (float) Point2D.distance(x, y, targetX, targetY);
            pq.add(x, y, gCost + hCost);
            parents[i] = parent;
            g[i] = gCost;
        }
    }

    static class PriorityQueue{
        int size;
        int[] xs, ys;
        float[] priorities;

        PriorityQueue(int capacity){
            xs = new int[capacity];
            ys = new int[capacity];
            priorities = new float[capacity];
        }

        void add(int x, int y, float priority){
            int n = size++;
            if(n >= priorities.length){
                int newCapacity = n << 1;
                xs = Arrays.copyOf(xs, newCapacity);
                ys = Arrays.copyOf(ys, newCapacity);
                priorities = Arrays.copyOf(priorities, newCapacity);
            }
            int index = n;
            while(index > 0){
                int parent = (index - 1) >> 1;
                if(priority >= priorities[parent])
                    break;
                xs[index] = xs[parent];
                ys[index] = ys[parent];
                priorities[index] = priorities[parent];
                index = parent;
            }
            xs[index] = x;
            ys[index] = y;
            priorities[index] = priority;
        }

        void poll(){
            int n = --size;
            float priority = priorities[n];
            int index = 0;
            while(true){
                int smallest = (index << 1) + 1;
                if(smallest >= n)
                    break;
                int right = smallest + 1;
                if(right < n)
                    smallest = priorities[right] < priorities[smallest]? right : smallest;
                if(priorities[smallest] >= priority)
                    break;
                xs[index] = xs[smallest];
                ys[index] = ys[smallest];
                priorities[index] = priorities[smallest];
                index = smallest;
            }
            xs[index] = xs[n];
            ys[index] = ys[n];
            priorities[index] = priority;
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

    @Override
    public void keyPressed(KeyEvent e){
        if(e.getKeyCode() == KeyEvent.VK_SPACE && visited.get(b)){
            int start = a.y * W + a.x;
            int current = b.y * W + b.x;
            while(current != start && parents[current] != start){
                current = parents[current];
            }
            int x = current % W;
            int y = current / W;
            a.setLocation(x, y);
            repaint();
        }
    }
}
