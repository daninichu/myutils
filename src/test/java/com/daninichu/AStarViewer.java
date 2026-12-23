package com.daninichu;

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

        a = new Point(4, 4);
        b = new Point(W / 2, H / 2);
        obstacles[index(b.x, b.y)] = true;
    }

    static final int SCREEN_W = 1440;
    static final int SCREEN_H = 900;
    static final int TILE_SIZE = 8;
    static final int W = (int) Math.ceil(1.0 * SCREEN_W / TILE_SIZE);
    static final int H = (int) Math.ceil(1.0 * SCREEN_H / TILE_SIZE);
    static final float SQRT_2 = (float) Math.sqrt(2.0);

    int[] parents = new int[W * H];
    float[] g = new float[W * H];
    boolean[] obstacles = new boolean[W * H];
    boolean[] visited = new boolean[W * H];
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

        int i = 0;
        int j = 0;
        for(int y = 0; y < H; y++){
            for(int x = 0; x < W; x++){
                if(obstacles[i]){
                    g2.setColor(new Color(100, 100, 100));
                    fillRect(g2, x, y);
                } else if(visited[i]){
                    g2.setColor(new Color(0, 0, 200, 100));
                    fillRect(g2, x, y);
                    j++;
                }
                i++;
            }
        }
        System.out.println("visited, its, n: \n" + j +", "+ it+", "+ n);
        g2.setColor(new Color(200, 100, 200, 100));

        int start = index(a.x, a.y);
        i = index(b.x, b.y);
        while(i != start){
            fillRect(g2, i % W, i / W);
            i = parents[i];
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

    int it,n;
    void aStar(int x1, int y1, int x2, int y2){
        int i1 = index(x1, y1);
        int i2 = index(x2, y2);
        System.arraycopy(obstacles, 0, visited, 0, obstacles.length);
        Arrays.fill(g, Float.POSITIVE_INFINITY);
        g[i1] = 0;
        PriorityQueue pq = new PriorityQueue(1024);
        pq.add(i1, 0);

        it=n=0;
        while(pq.size > 0){
            it++;
            n = Math.max(n, pq.size);
            i1 = pq.poll();
            if(visited[i1])
                continue;
            visited[i1] = true;
            if(i1 == i2)
                break;
            x1 = i1 % W;
            y1 = i1 / W;
            boolean up    = y1 > 0     && !visited[i1 - W];
            boolean down  = y1 < H - 1 && !visited[i1 + W];
            boolean left  = x1 > 0     && !visited[i1 - 1];
            boolean right = x1 < W - 1 && !visited[i1 + 1];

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
                if(left && !visited[i1 - W - 1])
                    relax(pq, i1 - W - 1, x1 - 1, y1 - 1, x2, y2, i1, gCost);
                if(right && !visited[i1 - W + 1])
                    relax(pq, i1 - W + 1, x1 + 1, y1 - 1, x2, y2, i1, gCost);
            }
            if(down){
                if(left && !visited[i1 + W - 1])
                    relax(pq, i1 + W - 1, x1 - 1, y1 + 1, x2, y2, i1, gCost);
                if(right && !visited[i1 + W + 1])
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
        int[] indexes;
        int[] keys;
        float[] priorities;

        PriorityQueue(int capacity){
            indexes = new int[W * H];
            Arrays.fill(indexes, -1);
            keys = new int[capacity];
            priorities = new float[capacity];
        }

        void add(int key, float priority){
            int index = indexes[key];
            if(index <= -1){
                index = size++;
                if(index >= priorities.length){
                    int newCapacity = index << 1;
                    keys = Arrays.copyOf(keys, newCapacity);
                    priorities = Arrays.copyOf(priorities, newCapacity);
                }
            } else if(priority >= priorities[index]){
                return;
            }
            while(index > 0){
                int parent = (index - 1) >>> 1;
                if(priority >= priorities[parent])
                    break;
                indexes[keys[parent]] = index;
                keys[index] = keys[parent];
                priorities[index] = priorities[parent];
                index = parent;
            }
            indexes[key] = index;
            keys[index] = key;
            priorities[index] = priority;
        }

        int poll(){
            int result = keys[0];
            indexes[result] = -1;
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
                indexes[keys[smallest]] = index;
                keys[index] = keys[smallest];
                priorities[index] = priorities[smallest];
                index = smallest;
            }
            indexes[keys[n]] = index;
            keys[index] = keys[n];
            priorities[index] = priority;
            return result;
        }
    }

    @Override
    public void mouseDragged(MouseEvent e){
        int x = (int) Math.floor(1.0 * e.getX() / TILE_SIZE);
        int y = (int) Math.floor(1.0 * e.getY() / TILE_SIZE);
        if(0 > x || 0 > y || x >= W || y >= H)
            return;
        int i = index(x, y);
        if(current != null){
            if(!obstacles[i]){
                current.x = x;
                current.y = y;
            }
        } else{
            if((x != a.x || y != a.y) && (x != b.x || y != b.y)){
                switch(e.getButton()){
                    case MouseEvent.BUTTON1 -> obstacles[i] = true;
                    case MouseEvent.BUTTON3 -> obstacles[i] = false;
                }
            }
        }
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
        int i = index(b.x, b.y);
        if(e.getKeyCode() != KeyEvent.VK_SPACE || !visited[i])
            return;
        int start = index(a.x, a.y);
        if(i == start)
            return;
        while(parents[i] != start)
            i = parents[i];
        int x = i % W;
        int y = i / W;
        a.setLocation(x, y);
        repaint();
    }
}
