package com.uestc.traffic.algorithm;

import com.uestc.traffic.model.Link;
import com.uestc.traffic.model.Node;
import com.uestc.traffic.model.ODPair;

import java.util.*;

public class IncrementalAssignment {

    // 经典 4 段增量
    private static final double[] FRACTIONS = {0.4, 0.3, 0.2, 0.1};

    /**
     * 执行增量分配算法，将OD对的需求流量分配到路网中的各个路段
     *
     * @param nodes 节点映射，包含网络中所有的节点信息
     * @param links 路段列表，包含网络中所有的路段信息
     * @param odPairs OD对列表，包含所有的起讫点需求信息
     */
    public static void assign(
            Map<String, Node> nodes,
            List<Link> links,
            List<ODPair> odPairs)
    {
        // 初始化所有路段的流量为0
        for (Link l : links) {
            l.flow = 0.0;
        }

        // 按照经典4段增量比例进行迭代分配
        for (double f : FRACTIONS) {
            // 遍历所有OD对，为每个OD对寻找最短路径并分配相应比例的流量
            for (ODPair od : odPairs) {
                Node o = nodes.get(od.origin);
                Node d = nodes.get(od.dest);

                ShortestPath.DijkstraResult res =
                        ShortestPath.dijkstra(nodes, links, o, true);
                List<Link> path = ShortestPath.extractPath(res.prev, d);

                // 将当前比例的OD需求流量分配给最短路径上的各路段
                for (Link l : path) {
                    l.flow += od.demand * f;
                }
            }
        }
    }
}
