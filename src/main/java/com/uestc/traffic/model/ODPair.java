package com.uestc.traffic.model;

/**
 * ODPair类表示一个起讫点对(Origin-Destination Pair)
 * 用于描述交通网络中从起点到终点的出行需求
 */
public class ODPair {
    public final String origin;
    public final String dest;
    public final double demand;

    /**
     * 构造一个ODPair对象
     * @param origin 出行起点
     * @param dest 出行终点
     * @param demand 出行需求量
     */
    public ODPair(String origin, String dest, double demand) {
        this.origin = origin;
        this.dest = dest;
        this.demand = demand;
    }
}

