package edu.finalwork.platform;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class OrderManager {
    private static final String ORDER_FILE = "data/orders.txt";

    // 保存订单到文件
    public static void saveOrder(Order order) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ORDER_FILE, true))) {
            // 格式：订单ID|买家ID|商品ID|价格
            int id = generateId();
            writer.println(id + "|" + order.getBuyerId() + "|" + order.getGoodSoldId() + "|" + getPrice(order));
        }
    }

    // 保存所有订单(覆盖)
    public static void saveAllOrders(List<Order> orders) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ORDER_FILE))) {
            for (Order order : orders) {
                writer.println(order.getId() + "|" + order.getBuyerId() + "|" + order.getGoodSoldId() + "|" + getPrice(order));
            }
        }
        catch (IOException e) {
            System.err.println("保存订单文件失败: " + e.getMessage());
        }
    }

    // 从文件加载所有订单
    public static List<Order> loadAllOrders() {
        List<Order> orders = new ArrayList<>();
        File file = new File(ORDER_FILE);

        if (!file.exists()) {
            return orders;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 4) {
                    Order order = new Order();
                    order.setId(Integer.parseInt(parts[0]));
                    order.setBuyerId(Integer.valueOf(parts[1]));
                    order.setGoodSoldId(Integer.parseInt(parts[2]));
                    orders.add(order);
                }
            }
        }
        catch (IOException e) {
            System.err.println("读取订单文件失败: " + e.getMessage());
        }
        return orders;
    }

    // 生成新的订单ID
    private static int generateId() {
        List<Order> orders = loadAllOrders();
        if (orders.isEmpty()) {
            return 1;
        }
        int maxId = 0;
        for (Order order : orders) {
            if (order.getId() != null && order.getId() > maxId) {
                maxId = order.getId();
            }
        }
        return maxId + 1;
    }

    // 获取商品价格(根据data/goods.txt中的商品信息)
    private static double getPrice(Order order) {
        List<Good> goods = GoodManager.loadAllGoods();
        for (Good good : goods) {
            if (Objects.equals(good.getId(), order.getGoodSoldId())) {
                return good.getPrice();
            }
        }
        return 0.0;
    }

    //退款
    public static void refund(int soldGoodId) {
        List<Order> orders = loadAllOrders();
        for (Order order : orders) {
            if (order.getGoodSoldId() == soldGoodId) {
                orders.remove(order);
                break;
            }
        }
        saveAllOrders(orders);
        GoodManager.refund(soldGoodId);
    }
}
