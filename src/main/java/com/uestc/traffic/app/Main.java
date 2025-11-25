package com.uestc.traffic.app;

import com.uestc.traffic.algorithm.Evaluation;
import com.uestc.traffic.algorithm.FrankWolfeUE;
import com.uestc.traffic.algorithm.IncrementalAssignment;
import com.uestc.traffic.algorithm.ShortestPath;
import com.uestc.traffic.model.Link;
import com.uestc.traffic.model.Node;
import com.uestc.traffic.model.ODPair;
import com.uestc.traffic.parser.NetworkLoader;
import com.uestc.traffic.visualization.NetworkVisualizerSwing;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class Main {

    /** 路径转字符串 */
    private static String pathToString(List<Link> path) {
        if (path == null || path.isEmpty()) return "NO PATH";
        StringBuilder sb = new StringBuilder();
        sb.append(path.get(0).from.name);
        for (Link l : path) {
            sb.append("->").append(l.to.name);
        }
        return sb.toString();
    }

    /** CSV 覆盖写入 */
    private static void writeCsv(String filename, List<String[]> rows) {
        try (FileWriter w = new FileWriter(filename, false)) {
            for (String[] row : rows) {
                w.write(String.join(",", row));
                w.write("\n");
            }
            System.out.println("CSV saved to: " + filename);
        } catch (IOException e) {
            System.out.println("Failed to write CSV: " + filename);
        }
    }

    /** 打印表格 */
    private static void printTable(List<String[]> rows) {
        if (rows.isEmpty()) return;
        int cols = rows.get(0).length;
        int[] width = new int[cols];

        for (String[] row : rows)
            for (int i = 0; i < cols; i++)
                width[i] = Math.max(width[i], row[i].length());

        for (String[] row : rows) {
            StringBuilder sb = new StringBuilder("| ");
            for (int i = 0; i < cols; i++) {
                sb.append(String.format("%-" + width[i] + "s | ", row[i]));
            }
            System.out.println(sb);
        }
    }

    /** 枚举所有 OD */
    private static List<Node[]> enumerateAllOD(Map<String, Node> nodes) {
        List<Node[]> list = new ArrayList<>();
        for (Node o : nodes.values()) {
            for (Node d : nodes.values()) {
                if (!o.equals(d)) {
                    list.add(new Node[]{o, d});
                }
            }
        }
        return list;
    }

    // ===================== Q1：自由流 =======================

    private static void answerQ1_allFreeFlow(Map<String, Node> nodes, List<Link> links) {
        System.out.println("=============== Q1: 自由流下所有起、终点间最短路径 ===============");

        List<String[]> table = new ArrayList<>();
        table.add(new String[]{"O", "D", "free_time", "free_path"});

        List<Node[]> allOD = enumerateAllOD(nodes);

        for (Node[] od : allOD) {
            Node o = od[0];
            Node d = od[1];

            ShortestPath.DijkstraResult res =
                    ShortestPath.dijkstra(nodes, links, o, false);

            List<Link> path = ShortestPath.extractPath(res.prev, d);

            double time = 0.0;
            for (Link l : path) time += l.freeFlowTime();

            table.add(new String[]{
                    o.name, d.name,
                    String.format("%.4f", time),
                    pathToString(path)
            });
        }

        printTable(table);
        writeCsv("all_od_free_flow.csv", table);
        System.out.println();
    }

    // ===================== Q2：拥堵（增量分配） =======================

    private static void answerQ2_allCongested(Map<String, Node> nodes, List<Link> links) {
        System.out.println("=============== Q2: 拥堵(增量分配流量)下所有起、终点间最短路径 ===============");

        List<String[]> table = new ArrayList<>();
        table.add(new String[]{"O", "D", "congested_time", "congested_path"});

        List<Node[]> allOD = enumerateAllOD(nodes);

        for (Node[] od : allOD) {
            Node o = od[0];
            Node d = od[1];

            ShortestPath.DijkstraResult res =
                    ShortestPath.dijkstra(nodes, links, o, true);

            List<Link> path = ShortestPath.extractPath(res.prev, d);

            double time = 0.0;
            for (Link l : path) time += l.travelTime();

            table.add(new String[]{
                    o.name, d.name,
                    String.format("%.4f", time),
                    pathToString(path)
            });
        }

        printTable(table);
        writeCsv("all_od_congested.csv", table);
        System.out.println();
    }

    // =============== Q3：单 OD A→F，FW UE + 路径分析 =================

    /** DFS 找 flow>0 的 A→F 路径 */
    private static void dfsUsed(Node cur,
                                Node dest,
                                List<Link> links,
                                Set<Node> visited,
                                List<Link> path,
                                List<List<Link>> out) {

        if (cur.equals(dest)) {
            out.add(new ArrayList<Link>(path));
            return;
        }

        visited.add(cur);

        for (Link l : links) {
            if (l.from.equals(cur) && l.flow > 1e-6 && !visited.contains(l.to)) {
                path.add(l);
                dfsUsed(l.to, dest, links, visited, path, out);
                path.remove(path.size() - 1);
            }
        }

        visited.remove(cur);
    }

    private static void answerQ3_singleOD_AF(
            Map<String, Node> nodes,
            List<Link> links,
            List<ODPair> odPairs) {

        System.out.println("=============== Q3: 单 OD A->F 的 Frank-Wolfe 用户均衡 ===============");

        // 找到 A→F 需求
        double demand = 0;
        for (ODPair od : odPairs) {
            if (od.origin.equals("A") && od.dest.equals("F")) {
                demand = od.demand;
            }
        }
        if (demand <= 0) {
            System.out.println(" demand.json 中没有 A->F！");
            return;
        }

        List<ODPair> single = new ArrayList<ODPair>();
        single.add(new ODPair("A", "F", demand));

        // 使用 Frank-Wolfe 求 UE（只对 A→F）
        FrankWolfeUE.solveUE(nodes, links, single, 20);

        // Swing 可视化 — A→F UE
        NetworkVisualizerSwing.showNetwork(nodes, links, "A→F 用户均衡流量分布（Frank–Wolfe 算法）");

        // 打印流量
        System.out.println("1) UE 路段流量：");
        for (Link l : links) {
            System.out.printf("   %s->%s: %.2f\n",
                    l.from.name, l.to.name, l.flow);
        }

        Node A = nodes.get("A");
        Node F = nodes.get("F");

        // 找所有被使用路径
        List<List<Link>> paths = new ArrayList<List<Link>>();
        dfsUsed(A, F, links, new HashSet<Node>(), new ArrayList<Link>(), paths);

        System.out.println("\n2) 被使用路径：");
        List<Double> times = new ArrayList<Double>();
        int idx = 1;

        for (List<Link> p : paths) {
            double t = 0.0;
            for (Link l : p) t += l.travelTime();
            times.add(t);
            System.out.printf("   Path %d: %s, time=%.4f\n",
                    idx++, pathToString(p), t);
        }

        // 判断是否接近 UE
        if (times.size() >= 2) {
            double min = Collections.min(times);
            double max = Collections.max(times);
            System.out.printf("\n3) 最大最小路径时间差 = %.4f\n", max - min);
            if (max - min < 0.1) {
                System.out.println("   → 这些路径行程时间接近相等（满足 UE 条件）");
            } else {
                System.out.println("   → 路径行程时间差较大，可提高迭代次数");
            }
        } else if (times.size() == 1) {
            System.out.println("3) 只有一条被使用路径 → 时间自然相等");
        } else {
            System.out.println("3) 没有找到被使用路径");
        }

        System.out.println();
    }

    // ============================= Q4 ================================

    private static void answerQ4_allODFlows(
            Map<String, Node> nodes,
            List<Link> links,
            List<ODPair> odPairs) {

        System.out.println("=============== Q4: 全 OD 的增量分配流量 + 总出行时间 ===============");

        List<String[]> table = new ArrayList<String[]>();
        table.add(new String[]{"link_id", "from", "to", "flow", "t(q)"});

        for (Link l : links) {
            table.add(new String[]{
                    l.id,
                    l.from.name,
                    l.to.name,
                    String.format("%.2f", l.flow),
                    String.format("%.4f", l.travelTime())
            });

            System.out.printf("   %s->%s (id=%s): flow=%.2f, t(q)=%.4f\n",
                    l.from.name, l.to.name, l.id, l.flow, l.travelTime());
        }

        double TT = Evaluation.totalTravelTime(links);
        double totalDemand = 0;
        for (ODPair od : odPairs) totalDemand += od.demand;

        System.out.printf("\n总出行时间 TT = %.4f\n", TT);
        System.out.printf("平均行程时间 = %.4f\n\n", TT / totalDemand);

        writeCsv("all_link_flows_congested.csv", table);

        // 可视化 — 全 OD 增量结果
        NetworkVisualizerSwing.showNetwork(nodes, links, "全OD增量分配流量分布");
    }

    // =========================== main ============================

    public static void main(String[] args) throws Exception {

        NetworkLoader.loadNetwork("network.json");
        NetworkLoader.loadDemand("demand.json");

        Map<String, Node> nodes = NetworkLoader.nodeMap;
        List<Link> links = NetworkLoader.linkList;
        List<ODPair> odPairs = NetworkLoader.odPairs;

        // Q1
        answerQ1_allFreeFlow(nodes, links);

        // 先做增量分配（Q2 & Q4）
        IncrementalAssignment.assign(nodes, links, odPairs);

        // Q2
        answerQ2_allCongested(nodes, links);

        // Q4
        answerQ4_allODFlows(nodes, links, odPairs);

        // Q3
        answerQ3_singleOD_AF(nodes, links, odPairs);
    }
}
