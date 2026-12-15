package com.daninichu.util;

import java.awt.Point;
import java.util.Arrays;

public class BitGrid{
    public final int width, height;
    private long[] words;

    public BitGrid(int width, int height){
        if(width < 1 || height < 1)
            throw new IllegalArgumentException("width and height must be positive");
        this.width = width;
        this.height = height;
        words = new long[wordIndex(width * height - 1) + 1];
    }

    public BitGrid(BitGrid grid){
        this(grid.width, grid.height);
        System.arraycopy(grid.words, 0, words, 0, words.length);
    }

    public int length(){
        return width * height;
    }

    public boolean inBounds(int x, int y){
        return 0 <= x && x < width && 0 <= y && y < height;
    }

    private void checkInBounds(int x, int y){
        if(!inBounds(x, y)){
            throw new IndexOutOfBoundsException("Point (" + x + ',' + y +
                    ") out of bounds for dimensions " + width + 'x' + height);
        }
    }

    private int bitIndex(int x, int y){
        return y * width + x;
    }

    private static int wordIndex(int bitIndex){
        return bitIndex >> 6;
    }

    public boolean get(Point p){
        return get(bitIndex(p.x, p.y));
    }

    public boolean get(int x, int y){
        checkInBounds(x, y);
        return get(bitIndex(x, y));
    }

    public boolean get(int bitIndex){
        return (words[wordIndex(bitIndex)] & (1L << bitIndex)) != 0;
    }

    public void set(Point p, boolean value){
        set(bitIndex(p.x, p.y), value);
    }

    public void set(int x, int y, boolean value){
        checkInBounds(x, y);
        set(bitIndex(x, y), value);
    }

    public void set(int bitIndex, boolean value){
        if(value)
            set(bitIndex);
        else
            clear(bitIndex);
    }

    public void set(Point p){
        set(bitIndex(p.x, p.y));
    }

    public void set(int x, int y){
        checkInBounds(x, y);
        set(bitIndex(x, y));
    }

    public void set(int bitIndex){
        words[wordIndex(bitIndex)] |= (1L << bitIndex);
    }

    public void clear(Point p){
        clear(bitIndex(p.x, p.y));
    }

    public void clear(int x, int y){
        checkInBounds(x, y);
        set(bitIndex(x, y));
    }

    public void clear(int bitIndex){
        words[wordIndex(bitIndex)] &= ~(1L << bitIndex);
    }

    public void clear(){
        Arrays.fill(words, 0);
    }

    public void flip(Point p){
        flip(bitIndex(p.x, p.y));
    }

    public void flip(int x, int y){
        checkInBounds(x, y);
        flip(bitIndex(x, y));
    }

    public void flip(int bitIndex){
        words[wordIndex(bitIndex)] ^= (1L << bitIndex);
    }

    public int cardinality(){
        int sum = 0;
        for(int i = 0; i < words.length; i++)
            sum += Long.bitCount(words[i]);
        return sum;
    }

    public int nextSetBit(int fromIndex){
        return nextBit(fromIndex, 0L);
    }

    public int nextClearBit(int fromIndex){
        return nextBit(fromIndex, -1L);
    }

    private int nextBit(int fromIndex, long invert){
        if(fromIndex < 0)
            throw new IndexOutOfBoundsException("fromIndex < 0: " + fromIndex);
        int wordIndex = wordIndex(fromIndex);
        if(wordIndex >= words.length)
            return -1;
        long word = (words[wordIndex] ^ invert) & (-1L << fromIndex);
        while(true){
            if(word != 0)
                return (wordIndex << 6) + Long.numberOfTrailingZeros(word);
            if(++wordIndex >= words.length)
                return -1;
            word = words[wordIndex] ^ invert;
        }
    }

    public int nextSetX(int fromX, int y){
        return nextX(fromX, y, 0L);
    }

    public int nextClearX(int fromX, int y){
        return nextX(fromX, y, -1L);
    }

    private int nextX(int fromX, int y, long invert){
        if(y < 0 || y >= height)
            throw new IndexOutOfBoundsException("y < 0 || y >= height: " + y);
        if(fromX < 0)
            throw new IndexOutOfBoundsException("fromX < 0: " + fromX);
        if(fromX >= width)
            return -1;
        int rowStart = y * width;
        int endIndex = rowStart + width - 1;
        int fromIndex = rowStart + fromX;
        int wordIndex = wordIndex(fromIndex);
        int endWordIndex = wordIndex(endIndex);
        long word = (words[wordIndex] ^ invert) & (-1L << fromIndex);
        while(true){
            if(word != 0){
                int index = (wordIndex << 6) + Long.numberOfTrailingZeros(word);
                return index <= endIndex? index - rowStart : -1;
            }
            if(++wordIndex > endWordIndex)
                return -1;
            word = words[wordIndex] ^ invert;
        }
    }

