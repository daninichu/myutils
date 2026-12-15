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

    private int wordIndex(int bitIndex){
        return bitIndex >> 6;
    }

    public boolean get(int x, int y){
        checkInBounds(x, y);
        return get(bitIndex(x, y));
    }

    public boolean get(int bitIndex){
        return (words[wordIndex(bitIndex)] & (1L << bitIndex)) != 0;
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

    public void set(int x, int y){
        checkInBounds(x, y);
        set(bitIndex(x, y));
    }

    public void set(int bitIndex){
        words[wordIndex(bitIndex)] |= (1L << bitIndex);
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

    public Point nextSetPoint(int fromX, int fromY){
        if(fromX < 0)
            throw new IndexOutOfBoundsException("fromX < 0: " + fromX);
        if(fromY < 0)
            throw new IndexOutOfBoundsException("fromY < 0: " + fromY);
        if(fromY < height){
            while(fromY < height){
                fromX = nextSetX(fromX, fromY);
                if(fromX >= 0)
                    return new Point(fromX, fromY);
                fromX = 0;
                fromY++;
            }
        }
        return null;
    }

    public Point nextClearPoint(int fromX, int fromY){
        if(fromX < 0)
            throw new IndexOutOfBoundsException("fromX < 0: " + fromX);
        if(fromY < 0)
            throw new IndexOutOfBoundsException("fromY < 0: " + fromY);
        if(fromY < height){
            while(fromY < height){
                fromX = nextClearX(fromX, fromY);
                if(fromX >= 0)
                    return new Point(fromX, fromY);
                fromX = 0;
                fromY++;
            }
        }
        return null;
    }

    public int nextSetBit(int fromIndex){
        if(fromIndex < 0)
            throw new IndexOutOfBoundsException("fromIndex < 0: " + fromIndex);
        int wordIndex = wordIndex(fromIndex);
        if(wordIndex >= words.length)
            return -1;
        long word = words[wordIndex] & (-1L << fromIndex);
        while(true){
            if(word != 0)
                return (wordIndex << 6) + Long.numberOfTrailingZeros(word);
            if(++wordIndex >= words.length)
                return -1;
            word = words[wordIndex];
        }
    }

    public int nextClearBit(int fromIndex){
        if(fromIndex < 0)
            throw new IndexOutOfBoundsException("fromIndex < 0: " + fromIndex);
        int wordIndex = wordIndex(fromIndex);
        if(wordIndex >= words.length)
            return -1;
        long word = ~words[wordIndex] & (-1L << fromIndex);
        while(true){
            if(word != 0)
                return (wordIndex << 6) + Long.numberOfTrailingZeros(word);
            if(++wordIndex >= words.length)
                return -1;
            word = ~words[wordIndex];
        }
    }

    public int nextSetX(int fromX, int y){
        if(y < 0 || y >= height)
            throw new IndexOutOfBoundsException("y < 0 || y >= height: " + y);
        if(fromX < 0)
            throw new IndexOutOfBoundsException("fromX < 0: " + fromX);
        int fromIndex = bitIndex(fromX, y);
        int endIndex = (y + 1) * width;
        if(fromIndex >= endIndex)
            return -1;
        int wordIndex = wordIndex(fromIndex);
        int endWordIndex = wordIndex(endIndex - 1);
        long word = words[wordIndex] & (-1L << fromIndex);
        while(true){
            if(word != 0){
                fromX = (wordIndex << 6) + Long.numberOfTrailingZeros(word);
                return fromX < endIndex? fromX - endIndex + width : -1;
            }
            if(++wordIndex > endWordIndex)
                return -1;
            word = words[wordIndex];
        }
    }

    public int nextClearX(int fromX, int y){
        if(y < 0 || y >= height)
            throw new IndexOutOfBoundsException("y < 0 || y >= height: " + y);
        if(fromX < 0)
            throw new IndexOutOfBoundsException("fromX < 0: " + fromX);
        int fromIndex = bitIndex(fromX, y);
        int endIndex = (y + 1) * width;
        if(fromIndex >= endIndex)
            return -1;
        int wordIndex = wordIndex(fromIndex);
        int endWordIndex = wordIndex(endIndex - 1);
        long word = ~words[wordIndex] & (-1L << fromIndex);
        while(true){
            if(word != 0){
                fromX = (wordIndex << 6) + Long.numberOfTrailingZeros(word);
                return fromX < endIndex? fromX - endIndex + width : -1;
            }
            if(++wordIndex > endWordIndex)
                return -1;
            word = ~words[wordIndex];
        }
    }

    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder().append('{');
        int i = nextSetBit(0);
        if(i >= 0){
            sb.append('(').append(i % width).append(',').append(i / width).append(')');
            while((i = nextSetBit(++i)) >= 0){
                int endOfRun = nextClearBit(i);
                do{
                    sb.append(", (").append(i % width).append(',').append(i / width).append(')');
                } while(++i < endOfRun);
            }
        }
        return sb.append('}').toString();
    }
}
