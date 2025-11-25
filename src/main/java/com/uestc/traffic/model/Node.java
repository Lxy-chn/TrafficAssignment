package com.uestc.traffic.model;

/**
 * Node类表示交通网络中的一个节点
 * 包含节点的名称和地理坐标信息
 */
public class Node {
    public final String name;
    public final double x;
    public final double y;

    /**
     * 构造一个Node对象
     * @param name 节点名称
     * @param x 节点的x坐标
     * @param y 节点的y坐标
     */
    public Node(String name, double x, double y) {
        this.name = name;
        this.x = x;
        this.y = y;
    }
}

