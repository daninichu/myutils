package com.daninichu.benchmark.grid;

import com.daninichu.benchmark.Main;
import com.daninichu.util.BitGrid;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.awt.Point;
import java.util.concurrent.TimeUnit;

@BenchmarkMode({
        Mode.AverageTime,
//        Mode.SampleTime
})
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 3, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
@State(Scope.Thread)
public class BitGridBenchmark{
    public static void main(String[] args) throws Exception{
        Main.benchmark(BitGridBenchmark.class);
    }
    int width = 10000;
    int height = 1;
    BitGrid grid = new BitGrid(width, height);

    @Setup(Level.Trial)
    public void setup(){
        for(int i = 0; i < grid.length(); i += 1){
//            grid.set(i);
        }
    }

//    @Benchmark
    public void loop(Blackhole bh){
        for(int y = 0; y < height; y++){
            for(int x = 0; x < width; x++){
                if(grid.get(x, y)){
                    bh.consume(x);
                }
            }
        }
    }
    @Benchmark
    public void nextSetBit(Blackhole bh){
        for(int i = grid.nextSetBit(0); i >= 0; i = grid.nextSetBit(i + 1)){
            bh.consume(i);
        }
    }
    @Benchmark
    public void nextSetX(Blackhole bh){
        for(int y = 0; y < grid.height; y++){
            for(int x = grid.nextSetX(0, y); x >= 0; x = grid.nextSetX(x + 1, y)){
                bh.consume(x);
            }
        }
    }
//    @Benchmark
    public void nextSetPoint(Blackhole bh){
        for(Point p = grid.nextSetPoint(0, 0); p != null; p = grid.nextSetPoint(p.x + 1, p.y)){
            bh.consume(p.x);
        }
    }
}