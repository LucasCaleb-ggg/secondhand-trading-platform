package edu.finalwork.platform;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class AuditManager {
    private static final String AUDIT_FILE = "data/audits.txt";

    //把待审核的audit写入文件
    public static void saveAudit(Audit audit) {
        try(PrintWriter writer = new PrintWriter(new FileWriter(AUDIT_FILE, true))){
            int id = genrateId();
            audit.setId(id);
            writer.println(id + "|" + audit.getName() + "|" + audit.getDescription() + "|" +
                    audit.getCategory() + "|" + audit.getPrice() + "|" + audit.getCondition() + "|" +
                    audit.getSeller().getUsername()+"|"+audit.getApproved() + "|" + audit.getReason() +
                    "|" + audit.getAuditor());
        }
        catch (Exception e){
            System.out.println("写入文件失败");
            e.printStackTrace();
        }
    }

    //保存所有待审核的audit
    public static void saveAllAudits(List<Audit> audits) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(AUDIT_FILE))) {
            for (Audit audit : audits) {
                writer.println(audit.getId() + "|" + audit.getName() + "|" + audit.getDescription() + "|" +
                        audit.getCategory() + "|" + audit.getPrice() + "|" + audit.getCondition() + "|" +
                        audit.getSeller().getUsername()+"|"+audit.getApproved() + "|" + audit.getReason() +
                        "|" + audit.getAuditor());
            }
        } catch (IOException e) {
            System.out.println("写入文件失败");
            e.printStackTrace();
        }
    }

    //加载所有的audit
    public static List<Audit> loadAllAudits(){
        List <Audit> audits = new ArrayList<>();
        File file = new File(AUDIT_FILE);

        if (!file.exists()) {
            return audits;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 10) {
                    Audit audit = new Audit();
                    audit.setId(Integer.parseInt(parts[0]));
                    audit.setName(parts[1]);
                    audit.setDescription(parts[2]);
                    audit.setCategory(parts[3]);
                    audit.setPrice(Double.parseDouble(parts[4]));
                    audit.setCondition(Integer.parseInt(parts[5]));

                    //检查卖家
                    User seller = UserManager.getUserByUsername(parts[6]);
                    if (seller != null) {
                        audit.setSeller(seller);
                    } else {
                        System.err.println("警告: 找不到用户 '" + parts[6] + "'，跳过审核记录 ID=" + parts[0]);
                        continue;
                    }
                    audit.setApproved(parts[7]);
                    audit.setReason(parts[8]);
                    audit.setAuditor(parts[9]);
                    audits.add(audit);
                }
            }
        } catch (IOException e) {
            System.err.println("读取审核文件失败: " + e.getMessage());
        }

        return audits;
    }

    //加载所有未审核和不通过的audit
    public static List<Audit> loadAllUnapprovedAudits(){
        List<Audit> audits = loadAllAudits();
        List<Audit> result = new ArrayList<>();
        for(Audit audit : audits){
            if(audit.getApproved().equals("未审核") || audit.getApproved().equals("不通过")){
                result.add(audit);
            }
        }
        return result;
    }

    //生成audit的id
    private static int genrateId(){
        List<Audit> audits = loadAllAudits();
        if(audits.isEmpty()){
            return 1;
        }
        int maxId = 0;
        for(Audit audit : audits){
            if(audit.getId() > maxId){
                maxId = audit.getId();
            }
        }
        return maxId + 1;
    }

    //根据卖家获取所有待审核的audit
    public static List<Audit> getAuditsBySeller(User seller) {
        List<Audit> audits = loadAllAudits();
        List<Audit> result = new ArrayList<>();
        for(Audit audit : audits){
            if(audit.getSeller() != null && audit.getSeller().getUsername().equals(seller.getUsername())){
                result.add(audit);
            }
        }
        return result;
    }

    //审核通过
    public static void approveAudit(int id) {
        List<Audit> audits = loadAllAudits();
        Audit audit = null;
        for (int i = 0; i < audits.size(); i++) {
            if (audits.get(i).getId() == id) {
                audit = audits.remove(i);
                break;
            }
        }
        if(audit != null){
            GoodManager.saveGood(new Good(audit));
        }
        saveAllAudits(audits);
    }

    //审核不通过
    public static void rejectAudit(int id, String reason, User user) {
        List<Audit> audits = loadAllAudits();
        Audit audit = null;
        for (Audit value : audits) {
            if (value.getId() == id) {
                audit = value;
                audit.setApproved("不通过");
                audit.setReason(reason);
                audit.setAuditor(user.getUsername());
                break;
            }
        }
        if (audit != null) {
            saveAllAudits(audits);
        }
    }

    //加载所有退款的audit
    public static List<Audit> loadAllRefundAudits(){
        List<Audit> audits = loadAllAudits();
        List<Audit> result = new ArrayList<>();
        for(Audit audit : audits){
            if(audit.getApproved().equals("正在退款")||
                    audit.getApproved().equals("退款失败")||
                    audit.getApproved().equals("退款成功")){
                    result.add(audit);
            }
        }
        return result;
    }

    //将要退款的soldGood转变成audit
    public static Audit soldGoodToAudit(SoldGood soldGood){
        Audit audit = new Audit();
        audit.setId(soldGood.getId());
        audit.setName(soldGood.getName());
        audit.setDescription(soldGood.getDescription());
        audit.setCategory(soldGood.getCategory());
        audit.setPrice(soldGood.getPrice());
        audit.setCondition(soldGood.getCondition());
        audit.setSeller(soldGood.getSeller());

        //退款方暂时代替为审核员
        audit.setAuditor(soldGood.getBuyer().getUsername());
        audit.setApproved("正在退款");

        return audit;
    }

    //退款失败的audit转变成soldGood(并重新生成订单）
    public static void refundFailedAuditToSoldGood(Audit audit) throws IOException {
        SoldGood soldGood = new SoldGood();
        soldGood.setId(audit.getId());
        soldGood.setName(audit.getName());
        soldGood.setDescription(audit.getDescription());
        soldGood.setCategory(audit.getCategory());
        soldGood.setPrice(audit.getPrice());
        soldGood.setCondition(audit.getCondition());
        soldGood.setSeller(audit.getSeller());
        for(User user : UserManager.loadAllUsers()){
            if(user.getUsername().equals(audit.getAuditor())){
                soldGood.setBuyer(user);
                break;
            }
        }
        GoodManager.saveSoldGood(soldGood);

        //重新生成订单
        Order order = new Order();
        order.setBuyerId(soldGood.getBuyer().getId());
        order.setGoodSoldId(soldGood.getId());
        OrderManager.saveOrder(order);
    }

    //成功退款
    public static void refundSuccess(int id){
        List<Audit> audits = AuditManager.loadAllAudits();
        Audit target = null;
        for(Audit audit : audits){
            if(audit.getId() == id){
                audit.setApproved("退款成功");
                target = audit;
                break;
            }
        }
        AuditManager.saveAllAudits(audits);
        if (target != null) {
            GoodManager.saveGood(target);
        }
    }

    //失败退款
    public static void refundFailed(int id, String reason, User user) throws IOException {
        List<Audit> audits = AuditManager.loadAllAudits();
        Audit target = null;
        String buyerName;
        for(Audit audit : audits){
            if(audit.getId() == id){
                buyerName = audit.getAuditor();
                audit.setApproved("退款失败");
                audit.setReason(reason);
                audit.setAuditor(user.getUsername());

                target = audit;
                target.setAuditor(buyerName);
                break;
            }
        }
        AuditManager.saveAllAudits(audits);
        if (target != null) {
            refundFailedAuditToSoldGood(target);
        }
    }
}
