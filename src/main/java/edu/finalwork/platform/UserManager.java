package edu.finalwork.platform;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class UserManager {
    private static final String USER_FILE = "data/users.txt";
    
    // 保存单个用户到文件（追加模式）
    public static void saveUser(User user) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USER_FILE, true))) {
            // 格式：ID|用户名|密码|状态
            int id = generateId();
            writer.println(id + "|" + user.getUsername() + "|" + user.getPassword() + "|" + user.getStatus());
        } catch (IOException e) {
            System.err.println("保存用户失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 保存所有用户（覆盖模式）
    private static void saveAllUsers(List<User> users) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USER_FILE))) {
            for (User user : users) {
                writer.println(user.getId() + "|" + user.getUsername() + "|" + user.getPassword() + "|" + user.getStatus());
            }
        } catch (IOException e) {
            System.err.println("保存用户列表失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 从文件加载所有用户
    public static List<User> loadAllUsers() {
        List<User> users = new ArrayList<>();
        File file = new File(USER_FILE);
        
        if (!file.exists()) {
            return users;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 4) {
                    User user = new User();
                    user.setId(Integer.parseInt(parts[0]));
                    user.setUsername(parts[1]);
                    user.setPassword(parts[2]);
                    user.setStatus(parts[3]);
                    users.add(user);
                }
            }
        } catch (IOException e) {
            System.err.println("读取用户文件失败: " + e.getMessage());
        }
        
        return users;
    }
    
    // 生成新的用户ID
    private static int generateId() {
        List<User> users = loadAllUsers();
        if (users.isEmpty()) {
            return 1;
        }
        int maxId = 0;
        for (User user : users) {
            if (user.getId() != null && user.getId() > maxId) {
                maxId = user.getId();
            }
        }
        return maxId + 1;
    }
    
    // 检查用户名是否存在
    public static boolean isUsernameExists(String username) {
        List<User> users = loadAllUsers();
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return true;
            }
        }
        return false;
    }
    
    // 验证登录
    public static User login(String username, String password) {
        List<User> users = loadAllUsers();
        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    //根据ID获取用户
    public static User getUserById(int userId) {
        List<User> users = loadAllUsers();
        for (User user : users) {
            if (user.getId() == userId) {
                return user;
            }
        }
        return null;
    }

    //根据用户名获取用户
    public static User getUserByUsername(String username) {
        List<User> users = loadAllUsers();
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    // 更新用户信息
    public static void updateUser(User user) {
        List<User> users = loadAllUsers();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.getId().equals(user.getId())) {
                users.set(i, user);
                break;
            }
        }
        saveAllUsers(users);
    }


}
