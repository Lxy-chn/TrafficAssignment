package com.uestc.traffic.visualization;

import com.uestc.traffic.model.Link;
import com.uestc.traffic.model.Node;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 使用 Swing 可视化路网流量。
 * 不保存图片，不写磁盘，直接弹窗。
 */
public class NetworkVisualizerSwing extends JPanel {

    private final Map<String, Node> nodes;
    private final Map<String, EdgeAgg> edges;
    private final int margin = 60;

    /** 聚合双向流量 */
    private static class EdgeAgg {
        Node from;
        Node to;
        double totalFlow;
    }

    public NetworkVisualizerSwing(Map<String, Node> nodes, List<Link> links) {
        this.nodes = nodes;

        // 聚合双向流量（同一个 id）
        edges = new LinkedHashMap<>();
        for (Link l : links) {
            EdgeAgg e = edges.get(l.id);
            if (e == null) {
                e = new EdgeAgg();
                e.from = l.from;
                e.to = l.to;
                e.totalFlow = 0.0;
                edges.put(l.id, e);
            }
            e.totalFlow += l.flow;
        }

        setPreferredSize(new Dimension(900, 700));
        setBackground(Color.WHITE);
    }

    /** 将坐标缩放到窗口 */
    private Map<Node, int[]> computeScreenCoordinates() {
        double minX = Double.POSITIVE_INFINITY, maxX = Double.NEGATIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;

        for (Node n : nodes.values()) {
            minX = Math.min(minX, n.x);
            maxX = Math.max(maxX, n.x);
            minY = Math.min(minY, n.y);
            maxY = Math.max(maxY, n.y);
        }
        if (minX == maxX) maxX = minX + 1;
        if (minY == maxY) maxY = minY + 1;

        int w = getWidth();
        int h = getHeight();

        double scaleX = (w - 2 * margin) / (maxX - minX);
        double scaleY = (h - 2 * margin) / (maxY - minY);

        Map<Node, int[]> pos = new LinkedHashMap<>();
        for (Node n : nodes.values()) {
            int sx = (int) (margin + (n.x - minX) * scaleX);
            int sy = (int) (h - margin - (n.y - minY) * scaleY);
            pos.put(n, new int[]{sx, sy});
        }
        return pos;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);

        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Map<Node, int[]> pos = computeScreenCoordinates();

        // 画路段
        g.setStroke(new BasicStroke(2f));
        for (EdgeAgg e : edges.values()) {
            int[] p1 = pos.get(e.from);
            int[] p2 = pos.get(e.to);

            g.setColor(new Color(160, 160, 160));
            g.drawLine(p1[0], p1[1], p2[0], p2[1]);

            int mx = (p1[0] + p2[0]) / 2;
            int my = (p1[1] + p2[1]) / 2;

            g.setColor(new Color(0, 0, 150));
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            g.drawString(String.format("%.1f", e.totalFlow), mx + 5, my - 5);
        }

        // 画节点
        int r = 14;
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        for (Node n : nodes.values()) {
            int[] p = pos.get(n);
            int x = p[0], y = p[1];

            g.setColor(Color.WHITE);
            g.fillOval(x - r, y - r, r * 2, r * 2);
            g.setColor(Color.BLACK);
            g.setStroke(new BasicStroke(2f));
            g.drawOval(x - r, y - r, r * 2, r * 2);

            g.drawString(n.name, x - 6, y - r - 5);
        }
    }

    /** 弹出窗口显示图形 */
    public static void showNetwork(Map<String, Node> nodes, List<Link> links, String title) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setContentPane(new NetworkVisualizerSwing(nodes, links));
        frame.pack();
        frame.setLocationRelativeTo(null); // 居中
        frame.setVisible(true);
    }
}
