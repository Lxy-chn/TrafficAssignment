package com.uestc.traffic.model;

/**
 * Link类表示交通网络中的一条有向连接边
 * 它连接两个节点(Node)，具有容量、速度等属性，并可以计算通行时间
 */
public class Link {
    public final String id;           // 链路唯一标识符
    public final Node from;           // 起始节点
    public final Node to;             // 终止节点
    public final double capacity;     // 链路容量(单位时间内可通过的最大流量)
    public final double speed;        // 在该链路上的行驶速度
    public final double length;       // 链路长度(根据起终点坐标计算得出)
    public double flow = 0.0;         // 当前流量

    /**
     * 构造一个Link对象
     * @param id 链路的唯一标识符
     * @param from 起始节点
     * @param to 终止节点
     * @param capacity 链路容量
     * @param speed 链路上的行驶速度
     */
    public Link(String id, Node from, Node to, double capacity, double speed) {
        this.id = id;
        this.from = from;
        this.to = to;
        this.capacity = capacity;
        this.speed = speed;
        // 根据起终点坐标计算链路长度
        this.length = Math.sqrt(
                Math.pow(from.x - to.x, 2) +
                        Math.pow(from.y - to.y, 2)
        );
    }

    /**
     * 计算自由流通行时间(即无拥堵情况下的通行时间)
     * @return 自由流通行时间
     */
    public double freeFlowTime() {
        return length / speed;
    }

    /**
     * 计算实际通行时间(考虑当前流量影响)
     * 使用BPR(Bureau of Public Roads)函数计算：t = t0 * (1 + (flow/capacity)^2)
     * @return 实际通行时间
     */
    public double travelTime() {
        double t0 = freeFlowTime();
        double ratio = flow / capacity;
        return t0 * (1.0 + ratio) * (1.0 + ratio);
    }

    /**
     * 返回链路的字符串表示形式
     * @return 包含起终点名称、ID和当前流量信息的字符串
     */
    @Override
    public String toString() {
        return from.name + "->" + to.name + " (id=" + id + ", flow=" + flow + ")";
    }
}
