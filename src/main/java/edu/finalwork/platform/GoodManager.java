package edu.finalwork.platform;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GoodManager {
    private static final String GOOD_FILE = "data/goods.txt";
    private static final String GOODSOLD_FILE = "data/goodsold.txt";
    
    // 保存单个商品到文件（追加模式，使用文本格式）
    public static void saveGood(Good good) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(GOOD_FILE, true))) {
            // 格式：ID|商品名|描述|分类|价格|数量|卖家
            int id = generateId();
            good.setId(id);
            writer.println(id + "|" + good.getName() + "|" + good.getDescription() + "|" + 
                          good.getCategory() + "|" + good.getPrice() + "|" + good.getCondition() + "|" +
                          good.getSeller().getUsername());
        } catch (IOException e) {
            System.err.println("保存商品失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 保存所有商品（覆盖模式）
    private static void saveAllGoods(List<Good> goods) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(GOOD_FILE))) {
            for (Good good : goods) {
                writer.println(good.getId() + "|" + good.getName() + "|" + good.getDescription() + "|" +
                        good.getCategory() + "|" + good.getPrice() + "|" + good.getCondition() + "|" +
                        good.getSeller().getUsername());
            }
        } catch (IOException e) {
            System.err.println("保存商品列表失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 从文件加载所有商品
    public static List<Good> loadAllGoods() {
        List<Good> goods = new ArrayList<>();
        File file = new File(GOOD_FILE);
        
        if (!file.exists()) {
            return goods;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 7) {
                    Good good = new Good();
                    good.setId(Integer.parseInt(parts[0]));
                    good.setName(parts[1]);
                    good.setDescription(parts[2]);
                    good.setCategory(parts[3]);
                    good.setPrice(Double.parseDouble(parts[4]));
                    good.setCondition(Integer.parseInt(parts[5]));
                    User sellerName = UserManager.getUserByUsername(parts[6]);
                    good.setSeller(sellerName);
                    goods.add(good);
                }
            }
        } catch (IOException e) {
            System.err.println("读取商品文件失败: " + e.getMessage());
        }
        
        return goods;
    }
    
    // 生成新的商品ID
    private static int generateId() {
        List<Good> goods = loadAllGoods();
        if (goods.isEmpty()) {
            return 1;
        }
        int maxId = 0;
        for (Good good : goods) {
            if (good.getId() != null && good.getId() > maxId) {
                maxId = good.getId();
            }
        }
        return maxId + 1;
    }

    // 搜索商品（根据关键词）
    public static List<Good> searchGoods(String keyword) {
        List<Good> allGoods = loadAllGoods();
        List<Good> result = new ArrayList<>();
        
        if (keyword == null || keyword.isEmpty()) {
            return allGoods;
        }
        
        for (Good good : allGoods) {
            if (good.getName().contains(keyword) || 
                good.getDescription().contains(keyword) || 
                good.getCategory().contains(keyword)) {
                result.add(good);
            }
        }
        
        return result;
    }

    // 根据商品ID获取单个商品
    public static Good getGoodById(int goodId) {
        List<Good> goods = loadAllGoods();
        for (Good good : goods) {
            if (good.getId() == goodId) {
                return good;
            }
        }
        return null;
    }

    // 根据卖家获取所有在售商品
    public static List<Good> getGoodsBySeller(User seller) {
        List<Good> goods = loadAllGoods();
        List<Good> result = new ArrayList<>();
        for(Good good : goods){
            if(Objects.equals(good.getSeller().getId(), seller.getId())){
                result.add(good);
            }
        }
        return result;
    }

    //移动已经售出的商品到"goodsold.txt"
    public static Integer moveGoodToSoldFile(Integer goodId, Integer buyerId) {
        List<Good> goods = loadAllGoods();
        Good soldGood = null;

        // 查找要移动的商品
        for (int i = 0; i < goods.size(); i++) {
            if (Objects.equals(goods.get(i).getId(), goodId)) {
                soldGood = goods.remove(i);
                break;
            }
        }

        if (soldGood == null) {
            return null;
        }

        // 从当前商品列表中删除
        saveAllGoods(goods);

        // 为已售商品生成新的ID
        int soldGoodId = generateSoldGoodId();

        // 获取买家信息
        String buyerName = "";
        User buyer = UserManager.getUserById(buyerId);
        if (buyer != null) {
            buyerName = buyer.getUsername();
        }

        // 添加到已售商品文件
        try (PrintWriter writer = new PrintWriter(new FileWriter(GOODSOLD_FILE, true))) {
            writer.println(soldGoodId + "|" + soldGood.getName() + "|" + soldGood.getDescription() + "|" +
                    soldGood.getCategory() + "|" + soldGood.getPrice() + "|" + soldGood.getCondition() + "|" +
                    soldGood.getSeller().getUsername() + "|" + buyerName);
        } catch (IOException e) {
            System.err.println("保存已售商品失败: " + e.getMessage());
            e.printStackTrace();
        }

        return soldGoodId;
    }

    //保存单个已售商品到"goodsold.txt"
    public static void saveSoldGood(SoldGood soldGood) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(GOODSOLD_FILE, true))) {
            writer.println(soldGood.getId() + "|" + soldGood.getName() + "|" + soldGood.getDescription() + "|" +
                    soldGood.getCategory() + "|" + soldGood.getPrice() + "|" + soldGood.getCondition() + "|" +
                    soldGood.getSeller().getUsername() + "|" + soldGood.getBuyer().getUsername());
        }
        catch (Exception e){
            System.out.println("写入文件失败");
            e.printStackTrace();
        }
    }

    //保存所有已售商品
    public static void saveAllSoldGoods(List<SoldGood> soldGoods) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(GOODSOLD_FILE))) {
            for (SoldGood soldGood : soldGoods) {
                writer.println(soldGood.getId() + "|" + soldGood.getName() + "|" + soldGood.getDescription() + "|" +
                        soldGood.getCategory() + "|" + soldGood.getPrice() + "|" + soldGood.getCondition() + "|" +
                        soldGood.getSeller().getUsername() + "|" + soldGood.getBuyer().getUsername());
            }
        }
        catch (Exception e){
            System.out.println("写入文件失败");
            e.printStackTrace();
        }
    }

    // 加载所有已售商品
    public static List<SoldGood> loadAllSoldGoods() {
        List<SoldGood> soldGoods = new ArrayList<>();
        File file = new File(GOODSOLD_FILE);

        if (!file.exists()) {
            return soldGoods;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 8) {
                    SoldGood soldGood = new SoldGood();
                    soldGood.setId(Integer.parseInt(parts[0]));
                    soldGood.setName(parts[1]);
                    soldGood.setDescription(parts[2]);
                    soldGood.setCategory(parts[3]);
                    soldGood.setPrice(Double.parseDouble(parts[4]));
                    soldGood.setCondition(Integer.parseInt(parts[5]));
                    soldGood.setSeller(UserManager.getUserByUsername(parts[6]));
                    soldGood.setBuyer(UserManager.getUserByUsername(parts[7]));
                    soldGoods.add(soldGood);
                }
            }
        } catch (IOException e) {
            System.err.println("读取已售商品文件失败: " + e.getMessage());
        }

        return soldGoods;
    }

    // 生成已售商品ID
    private static int generateSoldGoodId() {
        List<SoldGood> soldGoods = loadAllSoldGoods();
        if (soldGoods.isEmpty()) {
            return 1;
        }
        int maxId = 0;
        for (SoldGood soldGood : soldGoods) {
            if (soldGood.getId() != null && soldGood.getId() > maxId) {
                maxId = soldGood.getId();
            }
        }
        return maxId + 1;
    }

    // 根据买家ID获取所有已售商品
    public static List<SoldGood> getSoldGoodsByBuyerId(Integer buyerId) {
        List<SoldGood> soldGoods = new ArrayList<>();
        File file = new File(GOODSOLD_FILE);
        if (!file.exists()) {
//            System.out.println("文件不存在: " + GOODSOLD_FILE);
            return soldGoods;
        }
        
        // 获取买家用户名
        User buyer = UserManager.getUserById(buyerId);
        if (buyer == null) {
//            System.out.println("找不到用户ID: " + buyerId);
            return soldGoods;
        }
        String buyerName = buyer.getUsername();
//        System.out.println("当前用户ID: " + buyerId + ", 用户名: " + buyerName);
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) { 
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                
                if (parts.length == 8) {
                    String fileBuyerName = parts[7];
//                    System.out.println("第" + lineNumber + "行 - 文件中买家: '" + fileBuyerName + "'");
                    
                    // 检查买家是否匹配
                    if (fileBuyerName.equals(buyerName)) {
                        SoldGood soldGood = new SoldGood();
                        soldGood.setId(Integer.parseInt(parts[0]));
                        soldGood.setName(parts[1]);
                        soldGood.setDescription(parts[2]);
                        soldGood.setCategory(parts[3]);
                        soldGood.setPrice(Double.parseDouble(parts[4]));
                        soldGood.setCondition(Integer.parseInt(parts[5]));
                        User seller = UserManager.getUserByUsername(parts[6]);
                        soldGood.setSeller(seller);
                        soldGood.setBuyer(buyer);
                        soldGoods.add(soldGood);
                        //                        System.out.println("  ✓ 匹配! 商品: " + soldGood.getName());
                    }
                }
            }
//            System.out.println("总共找到 " + matchCount + " 个订单");
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return soldGoods;
    }

    // 删除商品
    public static void deleteGood(int goodId) {
        List<Good> goods = loadAllGoods();
        boolean removed = false;
        
        for (int i = 0; i < goods.size(); i++) {
            if (goods.get(i).getId() == goodId) {
                goods.remove(i);
                removed = true;
                break;
            }
        }
        
        if (removed) {
            saveAllGoods(goods);
        }

    }

    //退款
    public static void refund(Integer goodId) {
        List<SoldGood> soldGoods = loadAllSoldGoods();
        SoldGood soldGood = null;
        for (int i = 0; i < soldGoods.size(); i++) {
            if (Objects.equals(soldGoods.get(i).getId(), goodId)) {
                soldGood = soldGoods.remove(i);
                break;
            }
        }
        saveAllSoldGoods(soldGoods);
        Audit audit = null;
        if (soldGood != null) {
            audit = AuditManager.soldGoodToAudit(soldGood);
        }
        AuditManager.saveAudit(audit);
    }
}
