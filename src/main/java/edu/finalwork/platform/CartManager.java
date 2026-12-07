package edu.finalwork.platform;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CartManager {
    private static final String CART_FILE = "data/cart.txt";

    //追加物品到购物车订单
    public static void addToCart(Cart cart) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(CART_FILE, true))) {
            Integer id = generateId();
            //格式：购物车订单ID|用户ID|商品ID|价格
            writer.println(id + "|" + cart.getBuyerId() + "|" + cart.getGoodId() + "|" + getPrice(cart));
        } catch (IOException e) {
            System.err.println("保存购物车失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    //保存所有购物车（覆盖模式）
    private static void saveAllCarts(List<Cart> carts) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(CART_FILE))) {
            for (Cart cart : carts) {
                writer.println(cart.getId() + "|" + cart.getBuyerId() + "|" + cart.getGoodId() + "|" + getPrice(cart));
            }
        } catch (IOException e) {
            System.err.println("保存购物车列表失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    //加载所有购物车订单
    public static List<Cart> loadAllCarts() {
        List<Cart> carts = new ArrayList<>();
        File file = new File(CART_FILE);
        if (!file.exists()) {
            return carts;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 4) {
                    try {
                        // 验证数据有效性，跳过无效记录
                        if ("null".equals(parts[0]) || "null".equals(parts[1]) || "null".equals(parts[2])) {
                            System.err.println("警告: 跳过无效的购物车记录: " + line);
                            continue;
                        }
                        
                        Cart cart = new Cart();
                        cart.setId(Integer.parseInt(parts[0]));
                        cart.setBuyerId(Integer.parseInt(parts[1]));
                        cart.setGoodId(Integer.parseInt(parts[2]));
                        carts.add(cart);
                    } catch (NumberFormatException e) {
                        System.err.println("警告: 解析购物车记录失败: " + line + " - " + e.getMessage());
                    }
                }
            }
        }
        catch (IOException e) {
            System.err.println("读取购物车文件失败: " + e.getMessage());
        }
        return carts;
    }

    //获取购物车ID
    private static Integer generateId() {
        List<Cart> carts = loadAllCarts();
        if (carts.isEmpty()) {
            return 1;
        }
        int maxId = 0;
        for (Cart cart : carts) {
            if (cart.getId() != null && cart.getId() > maxId) {
                maxId = cart.getId();
            }
        }
        return maxId + 1;
    }

    //获取商品价格
    private static double getPrice(Cart cart) {
        List<Good> goods = GoodManager.loadAllGoods();
        for (Good good : goods) {
            if (good.getId().equals(cart.getGoodId())) {
                return good.getPrice();
            }
        }
        return 0.0;
    }

    //检查商品是否已经在购物车中
    public static boolean isGoodInCart(Integer goodId, Integer buyerId) {
        List<Cart> carts = loadAllCarts();
        for (Cart cart : carts) {
            if (cart.getGoodId().equals(goodId) && cart.getBuyerId().equals(buyerId)) {
                return true;
            }
        }
        return false;
    }

    //删除购物车订单
    public static void deleteCart(Integer cartId) {
        List<Cart> carts = loadAllCarts();
        Cart removed = null;
        
        for (int i = 0; i < carts.size(); i++) {
            Cart cart = carts.get(i);
            if (Objects.equals(cart.getId(), cartId)) {
                removed = carts.remove(i);
                break;
            }
        }
        
        if (removed != null) {
            saveAllCarts(carts);
        }
    }

    //获取某个用户的购物车订单
    public static List<Cart> getCartsByBuyer(Integer userId) {
        List<Cart> carts = loadAllCarts();
        List<Cart> result = new ArrayList<>();
        for (Cart cart : carts) {
            if (cart.getBuyerId().equals(userId)) {
                result.add(cart);
            }
        }
        return result;
    }

    //清空购物车
    public static void clearCart(User buyer) {
        List<Cart> allCarts = loadAllCarts();
        List<Cart> remainingCarts = new ArrayList<>();

        for (Cart cart : allCarts) {
            if (!cart.getBuyerId().equals(buyer.getId())) {
                remainingCarts.add(cart);
            }
        }

        saveAllCarts(remainingCarts);
    }
}
