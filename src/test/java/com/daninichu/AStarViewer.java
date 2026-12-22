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
    static final float SQRT_2 = (float) Math.sqrt(2.0);

    int[] parents = new int[W * H];
    float[] g = new float[W * H];
    BitGrid obstacles, visited;
    Point a, b, current;

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        Stopwatch stopwatch = new Stopwatch();
        aStar(a.x, a.y, b.x, b.y);
        for(int i = 0; i < 100; i++){
            aStar(a.x, a.y, b.x, b.y);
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

        int start = index(a.x, a.y);
        int current = index(b.x, b.y);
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

    static int index(int x, int y){
        return y * W + x;
    }

    void aStar(int x1, int y1, int x2, int y2){
        int i1 = index(x1, y1);
        int i2 = index(x2, y2);
        visited = new BitGrid(obstacles);
        Arrays.fill(g, Float.POSITIVE_INFINITY);
        g[i1] = 0;
        PriorityQueue pq = new PriorityQueue(1024);
        pq.add(i1, 0);

        while(pq.size > 0){
            i1 = pq.points[0];
            pq.poll();
            if(visited.get(i1))
                continue;
            visited.set(i1);
            if(i1 == i2)
                break;
            x1 = i1 % W;
            y1 = i1 / W;
            boolean up    = y1 > 0     && !visited.get(i1 - W);
            boolean down  = y1 < H - 1 && !visited.get(i1 + W);
            boolean left  = x1 > 0     && !visited.get(i1 - 1);
            boolean right = x1 < W - 1 && !visited.get(i1 + 1);

            float gCost = g[i1] + 1;
            if(up)
                relax(pq, i1 - W, x1, y1 - 1, x2, y2, i1, gCost);
            if(down)
                relax(pq, i1 + W, x1, y1 + 1, x2, y2, i1, gCost);
            if(left)
                relax(pq, i1 - 1, x1 - 1, y1, x2, y2, i1, gCost);
            if(right)
                relax(pq, i1 + 1, x1 + 1, y1, x2, y2, i1, gCost);

            gCost = g[i1] + SQRT_2;
            if(up){
                if(left && !visited.get(i1 - W - 1))
                    relax(pq, i1 - W - 1, x1 - 1, y1 - 1, x2, y2, i1, gCost);
                if(right && !visited.get(i1 - W + 1))
                    relax(pq, i1 - W + 1, x1 + 1, y1 - 1, x2, y2, i1, gCost);
            }
            if(down){
                if(left && !visited.get(i1 + W - 1))
                    relax(pq, i1 + W - 1, x1 - 1, y1 + 1, x2, y2, i1, gCost);
                if(right && !visited.get(i1 + W + 1))
                    relax(pq, i1 + W + 1, x1 + 1, y1 + 1, x2, y2, i1, gCost);
            }
        }
    }

    void relax(PriorityQueue pq, int i, int x1, int y1, int x2, int y2, int p, float gCost){
        if(gCost < g[i]){
            parents[i] = p;
            g[i] = gCost;
            float hCost = (float) Point2D.distance(x1, y1, x2, y2);
            pq.add(i, gCost + hCost);
        }
    }

    static class PriorityQueue{
        int size;
        int[] points;
        float[] priorities;

        PriorityQueue(int capacity){
            points = new int[capacity];
            priorities = new float[capacity];
        }

        void add(int i, float priority){
            int n = size++;
            if(n >= priorities.length){
                int newCapacity = n << 1;
                points = Arrays.copyOf(points, newCapacity);
                priorities = Arrays.copyOf(priorities, newCapacity);
            }
            int index = n;
            while(index > 0){
                int parent = (index - 1) >>> 1;
                if(priority >= priorities[parent])
                    break;
                points[index] = points[parent];
                priorities[index] = priorities[parent];
                index = parent;
            }
            points[index] = i;
            priorities[index] = priority;
        }

        void poll(){
            int n = --size;
            float priority = priorities[n];
            int index = 0;
            int half = n >>> 1;
            while(index < half){
                int smallest = (index << 1) + 1;
                int right = smallest + 1;
                if(right < n)
                    smallest = priorities[right] < priorities[smallest]? right : smallest;
                if(priorities[smallest] >= priority)
                    break;
                points[index] = points[smallest];
                priorities[index] = priorities[smallest];
                index = smallest;
            }
            points[index] = points[n];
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
            int start = index(a.x, a.y);
            int current = index(b.x, b.y);
            if(current == start)
                return;
            while(parents[current] != start)
                current = parents[current];
            int x = current % W;
            int y = current / W;
            a.setLocation(x, y);
            repaint();
        }
    }
}
