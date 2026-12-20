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

    int[] parents = new int[W * H];
    double[] g = new double[W * H];

    Node aStar(Point a, Point b){
        visited = new BitGrid(obstacles);

        PriorityQueue pq = new PriorityQueue();
        ArrayGrid<Node> nodes = new ArrayGrid<>(W, H);

        Node current = new Node(a.x, a.y, 0, 0, null);
        pq.add(a.x, a.y, 0);
        nodes.set(a, current);
        while(pq.size > 0){
            int x = pq.xs[0];
            int y = pq.ys[0];
            current = nodes.get(x, y);
            pq.poll();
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

    static void search(ArrayGrid<Node> nodes, PriorityQueue pq, int x, int y, int targetX, int targetY, double gCost, Node parent){
        Node node = nodes.get(x, y);
        if(node == null || gCost < node.gCost){
            double hCost = Point2D.distance(x, y, targetX, targetY);
            node = new Node(x, y, gCost, gCost + hCost, parent);
            pq.add(x, y, gCost + hCost);
            nodes.set(x, y, node);
        }
    }

    static class PriorityQueue{
        int size;
        int[] xs, ys;
        double[] priorities;

        PriorityQueue(){
            xs = new int[16];
            ys = new int[16];
            priorities = new double[16];
        }

        void add(int x, int y, double priority){
            int n = size++;
            if(n >= priorities.length){
                int newCapacity = n << 1;
                xs = Arrays.copyOf(xs, newCapacity);
                ys = Arrays.copyOf(ys, newCapacity);
                priorities = Arrays.copyOf(priorities, newCapacity);
            }
            xs[n] = x;
            ys[n] = y;
            priorities[n] = priority;
            siftUp(n);
        }

        void poll(){
            int n = --size;
            xs[0] = xs[n];
            ys[0] = ys[n];
            priorities[0] = priorities[n];
            siftDown(0);
        }

        void siftUp(int index){
            while(index > 0){
                int parent = (index - 1) >> 1;
                if(priorities[index] >= priorities[parent]){
                    break;
                }
                swap(index, parent);
                index = parent;
            }
        }

        void siftDown(int index){
            int n = size;
            while(true){
                int left = (index << 1) + 1;
                int right = left + 1;
                int smallest = index;
                if(left < n){
                    if(priorities[left] < priorities[smallest]){
                        smallest = left;
                    }
                    if(right < n){
                        if(priorities[right] < priorities[smallest]){
                            smallest = right;
                        }
                    }
                }
                if(smallest == index){
                    break;
                }
                swap(index, smallest);
                index = smallest;
            }
        }

        void swap(int a, int b){
            int tempX = xs[a];
            int tempY = ys[a];
            double tempP = priorities[a];

            xs[a] = xs[b];
            ys[a] = ys[b];
            priorities[a] = priorities[b];

            xs[b] = tempX;
            ys[b] = tempY;
            priorities[b] = tempP;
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
