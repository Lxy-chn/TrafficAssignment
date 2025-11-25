package com.uestc.traffic.parser;

import com.google.gson.*;
import com.uestc.traffic.model.Link;
import com.uestc.traffic.model.Node;
import com.uestc.traffic.model.ODPair;

import java.io.FileReader;
import java.io.Reader;
import java.util.*;

/**
 * NetworkLoader 类用于加载交通网络数据和需求数据。
 * 提供从 JSON 文件中读取节点、链接和 OD 配对信息的功能。
 */
public class NetworkLoader {

    /**
     * 存储所有节点的映射表，键为节点名称，值为对应的 Node 对象。
     */
    public static Map<String, Node> nodeMap = new LinkedHashMap<>();

    /**
     * 存储所有链接的列表，每个链接表示两个节点之间的道路。
     */
    public static List<Link> linkList = new ArrayList<>();

    /**
     * 存储所有的 OD 配对（起始点-终点对）及其流量需求。
     */
    public static List<ODPair> odPairs = new ArrayList<>();

    /**
     * 从指定路径加载交通网络结构数据（包括节点和链接）。
     *
     * @param path JSON 格式的网络文件路径
     * @throws Exception 如果文件读取或解析过程中发生错误
     */
    public static void loadNetwork(String path) throws Exception {
        try (Reader reader = new FileReader(path)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            JsonObject nodes = root.getAsJsonObject("nodes");
            JsonObject links = root.getAsJsonObject("links");

            JsonArray names = nodes.getAsJsonArray("name");
            JsonArray xs = nodes.getAsJsonArray("x");
            JsonArray ys = nodes.getAsJsonArray("y");

            // 解析并创建所有节点对象
            for (int i = 0; i < names.size(); i++) {
                String name = names.get(i).getAsString();
                double x = xs.get(i).getAsDouble();
                double y = ys.get(i).getAsDouble();
                nodeMap.put(name, new Node(name, x, y));
            }

            JsonArray between = links.getAsJsonArray("between");
            JsonArray caps = links.getAsJsonArray("capacity");
            JsonArray speeds = links.getAsJsonArray("speedmax");

            // 解析并创建所有链接对象（双向）
            for (int i = 0; i < between.size(); i++) {
                String s = between.get(i).getAsString();
                String fromName = String.valueOf(s.charAt(0));
                String toName = String.valueOf(s.charAt(1));
                Node from = nodeMap.get(fromName);
                Node to = nodeMap.get(toName);
                double cap = caps.get(i).getAsDouble();
                double spd = speeds.get(i).getAsDouble();

                // 添加正向和反向两条链接（模拟双向道路）
                linkList.add(new Link(s, from, to, cap, spd));
                linkList.add(new Link(s, to, from, cap, spd));
            }
        }
    }

    /**
     * 从指定路径加载 OD 流量需求数据。
     *
     * @param path JSON 格式的需求文件路径
     * @throws Exception 如果文件读取或解析过程中发生错误
     */
    public static void loadDemand(String path) throws Exception {
        try (Reader reader = new FileReader(path)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            JsonArray fromArr = root.getAsJsonArray("from");
            JsonArray toArr = root.getAsJsonArray("to");
            JsonArray amountArr = root.getAsJsonArray("amount");

            // 解析并创建所有 OD 配对对象
            for (int i = 0; i < fromArr.size(); i++) {
                String from = fromArr.get(i).getAsString();
                String to = toArr.get(i).getAsString();
                double amount = amountArr.get(i).getAsDouble();
                odPairs.add(new ODPair(from, to, amount));
            }
        }
    }
}
