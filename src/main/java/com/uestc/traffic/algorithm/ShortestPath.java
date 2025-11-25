package com.uestc.traffic.algorithm;

import com.uestc.traffic.model.Link;
import com.uestc.traffic.model.Node;

import java.util.*;

public class ShortestPath {

    /**
     * 表示一个节点及其距离的封装类。
     */
    public static class NodeDist {
        public final Node node;
        public final double dist;
        public NodeDist(Node n, double d) { this.node = n; this.dist = d; }
    }

    /**
     * 封装Dijkstra算法的结果，包括到各节点的最短距离以及前驱边信息。
     */
    public static class DijkstraResult {
        /** 到各个节点的最短距离映射 */
        public final Map<Node, Double> dist;
        /** 各个节点在最短路径上的前驱边映射 */
        public final Map<Node, Link> prev;

        /**
         * 构造函数
         * @param dist 到各个节点的最短距离映射
         * @param prev 各个节点在最短路径上的前驱边映射
         */
        public DijkstraResult(Map<Node, Double> dist, Map<Node, Link> prev) {
            this.dist = dist;
            this.prev = prev;
        }
    }

    /**
     * 使用Dijkstra算法计算从指定起点到图中所有其他节点的最短路径。
     *
     * @param nodes 所有节点的映射（键为节点ID）
     * @param links 图中的所有边列表
     * @param origin 起点节点
     * @param useCongestedTime 是否使用拥堵时间作为边权重；若为false则使用自由流时间
     * @return 包含到各节点最短距离及前驱边信息的DijkstraResult对象
     */
    public static DijkstraResult dijkstra(
            Map<String, Node> nodes,
            List<Link> links,
            Node origin,
            boolean useCongestedTime)
    {
        // 初始化距离和前驱映射表
        Map<Node, Double> dist = new HashMap<>();
        Map<Node, Link> prev = new HashMap<>();
        for (Node n : nodes.values()) {
            dist.put(n, Double.POSITIVE_INFINITY);
        }
        dist.put(origin, 0.0);

        // 创建优先队列并加入起始节点
        PriorityQueue<NodeDist> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a.dist));
        pq.add(new NodeDist(origin, 0.0));

        // Dijkstra主循环：不断取出当前距离最小的节点进行松弛操作
        while (!pq.isEmpty()) {
            NodeDist cur = pq.poll();
            if (cur.dist > dist.get(cur.node)) continue;

            // 遍历当前节点的所有出边
            for (Link l : links) {
                if (l.from != cur.node) continue;

                // 根据参数选择使用的旅行时间类型
                double cost = useCongestedTime ? l.travelTime() : l.freeFlowTime();
                double nd = cur.dist + cost;

                // 松弛操作：如果找到更短路径则更新距离和前驱
                if (nd < dist.get(l.to)) {
                    dist.put(l.to, nd);
                    prev.put(l.to, l);
                    pq.add(new NodeDist(l.to, nd));
                }
            }
        }
        return new DijkstraResult(dist, prev);
    }

    /**
     * 根据前驱边信息提取从源点到目标节点的完整路径。
     *
     * @param prev 前驱边映射表，由dijkstra方法返回
     * @param dest 目标节点
     * @return 从源点到目标节点的路径链路列表（按顺序排列）
     */
    public static List<Link> extractPath(Map<Node, Link> prev, Node dest) {
        List<Link> path = new ArrayList<>();
        Node cur = dest;
        // 反向追踪前驱边直到没有前驱为止
        while (prev.containsKey(cur)) {
            Link l = prev.get(cur);
            path.add(l);
            cur = l.from;
        }
        Collections.reverse(path); // 反转得到正序路径
        return path;
    }
}
