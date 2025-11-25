package com.uestc.traffic.algorithm;

import com.uestc.traffic.model.Link;
import com.uestc.traffic.model.Node;
import com.uestc.traffic.model.ODPair;

import java.util.*;

/**
 * 全有全无分配类
 * 实现交通网络中的全有全无流量分配算法
 */
public class AllOrNothing {

    /**
     * 执行全有全无流量分配
     * 该方法为每个OD对寻找最短路径，并将该OD对的全部需求分配到找到的路径上
     *
     * @param nodes 网络节点集合，键为节点ID，值为节点对象
     * @param links 网络路段集合
     * @param odPairs OD对集合，包含起点、终点和需求量
     * @param useCongestedTime 是否使用阻抗时间进行路径搜索的标志
     */
    public static void assign(
            Map<String, Node> nodes,
            List<Link> links,
            List<ODPair> odPairs,
            boolean useCongestedTime)
    {
        // 清空所有路段的流量
        for (Link l : links) {
            l.flow = 0.0;
        }

        // 为每个OD对分配流量
        for (ODPair od : odPairs) {
            Node o = nodes.get(od.origin);
            Node d = nodes.get(od.dest);

            // 使用Dijkstra算法计算最短路径
            ShortestPath.DijkstraResult res =
                    ShortestPath.dijkstra(nodes, links, o, useCongestedTime);

            // 提取从起点到终点的最短路径
            List<Link> path = ShortestPath.extractPath(res.prev, d);

            // 将OD对的需求量累加到路径上的各路段
            for (Link l : path) {
                l.flow += od.demand;
            }
        }
    }
}