    public Point nextSetPoint(int fromX, int fromY){
        return nextPoint(fromX, fromY, 0L);
    }

    public Point nextClearPoint(int fromX, int fromY){
        return nextPoint(fromX, fromY, -1L);
    }

    private Point nextPoint(int fromX, int fromY, long invert){
        if(fromX < 0)
            throw new IndexOutOfBoundsException("fromX < 0: " + fromX);
        if(fromY < 0)
            throw new IndexOutOfBoundsException("fromY < 0: " + fromY);
        while(fromY < height){
            int x = nextX(fromX, fromY, invert);
            if(x >= 0)
                return new Point(x, fromY);
            fromX = 0;
            fromY++;
        }
        return null;
    }

    public int previousSetBit(int fromIndex){
        return previousBit(fromIndex, 0L);
    }

    public int previousClearBit(int fromIndex){
        return previousBit(fromIndex, -1L);
    }

    private int previousBit(int fromIndex, long invert){
        if(fromIndex < 0){
            if(fromIndex == -1)
                return -1;
            throw new IndexOutOfBoundsException("fromIndex < -1: " + fromIndex);
        }
        fromIndex = Math.min(fromIndex, length() - 1);
        int wordIndex = wordIndex(fromIndex);
        long word = (words[wordIndex] ^ invert) & (-1L >>> -(fromIndex + 1));
        while(true){
            if(word != 0)
                return ((wordIndex + 1) << 6) - 1 - Long.numberOfLeadingZeros(word);
            if(wordIndex-- <= 0)
                return -1;
            word = words[wordIndex] ^ invert;
        }
    }

    private int previousSetX(int fromX, int y){
        return previousX(fromX, y, 0L);
    }

    private int previousClearX(int fromX, int y){
        return previousX(fromX, y, -1L);
    }

    private int previousX(int fromX, int y, long invert){
        if(y < 0 || y >= height)
            throw new IndexOutOfBoundsException("y < 0 || y >= height: " + y);
        if(fromX < 0){
            if(fromX == -1)
                return -1;
            throw new IndexOutOfBoundsException("fromX < -1: " + fromX);
        }
        fromX = Math.min(fromX, width - 1);
        int rowStart = y * width;
        int fromIndex = rowStart + fromX;
        int wordIndex = wordIndex(fromIndex);
        int endWordIndex = wordIndex(rowStart);
        long word = (words[wordIndex] ^ invert) & (-1L >>> -(fromIndex + 1));
        while(true){
            if(word != 0){
                int index = ((wordIndex + 1) << 6) - 1 - Long.numberOfLeadingZeros(word);
                return index >= rowStart? index - rowStart : -1;
            }
            if(wordIndex-- <= endWordIndex)
                return -1;
            word = words[wordIndex] ^ invert;
        }
    }

    public Point previousSetPoint(int fromX, int fromY){
        return previousPoint(fromX, fromY, 0L);
    }

    public Point previousClearPoint(int fromX, int fromY){
        return previousPoint(fromX, fromY, -1L);
    }

    private Point previousPoint(int fromX, int fromY, long invert){
        if(fromX < -1)
            throw new IndexOutOfBoundsException("fromX < -1: " + fromX);
        if(fromY < -1)
            throw new IndexOutOfBoundsException("fromY < -1: " + fromY);
        if(fromX == -1 || fromY == -1)
            return null;
        fromX = Math.min(fromX, width);
        fromY = Math.min(fromY, height - 1);
        while(fromY >= 0){
            int x = previousX(fromX, fromY, invert);
            if(x >= 0)
                return new Point(x, fromY);
            fromX = width;
            fromY--;
        }
        return null;
    }

    @Override
    public boolean equals(Object obj){
        if(this == obj)
            return true;
        if(!(obj instanceof BitGrid grid))
            return false;
        return width == grid.width && Arrays.equals(words, grid.words);
    }

    @Override
    public int hashCode(){
        return 31 * Arrays.hashCode(words) + width;
    }

    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder().append('{');
        int i = nextSetBit(0);
        if(i >= 0){
            sb.append('(').append(i % width).append(',').append(i / width).append(')');
            while((i = nextSetBit(++i)) >= 0){
                int endOfRun = nextClearBit(i);
                if(endOfRun < 0)
                    endOfRun = length();
                do{
                    sb.append(", (").append(i % width).append(',').append(i / width).append(')');
                } while(++i < endOfRun);
            }
        }
        return sb.append('}').toString();
    }
}
