package com.uestc.traffic.algorithm;

import com.uestc.traffic.model.Link;

import java.util.List;

/**
 * 交通评估相关工具类
 */
public class Evaluation {

    /**
     * 计算所有路段的总旅行时间
     * 该方法通过将每个路段的流量乘以该路段的旅行时间来计算加权总和
     *
     * @param links 路段列表，包含各个路段的流量和旅行时间信息
     * @return 所有路段的总旅行时间，等于各路段流量与旅行时间乘积的总和
     */
    public static double totalTravelTime(List<Link> links) {
        // 累加所有路段的流量与旅行时间的乘积
        double sum = 0.0;
        for (Link l : links) {
            sum += l.flow * l.travelTime();
        }
        return sum;
    }
}

