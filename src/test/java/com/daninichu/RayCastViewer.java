package com.daninichu;

import com.daninichu.math.Vector2D;
import com.daninichu.util.BitGrid;
import com.daninichu.util.Stopwatch;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;

class RayCastViewer extends AbstractViewer{
    public static void main(String[] args){
        SwingUtilities.invokeLater(RayCastViewer::new);
    }

    RayCastViewer(){
        super("Ray Cast Viewer", SCREEN_W, SCREEN_H);

        grid = new BitGrid(
                (int) Math.ceil(1.0 * SCREEN_W / TILE_SIZE),
                (int) Math.ceil(1.0 * SCREEN_H / TILE_SIZE)
        );
        a = new Point(100, 100);
        b = new Point(300, 300);
    }

    static final int SCREEN_W = 800;
    static final int SCREEN_H = 600;

    static final int TILE_SIZE = 20;
    static final int RADIUS = 8;

    BitGrid grid;
    Point a, b, current;
    double rayDist;

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        Stopwatch stopwatch = new Stopwatch();
        dda(g2);
        System.out.println(stopwatch.micros()+"µs");

        for(int y = 0; y < grid.height; y++){
            for(int x = 0; x < grid.width; x++){
                if(grid.get(x, y)){
                    g2.setColor(new Color(100, 220, 220, 100));
                    g2.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                }
                g2.setColor(new Color(255, 255, 255, 20));
                g2.drawRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }

        g2.setColor(Color.WHITE);
        g2.setStroke(
                new BasicStroke(
                        1,
                        BasicStroke.CAP_SQUARE,
                        BasicStroke.JOIN_MITER,
                        1,
                        new float[]{4, 10},
                        0
                )
        );
        Vector2D v = new Vector2D.Double(b.getX() - a.getX(), b.getY() - a.getY());
        v.setLen(rayDist);
        v.add(a.x, a.y);
        g2.drawLine(b.x, b.y, (int) v.getX(), (int) v.getY());

        g2.setStroke(new BasicStroke());
        g2.drawLine(a.x, a.y, (int) v.getX(), (int) v.getY());
        g2.drawOval((int) (v.getX() - RADIUS / 2), (int) (v.getY() - RADIUS / 2), RADIUS, RADIUS);

        renderPoint(g2, new Color(100, 100, 255), b);
        renderPoint(g2, new Color(255, 100, 100), a);
    }

    void renderPoint(Graphics2D g2, Color color, Point p){
        g2.setColor(color);
        g2.fillOval(p.x - RADIUS, p.y - RADIUS, 2 * RADIUS, 2 * RADIUS);
        g2.setColor(Color.WHITE);
        g2.drawOval(p.x - RADIUS, p.y - RADIUS, 2 * RADIUS, 2 * RADIUS);
    }

    void dda(Graphics2D g2){
        double dx = b.getX() - a.getX();
        double dy = b.getY() - a.getY();
        double slope = dy / dx;
        double deltaRayDistX = Math.sqrt(1 + slope * slope);
        slope = dx / dy;
        double deltaRayDistY = Math.sqrt(1 + slope * slope);
        double dist = Math.sqrt(dx * dx + dy * dy);

        int stepX = (int) Math.signum(dx);
        int stepY = (int) Math.signum(dy);
        int cellX = (int) Math.floor(a.getX() / TILE_SIZE);
        int cellY = (int) Math.floor(a.getY() / TILE_SIZE);

        double rayDistX, rayDistY;
        if(stepX < 0){
            rayDistX = (a.getX() - cellX * TILE_SIZE) * deltaRayDistX;
        } else{
            rayDistX = ((cellX + 1) * TILE_SIZE - a.getX()) * deltaRayDistX;
        }
        if (stepY < 0){
            rayDistY = (a.getY() - cellY * TILE_SIZE) * deltaRayDistY;
        } else{
            rayDistY = ((cellY + 1) * TILE_SIZE - a.getY()) * deltaRayDistY;
        }

        g2.setColor(new Color(220, 100, 220, 100));
        deltaRayDistX *= TILE_SIZE;
        deltaRayDistY *= TILE_SIZE;
        rayDist = 0;
        while(rayDist < dist && grid.inBounds(cellX, cellY)){
            g2.fillRect(cellX * TILE_SIZE, cellY * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            if(grid.get(cellX, cellY)){
                break;
            }
            if(rayDistX <= rayDistY){
                cellX += stepX;
                rayDist = rayDistX;
                rayDistX += deltaRayDistX;
            } else{
                cellY += stepY;
                rayDist = rayDistY;
                rayDistY += deltaRayDistY;
            }
        }
        rayDist = Math.min(rayDist, dist);
    }

    @Override
    public void mouseDragged(MouseEvent e){
        if(current == null){
            int x = (int) Math.floor(1.0 * e.getX() / TILE_SIZE);
            int y = (int) Math.floor(1.0 * e.getY() / TILE_SIZE);
            if(grid.inBounds(x, y)){
                switch(e.getButton()){
                    case MouseEvent.BUTTON1 -> grid.set(x, y, true);
                    case MouseEvent.BUTTON3 -> grid.set(x, y, false);
                }
            }
        } else{
            current.x = Math.clamp(e.getX(), RADIUS, SCREEN_W - RADIUS);
            current.y = Math.clamp(e.getY(), RADIUS, SCREEN_H - RADIUS);
        }
        repaint();
    }

    @Override
    public void mousePressed(MouseEvent e){
        if(a.distanceSq(e.getX(), e.getY()) <= RADIUS * RADIUS){
            current = a;
        } else if(b.distanceSq(e.getX(), e.getY()) <= RADIUS * RADIUS){
            current = b;
        } else{
            current = null;
        }
        mouseDragged(e);
    }
}
