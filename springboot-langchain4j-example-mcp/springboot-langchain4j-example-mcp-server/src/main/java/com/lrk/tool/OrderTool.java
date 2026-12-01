package com.lrk.tool;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 订单工具：演示业务数据查询类 MCP 工具。
 */
@Component
public class OrderTool {

    private record Order(String orderId, String product, String status, String amount, String createdAt) {
    }

    private static final Map<String, Order> ORDERS = new LinkedHashMap<>();

    static {
        ORDERS.put("A1001", new Order("A1001", "机械键盘", "已发货", "399.00", "2026-11-28 10:20:00"));
        ORDERS.put("A1002", new Order("A1002", "27 寸显示器", "待付款", "1899.00", "2026-11-30 19:05:00"));
        ORDERS.put("A1003", new Order("A1003", "USB-C 扩展坞", "已完成", "299.00", "2026-11-20 14:42:00"));
    }

    @Tool("根据订单号查询订单状态、商品名称、金额和下单时间")
    public String queryOrder(@P("订单号，例如 A1001") String orderId) {
        String normalized = orderId == null ? "" : orderId.trim().toUpperCase(Locale.ROOT);
        Order order = ORDERS.get(normalized);
        if (order == null) {
            return "未找到订单：" + normalized + "。可用示例订单号：" + String.join("、", ORDERS.keySet());
        }
        return "订单号：%s%n商品：%s%n状态：%s%n金额：￥%s%n下单时间：%s".formatted(order.orderId(), order.product(), order.status(), order.amount(), order.createdAt());
    }
}
