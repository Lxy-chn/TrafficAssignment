package com.uestc.traffic.algorithm;

import com.uestc.traffic.model.Link;
import com.uestc.traffic.model.Node;
import com.uestc.traffic.model.ODPair;

import java.util.*;

/**
 * Frank-Wolfe算法求解用户平衡问题
 * 该算法通过迭代方式逐步逼近用户平衡状态，每次迭代计算最陡下降方向并沿该方向进行搜索
 */
public class FrankWolfeUE {

    /**
     * 使用Frank-Wolfe算法求解用户平衡问题
     * @param nodes 节点集合，包含网络中所有节点信息
     * @param links 链路集合，包含网络中所有链路信息
     * @param odPairs OD对集合，包含所有出行需求
     * @param iterations 迭代次数，控制算法的收敛精度
     */
    public static void solveUE(
            Map<String, Node> nodes,
            List<Link> links,
            List<ODPair> odPairs,
            int iterations)
    {
        // 初始：基于自由流时间的全有全无
        AllOrNothing.assign(nodes, links, odPairs, false);

        for (int it = 0; it < iterations; it++) {

            double[] direction = new double[links.size()];
            Arrays.fill(direction, 0.0);

            // 基于当前拥堵时间的全有全无，得到 search direction
            for (ODPair od : odPairs) {
                Node o = nodes.get(od.origin);
                Node d = nodes.get(od.dest);

                ShortestPath.DijkstraResult res =
                        ShortestPath.dijkstra(nodes, links, o, true);
                List<Link> path = ShortestPath.extractPath(res.prev, d);

                for (Link l : path) {
                    int idx = links.indexOf(l);
                    direction[idx] += od.demand;
                }
            }

            // 简单步长（可改为线搜索）
            double alpha = 1.0 / (it + 2.0);

            // 更新链路流量：按步长在当前流量和目标流量之间插值
            for (int i = 0; i < links.size(); i++) {
                Link l = links.get(i);
                double newFlow = l.flow + alpha * (direction[i] - l.flow);
                l.flow = newFlow;
            }
        }
    }
}