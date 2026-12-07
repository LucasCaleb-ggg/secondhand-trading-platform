package edu.finalwork.platform;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class App extends Application {
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        stage.setTitle("二手交易平台");
        Scene homeScene = createHomeScene();
        stage.setScene(homeScene);
        stage.show();
    }

    //首页界面
    private Scene createHomeScene() {

        //大标题
        Label title = new Label("欢迎来到照宇交易平台");
        title.setAlignment(Pos.CENTER);

        //副标题
        Label subtitle = new Label("安全 · 便捷 · 可靠的校园二手交易平台");
        subtitle.setAlignment(Pos.CENTER);

        //登录按钮
        Button login = new Button("登录");
        login.setOnAction(_ -> stage.setScene(createLoginScene()));

        //注册按钮
        Button sign = new Button("注册");
        sign.setOnAction(_ -> stage.setScene(createSignScene()));

        // 按钮包装容器
        HBox btnBox = new HBox(30);
        btnBox.getChildren().addAll(login, sign);
        btnBox.setAlignment(Pos.CENTER);

        // 总容器
        VBox root = new VBox(30);
        root.getChildren().addAll(title, subtitle, btnBox);
        root.setAlignment(Pos.CENTER);

        return new Scene(root, 600, 660);
    }

    //注册界面
    private Scene createSignScene() {
        //标题
        Label title = new Label("注册");
        title.setAlignment(Pos.CENTER);

        //账号输入
        Label username = new Label("账号");
        TextField usernameText = new TextField();
        usernameText.setPromptText("请输入账号");
        usernameText.setPrefWidth(280);
        HBox usernameBox = new HBox(8);
        usernameBox.getChildren().addAll(username, usernameText);
        usernameBox.setAlignment(Pos.CENTER);

        //密码输入
        Label password = new Label("密码");
        PasswordField passwordText = new PasswordField();
        passwordText.setPromptText("请输入密码");
        passwordText.setPrefWidth(280);
        HBox passwordBox = new HBox(8);
        passwordBox.getChildren().addAll(password, passwordText);
        passwordBox.setAlignment(Pos.CENTER);

        //再次确认密码
        Label confirmPassword = new Label("确认密码");
        PasswordField confirmPasswordText = new PasswordField();
        confirmPasswordText.setPromptText("请输入密码");
        confirmPasswordText.setPrefWidth(280);
        HBox confirmPasswordBox = new HBox(8);
        confirmPasswordBox.getChildren().addAll(confirmPassword, confirmPasswordText);
        confirmPasswordBox.setAlignment(Pos.CENTER);

        //注册按钮
        Button sign = new Button("注册");
        sign.setOnAction(_ -> {
            String _username_ = usernameText.getText();
            String _password_ = passwordText.getText();
            //检验是否输入为空
            if (_username_.isEmpty() || _password_.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("错误");
                alert.setHeaderText("请填写完整信息");
                alert.showAndWait();
                return;
            }
            //检验密码长度
            if (_password_.length() < 6) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("错误");
                alert.setHeaderText("密码长度不能小于6位");
                alert.showAndWait();
                return;
            }
            //检验密码一致
            if (!_password_.equals(confirmPasswordText.getText())) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("错误");
                alert.setHeaderText("密码不一致");
                alert.showAndWait();
                return;
            }
            //检验用户名是否存在
            if (UserManager.isUsernameExists(_username_)) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("错误");
                alert.setHeaderText("用户名已存在");
                alert.showAndWait();
                return;
            }
            //创建用户并保存
            User user = new User();
            user.setUsername(_username_);
            user.setPassword(_password_);
            UserManager.saveUser(user);
            stage.setScene(createHomeScene());
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("成功");
            alert.setHeaderText("注册成功");
            alert.showAndWait();
            stage.setScene(createHomeScene());
        });

        //返回按钮
        Button back = new Button("已有帐号");
        back.setOnAction(_ -> stage.setScene(createHomeScene()));

        //注册·返回包装容器
        HBox btnBox = new HBox(30);
        btnBox.getChildren().addAll(sign, back);
        btnBox.setAlignment(Pos.CENTER);

        //总容器
        VBox root = new VBox(25);
        root.getChildren().addAll(title, usernameBox, passwordBox, confirmPasswordBox, btnBox);
        root.setAlignment(Pos.CENTER);

        return new Scene(root, 600, 660);
    }

    //登录界面
    private Scene createLoginScene() {
        //标题
        Label title = new Label("登录");
        title.setAlignment(Pos.CENTER);

        //账号输入
        Label username = new Label("账号");
        TextField usernameText = new TextField();
        usernameText.setPromptText("请输入账号");
        usernameText.setPrefWidth(280);
        HBox usernameBox = new HBox(8);
        usernameBox.getChildren().addAll(username, usernameText);
        usernameBox.setAlignment(Pos.CENTER);

        //密码输入
        Label password = new Label("密码");
        PasswordField passwordText = new PasswordField();
        passwordText.setPromptText("请输入密码");
        passwordText.setPrefWidth(280);
        HBox passwordBox = new HBox(8);
        passwordBox.getChildren().addAll(password, passwordText);
        passwordBox.setAlignment(Pos.CENTER);

        //登录按钮
        Button login = new Button("登录");
        login.setOnAction(_ -> {
            String _username_ = usernameText.getText();
            String _password_ = passwordText.getText();

            // 检验是否输入为空
            if (_username_.isEmpty() || _password_.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("错误");
                alert.setHeaderText("请填写完整信息");
                alert.showAndWait();
                return;
            }

            // 验证登录
            User user = UserManager.login(_username_, _password_);
            if (user == null) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("错误");
                alert.setHeaderText("用户名或密码错误");
                alert.showAndWait();
                return;
            }

            // 判断是否为管理员
            if (_username_.startsWith("admin")) {
                // 管理员登录，跳转到管理员界面
                stage.setScene(createAdminScene(user));
            } else {
                //判断是否被封号
                if (user.getStatus().equals("封号")) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("错误");
                    alert.setHeaderText("用户被封号");
                    alert.showAndWait();
                    stage.setScene(createLoginScene());
                }else{
                    // 普通用户登录，跳转到普通用户界面
                    stage.setScene(createUserScene(user));
                }
            }
        });

        //返回按钮
        Button back = new Button("没有帐号");
        back.setOnAction(_ -> stage.setScene(createHomeScene()));

        //登录·返回包装
        HBox btnBox = new HBox(30);
        btnBox.getChildren().addAll(login, back);
        btnBox.setAlignment(Pos.CENTER);

        //总容器
        VBox root = new VBox(25);
        root.getChildren().addAll(title, usernameBox, passwordBox, btnBox);
        root.setAlignment(Pos.CENTER);

        return new Scene(root, 600, 660);
    }

    //普通用户界面
    private Scene createUserScene(User user) {
        BorderPane root = new BorderPane();

        // 顶部区域
        VBox topArea = new VBox(15);
        topArea.setAlignment(Pos.CENTER);

        // 标题
        Label title = new Label("照宇校园跳蚤市场");

        //返回按钮
        Button back = new Button("返回");
        back.setOnAction(_ -> stage.setScene(createHomeScene()));

        // 搜索框和个人中心按钮
        HBox searchBox = new HBox(15);
        searchBox.setAlignment(Pos.CENTER);

        TextField searchField = new TextField();
        searchField.setPromptText("请输入商品名称");
        searchField.setPrefWidth(300);

        Button searchButton = new Button("搜索");
        searchButton.setOnAction(_ -> {
            String keyword = searchField.getText();
            List<Good> goods = GoodManager.searchGoods(keyword);
            displayGoodsGrid(goods, root, user);
        });

        Button showAllButton = new Button("全部商品");
        showAllButton.setOnAction(_ -> {
            List<Good> goods = GoodManager.loadAllGoods();
            displayGoodsGrid(goods, root, user);
        });

        Button personalCenter = new Button("个人中心");
        personalCenter.setOnAction(_ -> stage.setScene(createPersonalCenterScene(user)));

        searchBox.getChildren().addAll(back,searchField, searchButton, showAllButton, personalCenter);
        topArea.getChildren().addAll(title, searchBox);

        root.setTop(topArea);

        // 中间商品展示区域
        List<Good> allGoods = GoodManager.loadAllGoods();
        displayGoodsGrid(allGoods, root, user);

        return new Scene(root, 900, 700);
    }

    //展示商品网格-----
    private void displayGoodsGrid(List<Good> goods, BorderPane root, User currentUser) {
        // 创建滚动面板
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);

        // 商品容器（使用 FlowPane 实现自动换行的网格布局）
        FlowPane goodsContainer = new FlowPane(15, 15);
        goodsContainer.setHgap(15);
        goodsContainer.setVgap(15);
        goodsContainer.setAlignment(Pos.TOP_CENTER);

        if (goods.isEmpty()) {
            Label noGoodsLabel = new Label("暂无商品");
            goodsContainer.getChildren().add(noGoodsLabel);
        } else {
            for (Good good : goods) {
                // 创建商品卡片
                VBox goodCard = createGoodCard(good, currentUser);
                goodsContainer.getChildren().add(goodCard);
            }
        }

        scrollPane.setContent(goodsContainer);
        root.setCenter(scrollPane);
    }

    // 创建单个商品卡片-----
    private VBox createGoodCard(Good good, User currentUser) {
        VBox card = new VBox(10);
        card.setPrefWidth(220);

        // 商品名称
        Label nameLabel = new Label(good.getName());
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(190);

        // 商品描述
        Label descLabel = new Label(good.getDescription());
        descLabel.setWrapText(true);
        descLabel.setMaxWidth(190);

        // 新旧程度（星级）
        String stars = generateStars(good.getCondition());
        Label conditionLabel = new Label(stars);
        
        // 商品价格
        Label priceLabel = new Label(String.format("¥%.2f", good.getPrice()));

        // 卖家信息
        Label sellerLabel = new Label("卖家: " + good.getSeller().getUsername());

        // 分割线
        Separator separator = new Separator();

        // 按钮区域
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);

        Button addToCartBtn = new Button("加入购物车");
        addToCartBtn.setPrefWidth(90);


        // 如果已在购物车中，初始化按钮状态
        if (CartManager.isGoodInCart(good.getId(), currentUser.getId())) {
            addToCartBtn.setText("取消购物车");
        }
        
        addToCartBtn.setOnAction(_ -> {
            String currentText = addToCartBtn.getText();
            
            if ("加入购物车".equals(currentText)) {
                // 添加到购物车
                Cart cart = new Cart();
                cart.setBuyerId(currentUser.getId());
                cart.setGoodId(good.getId());

                CartManager.addToCart(cart);
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("成功");
                alert.setHeaderText("添加成功");
                alert.showAndWait();

                // 改变按钮状态
                addToCartBtn.setText("取消购物车");
            } else {
                // 从购物车取消
                int cartId = 0;
                List<Cart> carts = CartManager.loadAllCarts();

                // 查找对应的购物车记录
                for (Cart cart : carts) {
                    if (cart.getBuyerId().equals(currentUser.getId()) &&
                             cart.getGoodId().equals(good.getId())) {
                        cartId = cart.getId();
                        break;
                    }
                }

                // 检查是否找到购物车记录
                if (cartId != 0) {
                    CartManager.deleteCart(cartId);

                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("成功");
                    alert.setHeaderText("已从购物车移除");
                    alert.setContentText("商品：" + good.getName());
                    alert.showAndWait();

                    // 恢复按钮状态
                    addToCartBtn.setText("加入购物车");
                } else {
                    // 未找到购物车记录，可能是数据不一致
                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setTitle("提示");
                    alert.setHeaderText("该商品不在购物车中");
                    alert.setContentText("可能已被移除或数据异常，请刷新页面后重试");
                    alert.showAndWait();

                    // 重置按钮状态
                    addToCartBtn.setText("加入购物车");
                }
            }
        });

        Button buyBtn = new Button("购买");
        buyBtn.setPrefWidth(90);

        buyBtn.setOnAction(_ -> {
            // 确认购买
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("确认购买");
            confirm.setHeaderText("确定要购买此商品吗？");
            confirm.setContentText("商品：" + good.getName() + "\n价格：¥" + String.format("%.2f", good.getPrice()));
            
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    // 处理已经加入购物车再购买
                    if (CartManager.isGoodInCart(good.getId(), currentUser.getId())) {
                        int cartId = 0;
                        List<Cart> carts = CartManager.loadAllCarts();
                        for (Cart cart : carts) {
                            if (cart.getBuyerId().equals(currentUser.getId()) &&
                                    cart.getGoodId().equals(good.getId()))
                            {
                                cartId = cart.getId();
                                break;
                            }
                        }
                        if (cartId != 0) {
                            CartManager.deleteCart(cartId);
                        }
                    }

                    // 改变按钮样式和文本为"已售"
                    buyBtn.setText("已售");
                    buyBtn.setDisable(true);
                    
                    // 同时禁用加入购物车按钮
                    addToCartBtn.setDisable(true);

                    // 把相应货物移到已售
                    int GoodGuide = GoodManager.moveGoodToSoldFile(good.getId(), currentUser.getId());

                    // 保存订单
                    Order order = new Order();
                    order.setBuyerId(currentUser.getId());
                    order.setGoodSoldId(GoodGuide);
                    try {
                        OrderManager.saveOrder(order);
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }

                    // 显示购买成功提示
                    Alert success = new Alert(Alert.AlertType.INFORMATION);
                    success.setTitle("购买成功");
                    success.setHeaderText("恭喜您成功购买商品！");
                    success.setContentText("商品：" + good.getName() + "\n卖家：" + good.getSeller().getUsername() + "\n价格：¥" + String.format("%.2f", good.getPrice()) + "\n\n订单详情将在个人中心查看（功能待实现）");
                    success.showAndWait();
                }
            });
        });

        buttonBox.getChildren().addAll(addToCartBtn, buyBtn);

        card.getChildren().addAll(nameLabel, descLabel, conditionLabel, priceLabel, sellerLabel, separator, buttonBox);

        return card;
    }

    // 生成星级字符串
    private String generateStars(int condition) {
        StringBuilder stars = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            if (i <= condition) {
                stars.append("★");
            } else {
                stars.append("☆");
            }
        }
        return stars.toString();
    }

    //个人中心界面
    private Scene createPersonalCenterScene(User user) {
        // 个人信息
        Label usernameLabel = new Label("用户名：" + user.getUsername());
        usernameLabel.setFont(new Font(16));
        usernameLabel.setPadding(new Insets(10));
        VBox personalInfoBox = new VBox(usernameLabel);
        personalInfoBox.setAlignment(Pos.CENTER);

        // 我的商品
        Label myGoodsLabel = new Label("我的商品");
        myGoodsLabel.setFont(new Font(16));
        myGoodsLabel.setPadding(new Insets(10));
        Button viewMyGoodsButton = new Button("查看商品");
        viewMyGoodsButton.setOnAction(_ -> {
            //转到我的商品界面
            Scene myGoodsScene = createMyGoodsScene(user);
            stage.setScene(myGoodsScene);
        });
        VBox myGoodsBox = new VBox(myGoodsLabel, viewMyGoodsButton);
        myGoodsBox.setAlignment(Pos.CENTER);

        //发布商品
        Label publishLabel = new Label("发布商品");
        publishLabel.setFont(new Font(16));
        publishLabel.setPadding(new Insets(10));
        Button publishButton = new Button("发布商品");
        publishButton.setOnAction(_ -> {
            //转到发布商品界面
            Scene publishScene = createPublishScene(user);
            stage.setScene(publishScene);
        });
        VBox publishBox = new VBox(publishLabel, publishButton);
        publishBox.setAlignment(Pos.CENTER);

        // 购物车
        Label cartLabel = new Label("购物车");
        cartLabel.setFont(new Font(16));
        cartLabel.setPadding(new Insets(10));
        Button viewCartButton = new Button("查看购物车");
        viewCartButton.setOnAction(_ ->{
            //转到购物车界面
            Scene cartScene = createCartScene(user);
            stage.setScene(cartScene);
        });
        VBox cartBox = new VBox(cartLabel, viewCartButton);
        cartBox.setAlignment(Pos.CENTER);


        //个人订单
        Label ordersLabel = new Label("个人订单");
        ordersLabel.setFont(new Font(16));
        ordersLabel.setPadding(new Insets(10));
        Button viewOrdersButton = new Button("查看个人订单");
        viewOrdersButton.setOnAction(_ -> {
            //转到订单界面
            Scene ordersScene = createOrdersScene(user);
            stage.setScene(ordersScene);
        });
        VBox ordersBox = new VBox(ordersLabel, viewOrdersButton);
        ordersBox.setAlignment(Pos.CENTER);

        //我的，发布，购物车和订单
        HBox cartAndOrdersBox = new HBox(myGoodsBox, publishBox, cartBox, ordersBox);
        cartAndOrdersBox.setAlignment(Pos.CENTER);

        //返回按钮
        Button backButton = new Button("返回");
        backButton.setPadding(new Insets(10));
        backButton.setAlignment(Pos.CENTER);
        backButton.setOnAction(_ -> stage.setScene(createUserScene(user)));
        HBox backButtonBox = new HBox(backButton);
        backButtonBox.setAlignment(Pos.CENTER);

        VBox personalCenterBox = new VBox(usernameLabel, cartAndOrdersBox, backButton);
        personalCenterBox.setAlignment(Pos.CENTER);

        return new Scene(personalCenterBox, 600, 660);
    }

    //我的商品界面
    private Scene createMyGoodsScene(User user) {
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);

        //标题
        Label title = new Label(user.getUsername()+"的小小商品发布会");
        title.setFont(new Font(20));

        // 创建商品网格

        // 获取用户已上架的商品
        List<Good> goods = GoodManager.getGoodsBySeller(user);
        // 获取用户正在审核的商品
        List<Audit> audits= AuditManager.getAuditsBySeller(user);
        ScrollPane goodsGrid = new ScrollPane();
        goodsGrid.setFitToWidth(true);

        FlowPane goodsFlow = new FlowPane();
        goodsFlow.setHgap(10);
        goodsFlow.setVgap(10);
        goodsFlow.setAlignment(Pos.CENTER);
        if(audits.isEmpty()){
            Label noGoodsLabel = new Label("您还没有发布商品");
            goodsFlow.getChildren().add(noGoodsLabel);
        }else{
            //已上架的商品
            for(Good good : goods){
                VBox goodCard = createGoodCardForSeller(good, user);
                goodsFlow.getChildren().add(goodCard);
            }

            //审核阶段的商品
            for (Audit audit : audits){
                VBox auditCard = createAuditCardForSeller(audit);
                goodsFlow.getChildren().add(auditCard);
            }
        }
        goodsGrid.setContent(goodsFlow);

        //底部返回按钮和标识
        Button backButton = new Button("返回");
        backButton.setOnAction(_ -> stage.setScene(createPersonalCenterScene(user)));
        Label identifier = new Label("请不要发布不良产品哦，记得文明用语。。。");
        HBox bottomBox = new HBox(backButton, identifier);
        bottomBox.setAlignment(Pos.CENTER);

        root.getChildren().addAll(title, goodsGrid, bottomBox);
        return new Scene(root, 600, 660);
    }

    //创建个人发布商品卡片(已上架)
    private VBox createGoodCardForSeller(Good good, User user) {
        VBox auditCard = new VBox(10);
        auditCard.setAlignment(Pos.CENTER);

        //商品名称
        Label nameLabel = new Label("商品名称：" + good.getName());
        HBox nameBox = new HBox(10,nameLabel);
        nameBox.setAlignment(Pos.CENTER);

        //商品描述
        Label descLabel = new Label("商品描述：" + good.getDescription());
        HBox descBox = new HBox(10,descLabel);
        descBox.setAlignment(Pos.CENTER);

        //商品价格
        Label priceLabel = new Label("商品价格：" + good.getPrice());
        HBox priceBox = new HBox(10,priceLabel);
        priceBox.setAlignment(Pos.CENTER);

        //商品分类
        Label categoryLabel = new Label("商品分类：" + good.getCategory());
        HBox categoryBox = new HBox(10,categoryLabel);
        categoryBox.setAlignment(Pos.CENTER);

        //商品新旧程度
        Label conditionLabel = new Label("商品新旧程度：" + generateStars(good.getCondition()));
        HBox conditionBox = new HBox(10,conditionLabel);
        conditionBox.setAlignment(Pos.CENTER);

        VBox auditInfoBox = new VBox(10, nameBox, descBox, priceBox, categoryBox, conditionBox);

        //下架按钮
        HBox UnpublishBox = new HBox();
        UnpublishBox.setAlignment(Pos.CENTER);

        Button unpublishButton = new Button("下架");
        unpublishButton.setOnAction(_ -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("提示");
            alert.setHeaderText("下架商品");
            alert.setContentText("是否确定下架该商品？");
            alert.showAndWait().ifPresent(result -> {
                if (result == ButtonType.OK) {
                    // 删除商品
                    GoodManager.deleteGood(good.getId());
                    stage.setScene(createMyGoodsScene(user));
                }
            });
        });
        UnpublishBox.getChildren().addAll(unpublishButton);

        auditCard.getChildren().addAll(auditInfoBox, UnpublishBox);
        return auditCard;
    }

    //创建个人发布商品卡片(正在审核)
    private VBox createAuditCardForSeller(Audit audit) {
        VBox auditCard = new VBox(10);
        auditCard.setAlignment(Pos.CENTER);

        //商品名称
        Label nameLabel = new Label("商品名称：" + audit.getName());
        HBox nameBox = new HBox(10,nameLabel);
        nameBox.setAlignment(Pos.CENTER);

        //商品描述
        HBox descBox = new HBox();
        Label descLabel = new Label("商品描述：" + audit.getDescription());
        descBox.getChildren().addAll(descLabel);
        descBox.setAlignment(Pos.CENTER);


        //商品价格
        Label priceLabel = new Label("商品价格：" + audit.getPrice());
        HBox priceBox = new HBox(10,priceLabel);
        priceBox.setAlignment(Pos.CENTER);

        //商品分类
        Label categoryLabel = new Label("商品分类：" + audit.getCategory());
        HBox categoryBox = new HBox(10,categoryLabel);
        categoryBox.setAlignment(Pos.CENTER);

        //商品新旧程度
        Label conditionLabel = new Label("商品新旧程度：" + generateStars(audit.getCondition()));
        HBox conditionBox = new HBox(10,conditionLabel);
        conditionBox.setAlignment(Pos.CENTER);

        VBox auditInfoBox = new VBox(10, nameBox, descBox, priceBox, categoryBox, conditionBox);

        //审核状态
        HBox statusBox = new HBox();
        if(audit.getApproved().equals("未审核")){
            Label statusLabel = new Label("审核状态：" + audit.getApproved());
            statusBox.getChildren().add(statusLabel);
        }else{
            Button viewReasonButton = new Button("审核不通过");
            viewReasonButton.setOnAction(_ -> {
                //理由提示
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("审核结果");
                alert.setHeaderText("不通过");
                alert.setContentText(audit.getReason());
                alert.showAndWait();
            });
            statusBox.getChildren().addAll(viewReasonButton);
        }
        statusBox.setAlignment(Pos.CENTER);

        auditCard.getChildren().addAll(auditInfoBox, statusBox);
        return auditCard;
    }

    //发布界面
    private Scene createPublishScene(User user) {
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);

        //商品名称
        Label nameLabel = new Label("商品名称：");
        TextField nameField = new TextField();
        nameField.setPromptText("请输入商品名称");
        nameField.setPrefWidth(300);
        HBox nameBox = new HBox(10,nameLabel, nameField);
        nameBox.setAlignment(Pos.CENTER);

        //商品描述
        Label descLabel = new Label("商品描述：");
        TextField descText = new TextField();
        descText.setPromptText("请输入商品描述");
        descText.setPrefWidth(300);
        HBox descBox = new HBox(10,descLabel, descText);
        descBox.setAlignment(Pos.CENTER);

        //商品分类
        Label categoryLabel = new Label("商品分类：");
        TextField categoryText = new TextField();
        categoryText.setPromptText("请输入商品分类");
        categoryText.setPrefWidth(300);
        HBox categoryBox = new HBox(10,categoryLabel, categoryText);
        categoryBox.setAlignment(Pos.CENTER);

        //商品价格
        Label priceLabel = new Label("商品价格：");
        TextField priceText = new TextField();
        priceText.setPromptText("请输入商品价格");
        priceText.setPrefWidth(300);
        HBox priceBox = new HBox(priceLabel, priceText);
        priceBox.setAlignment(Pos.CENTER);

        //新旧程度
        Label conditionLabel = new Label("新旧程度：");
        TextField conditionText = new TextField();
        conditionText.setPromptText("请输入商品新旧程度(1-5星)");
        conditionText.setPrefWidth(300);
        HBox conditionBox = new HBox(conditionLabel, conditionText);
        conditionBox.setAlignment(Pos.CENTER);

        //返回与发布
        Button backButton = new Button("返回");
        backButton.setOnAction(_ -> stage.setScene(createPersonalCenterScene(user)));
        Button publishButton = new Button("发布");
        publishButton.setOnAction(_ -> {
            //发布商品
            Audit audit = new Audit();
            audit.setName(nameField.getText());
            audit.setDescription(descText.getText());
            audit.setCategory(categoryText.getText());
            audit.setPrice(Double.parseDouble(priceText.getText()));
            audit.setCondition(Integer.parseInt(conditionText.getText()));
            audit.setSeller(user);
            audit.setApproved("正在退款");
            AuditManager.saveAudit(audit);

            //提示
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("正在发布");
            alert.setHeaderText("您的商品正在审核，如果审核通过则会成功发布！");
            alert.showAndWait();

            //返回个人中心
            stage.setScene(createPersonalCenterScene(user));
        });
        HBox buttonBox = new HBox(40,backButton, publishButton);
        buttonBox.setAlignment(Pos.CENTER);

        root.getChildren().addAll(nameBox, descBox, categoryBox, priceBox, conditionBox, buttonBox);
        return new Scene(root, 600, 660);
    }

    //购物车界面
    private Scene createCartScene(User user) {
        BorderPane root = new BorderPane();

        // 顶部区域
        VBox topArea = new VBox(15);
        topArea.setAlignment(Pos.CENTER);

        // 标题
        Label titleLabel = new Label(user.getUsername() + "的购物车");

        // 返回按钮
        Button backButton = new Button("返回个人中心");
        backButton.setOnAction(_ -> stage.setScene(createPersonalCenterScene(user)));

        topArea.getChildren().addAll(titleLabel, backButton);
        root.setTop(topArea);

        // 中间购物车商品展示区域
        displayCartGrid(root, user);

        // 底部区域
        HBox bottomArea = new HBox(15);
        bottomArea.setAlignment(Pos.CENTER);
        Button checkoutButton = new Button("全部购买");
        checkoutButton.setOnAction(_ -> {
            // 获取用户购物车
            List<Cart> userCarts = CartManager.getCartsByBuyer(user.getId());

            if (userCarts.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("提示");
                alert.setHeaderText("购物车为空");
                alert.showAndWait();
                return;
            }

            // 确认全部购买
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("确认全部购买");
            confirm.setHeaderText("确定要购买购物车中的 " + userCarts.size() + " 件商品吗？");

            // 计算总价
            double totalPrice = 0;
            for (Cart cart : userCarts) {
                Good good = GoodManager.getGoodById(cart.getGoodId());
                if (good != null) {
                    totalPrice += good.getPrice();
                }
            }
            confirm.setContentText("总计：¥" + String.format("%.2f", totalPrice));

            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    int successCount = 0;
                    int failCount = 0;

                    // 遍历购物车，逐个购买
                    for (Cart cart : userCarts) {
                        Good good = GoodManager.getGoodById(cart.getGoodId());
                        if (good != null) {
                            try {
                                // 移动商品到已售
                                int goodGuide = GoodManager.moveGoodToSoldFile(good.getId(), user.getId());

                                // 保存订单
                                Order order = new Order();
                                order.setBuyerId(user.getId());
                                order.setGoodSoldId(goodGuide);
                                OrderManager.saveOrder(order);

                                // 从购物车中删除
                                CartManager.deleteCart(cart.getId());

                                successCount++;
                            } catch (IOException ex) {
                                ex.printStackTrace();
                                failCount++;
                            }
                        } else {
                            // 商品不存在，清理购物车记录
                            CartManager.deleteCart(cart.getId());
                        }
                    }

                    // 显示购买结果
                    Alert result = new Alert(Alert.AlertType.INFORMATION);
                    result.setTitle("购买结果");
                    result.setHeaderText("全部购买完成");
                    result.setContentText("成功购买：" + successCount + " 件商品\n失败：" + failCount + " 件商品");
                    result.showAndWait();

                    // 刷新购物车界面
                    displayCartGrid(root, user);
                }
            });
        });
        Button clearButton = new Button("清空购物车");
        clearButton.setOnAction(_ -> {
            //清空购物车
            CartManager.clearCart(user);
            //提示
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("清空购物车");
            alert.setHeaderText("购物车已清空");
            alert.showAndWait();
            //返回个人中心
            stage.setScene(createPersonalCenterScene(user));
        });
        bottomArea.getChildren().addAll(checkoutButton, clearButton);
        root.setBottom(bottomArea);

        return new Scene(root, 900, 700);
    }

    // 展示购物车商品网格
    private void displayCartGrid(BorderPane root, User currentUser) {
        // 创建滚动面板
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);

        // 购物车商品容器（使用 FlowPane 实现自动换行的网格布局）
        FlowPane cartContainer = new FlowPane(15, 15);
        cartContainer.setHgap(15);
        cartContainer.setVgap(15);
        cartContainer.setAlignment(Pos.TOP_CENTER);

        // 获取用户的购物车商品
        List<Cart> userCarts = CartManager.getCartsByBuyer(currentUser.getId());

        if (userCarts.isEmpty()) {
            Label emptyLabel = new Label("购物车为空");
            cartContainer.getChildren().add(emptyLabel);
        } else {
            for (Cart cart : userCarts) {
                // 根据商品ID获取商品信息
                Good good = GoodManager.getGoodById(cart.getGoodId());
                if (good != null) {
                    // 创建购物车商品卡片
                    VBox cartCard = createCartCard(good, cart, currentUser, root);
                    cartContainer.getChildren().add(cartCard);
                }
            }
        }

        scrollPane.setContent(cartContainer);
        root.setCenter(scrollPane);
    }

    // 创建单个购物车商品卡片
    private VBox createCartCard(Good good, Cart cart, User currentUser, BorderPane root) {
        VBox card = new VBox(10);
        card.setPrefWidth(220);

        // 商品名称
        Label nameLabel = new Label(good.getName());
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(190);

        // 商品价格
        Label priceLabel = new Label(String.format("¥%.2f", good.getPrice()));

        // 卖家信息
        Label sellerLabel = new Label("卖家: " + good.getSeller().getUsername());

        // 分割线
        Separator separator = new Separator();

        // 按钮区域
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);

        Button buyNowBtn = new Button("立即购买");
        buyNowBtn.setPrefWidth(90);
        buyNowBtn.setOnAction(_ -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("确认购买");
            confirm.setHeaderText("确定要购买此商品吗？");
            confirm.setContentText("商品：" + good.getName() + "\n价格：¥" + String.format("%.2f", good.getPrice()));

            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        // 移动商品到已售
                        int goodGuide = GoodManager.moveGoodToSoldFile(good.getId(), currentUser.getId());

                        // 保存订单
                        Order order = new Order();
                        order.setBuyerId(currentUser.getId());
                        order.setGoodSoldId(goodGuide);
                        OrderManager.saveOrder(order);

                        // 从购物车中删除
                        CartManager.deleteCart(cart.getId());

                        // 刷新购物车界面
                        displayCartGrid(root, currentUser);

                        Alert success = new Alert(Alert.AlertType.INFORMATION);
                        success.setTitle("购买成功");
                        success.setHeaderText("恭喜您成功购买商品！");
                        success.setContentText("商品：" + good.getName() + "\n卖家：" + good.getSeller().getUsername() + "\n价格：¥" + String.format("%.2f", good.getPrice()));
                        success.showAndWait();
                    } catch (IOException ex) {
                        ex.printStackTrace();
                        Alert error = new Alert(Alert.AlertType.ERROR);
                        error.setTitle("错误");
                        error.setHeaderText("购买失败");
                        error.showAndWait();
                    }
                }
            });
        });

        Button removeBtn = new Button("移除");
        removeBtn.setPrefWidth(90);
        removeBtn.setOnAction(_ -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("确认移除");
            confirm.setHeaderText("确定要从购物车移除此商品吗？");

            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    CartManager.deleteCart(cart.getId());
                    displayCartGrid(root, currentUser);

                    Alert success = new Alert(Alert.AlertType.INFORMATION);
                    success.setTitle("成功");
                    success.setHeaderText("已从购物车移除");
                    success.showAndWait();
                }
            });
        });

        buttonBox.getChildren().addAll(buyNowBtn, removeBtn);

        card.getChildren().addAll(nameLabel, priceLabel, sellerLabel, separator, buttonBox);

        return card;
    }

    // 订单界面
    private Scene createOrdersScene(User user) {
        BorderPane root = new BorderPane();

        // 顶部区域
        HBox topBox = new HBox(10);
        topBox.setAlignment(Pos.CENTER);
        topBox.getChildren().add(new Label(user.getUsername()+"的订单界面"));
        Button backBtn = new Button("返回");
        backBtn.setOnAction(_ -> stage.setScene(createPersonalCenterScene(user)));
        topBox.getChildren().add(backBtn);
        root.setTop(topBox);
        root.setPadding(new Insets(10));

        //中间区域
        displayOrderGrid(root, user);

        return new Scene(root, 600, 660);
    }

    //展示订单网格
    private void displayOrderGrid(BorderPane root, User user) {
        //创建滚动界面
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);

        //创建订单容器
        FlowPane orderContainer = new FlowPane(10, 10);
        orderContainer.setHgap(15);
        orderContainer.setVgap(15);
        orderContainer.setAlignment(Pos.CENTER);

        //获取用户所有订单
        List<SoldGood> soldGoods = GoodManager.getSoldGoodsByBuyerId(user.getId());

        if(soldGoods.isEmpty()){
            Label noOrdersLabel = new Label("您没有订单");
            orderContainer.getChildren().add(noOrdersLabel);
        }else{
            for (Audit audit : AuditManager.loadAllAudits()){
                if (audit.getApproved().equals("正在退款")||
                        audit.getApproved().equals("退款失败")||
                        audit.getApproved().equals("退款成功"))
                {
                        VBox refundCard = createRefundCardForUser(audit, user);
                        orderContainer.getChildren().add(refundCard);
                }

            }
            for(SoldGood soldGood : soldGoods){
                //创建订单卡片
                VBox orderCard = createOrderCard(soldGood, user);
                orderContainer.getChildren().add(orderCard);
            }
        }

        scrollPane.setContent(orderContainer);
        root.setCenter(scrollPane);
    }

    //退款订单卡片
    private VBox createRefundCardForUser(Audit audit, User user) {
        VBox card = new VBox(10);
        card.setPrefWidth(220);

        // 订单商品名称
        Label nameLabel = new Label(audit.getName());

        // 商品价格
        Label priceLabel = new Label(String.format("¥%.2f", audit.getPrice()));

        // 卖家信息
        Label sellerLabel = new Label("卖家: " + audit.getSeller().getUsername());

        // 分割线
        Separator separator = new Separator();

        //详情
        VBox detailBox = new VBox(10);
        detailBox.setAlignment(Pos.CENTER);
        Button detailBtn = new Button(audit.getApproved());
        detailBtn.setOnAction(_ -> {
            Alert detail = new Alert(Alert.AlertType.INFORMATION);
            detail.setTitle("订单详情");
            detail.setHeaderText("订单号：" + audit.getId());
            if (audit.getApproved().equals("正在退款")){
                detail.setContentText("商品：" + audit.getName() +
                        "\n卖家：" + audit.getSeller().getUsername() +
                        "\n价格：¥" + String.format("%.2f", audit.getPrice()));
            } else if (audit.getApproved().equals("退款失败")) {
                detail.setContentText("商品：" + audit.getName() +
                        "\n卖家：" + audit.getSeller().getUsername() +
                        "\n价格：¥" + String.format("%.2f", audit.getPrice()) +
                        "\n失败原因：" + audit.getReason());
            }else if (audit.getApproved().equals("退款成功")){
                detail.setContentText("商品：" + audit.getName() +
                        "\n卖家：" + audit.getSeller().getUsername() +
                        "\n价格：¥" + String.format("%.2f", audit.getPrice()) +
                        "恭喜退款成功！祝您生活愉快！");
            }
            detail.showAndWait();
            createOrdersScene(user);
        });
        detailBox.getChildren().add(detailBtn);

        card.getChildren().addAll(nameLabel, priceLabel, sellerLabel, separator, detailBox);
        return card;
    }

    //创建订单卡片
    private VBox createOrderCard(SoldGood soldGood, User user) {
        VBox card = new VBox(10);
        card.setPrefWidth(220);

        // 订单商品名称
        Label nameLabel = new Label(soldGood.getName());

        // 商品价格
        Label priceLabel = new Label(String.format("¥%.2f", soldGood.getPrice()));

        // 卖家信息
        Label sellerLabel = new Label("卖家: " + soldGood.getSeller().getUsername());

        // 分割线
        Separator separator = new Separator();

        //退款按钮
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        Button refundBtn = new Button("退款");
        refundBtn.setOnAction(_ -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("确认退款");
            confirm.setHeaderText("确定要退款吗？");
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        OrderManager.refund(soldGood.getId());

                        Alert success = new Alert(Alert.AlertType.INFORMATION);
                        success.setTitle("成功");
                        success.setHeaderText("退款申请已提交");
                        success.setContentText("您的退款申请已提交，请等待管理员审核");
                        success.showAndWait();

                        // 刷新订单界面
                        stage.setScene(createOrdersScene(user));
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            });
        });
        buttonBox.getChildren().add(refundBtn);

        card.getChildren().addAll(nameLabel, priceLabel, sellerLabel, separator, buttonBox);
        return card;
    }

    //------------------------------------------------------------------------------------------------

    //管理员界面
    private Scene createAdminScene(User user) {
        BorderPane root = new BorderPane();
        // 顶部区域(标题)
        HBox topBox = new HBox(10);
        topBox.setAlignment(Pos.CENTER);
        topBox.getChildren().add(new Label(user.getUsername()+"的管理员页面"));
        root.setTop(topBox);

        //中间区域(商品审核)
        HBox middleBox = new HBox(10);
        middleBox.setAlignment(Pos.CENTER);
        middleBox.getChildren().add(new Label("商品审核"));

        // 创建商品审核容器(滚动网状布局)
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        FlowPane auditsContainer = new FlowPane(10, 10);
        auditsContainer.setHgap(15);
        auditsContainer.setVgap(15);
        auditsContainer.setAlignment(Pos.CENTER);
        for(Audit audit : AuditManager.loadAllUnapprovedAudits()){
            //创建商品卡片
            VBox card = createAuditCardForAdmin(audit, user);
            auditsContainer.getChildren().add(card);
        }
        scrollPane.setContent(auditsContainer);
        VBox auditsBox = new VBox(10);
        auditsBox.getChildren().addAll(middleBox, scrollPane);
        root.setCenter(auditsBox);

        //右边区域(功能选择)
        VBox rightBox = new VBox(10);
        rightBox.setAlignment(Pos.CENTER);

        Button auditBtn = new Button("退款审核");
        auditBtn.setOnAction(_ -> stage.setScene(createAuditControlScene(user)));

        Button userManagementBtn = new Button("用户管理");
        userManagementBtn.setOnAction(_ -> stage.setScene(createUserControlScene(user)));

        Button statisticsBtn = new Button("数据统计");
        statisticsBtn.setOnAction(_ -> stage.setScene(createStatisticsScene(user)));
        rightBox.getChildren().addAll(auditBtn, userManagementBtn, statisticsBtn);
        root.setRight(rightBox);

        //底部区域(返回与声明)
        HBox bottomBox = new HBox(10);
        bottomBox.setAlignment(Pos.CENTER);
        Button backBtn = new Button("返回");
        backBtn.setOnAction(_ -> stage.setScene(createHomeScene()));
        bottomBox.getChildren().addAll(backBtn, new Label("二手交易平台管理员，主张公正，公开，公平！"));
        root.setBottom(bottomBox);

        return new Scene(root, 900, 700);
    }

    //商品卡片(单个审核)
    private VBox createAuditCardForAdmin(Audit audit, User user) {
        VBox card = new VBox(10);
        card.setPrefWidth(220);

        //商品名称
        Label nameLabel = new Label(audit.getName());

        //商品描述
        Label descriptionLabel = new Label(audit.getDescription());

        //商品分类
        Label categoryLabel = new Label("分类: " + audit.getCategory());

        //商品新旧程度
        Label conditionLabel = new Label("新旧程度: " + generateStars(audit.getCondition()));

        //商品价格
        Label priceLabel = new Label(String.format("¥%.2f", audit.getPrice()));

        //卖家信息
        Label sellerLabel = new Label("卖家: " + audit.getSeller().getUsername());

        //分割线
        Separator separator = new Separator();

        //按钮
        Button approveBtn = new Button("通过");
        approveBtn.setOnAction(_ -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("通过商品");
            alert.setHeaderText("通过商品");
            alert.setContentText("确认通过吗？");
            alert.showAndWait().ifPresent(result -> {
                if (result == ButtonType.OK) {
                    AuditManager.approveAudit(audit.getId());
                    stage.setScene(createAdminScene(user));
                }
            });
        });
        Button rejectBtn = new Button("删除");
        rejectBtn.setOnAction(_ -> {
            //删除原因
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("删除商品");
            alert.setHeaderText("删除商品");
            alert.setContentText("请输入删除原因：");
            TextField reasonField = new TextField();
            alert.getDialogPane().setContent(reasonField);
            alert.showAndWait().ifPresent(result -> {
                if (result == ButtonType.OK) {
                    AuditManager.rejectAudit(audit.getId(), reasonField.getText(), user);
                    stage.setScene(createAdminScene(user));
                }
            });
        });

        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().addAll(approveBtn, rejectBtn);
        card.getChildren().addAll(nameLabel, descriptionLabel, categoryLabel, conditionLabel, priceLabel, sellerLabel, separator, buttonBox);
        return card;
    }

    //用户管理界面
    private Scene createUserControlScene(User user) {
        BorderPane root = new BorderPane();
        // 顶部区域(标题)
        HBox topBox = new HBox(10);
        topBox.setAlignment(Pos.CENTER);
        topBox.getChildren().add(new Label(user.getUsername()+"的管理员页面"));
        root.setTop(topBox);

        // 中间区域(用户列表)
        HBox middleBox = new HBox(10);
        middleBox.setAlignment(Pos.CENTER);
        middleBox.getChildren().add(new Label("用户列表"));
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        FlowPane usersContainer = new FlowPane(10, 10);
        usersContainer.setHgap(15);
        usersContainer.setVgap(15);
        usersContainer.setAlignment(Pos.CENTER);
        for (User author : UserManager.loadAllUsers()){
            VBox card = createUserCard(author, user);
            usersContainer.getChildren().add(card);
        }
        scrollPane.setContent(usersContainer);
        VBox usersBox = new VBox(10);
        usersBox.getChildren().addAll(middleBox, scrollPane);
        root.setCenter(usersBox);

        // 右边区域(功能选择)
        VBox rightBox = new VBox(10);
        rightBox.setAlignment(Pos.CENTER);

        Button auditBtn = new Button("退款审核");
        auditBtn.setOnAction(_ -> stage.setScene(createAuditControlScene(user)));

        Button GoodControlBtn = new Button("商品审核");
        GoodControlBtn.setOnAction(_ -> stage.setScene(createAdminScene(user)));

        Button statisticsBtn = new Button("数据统计");
        statisticsBtn.setOnAction(_ -> stage.setScene(createStatisticsScene(user)));
        rightBox.getChildren().addAll(auditBtn, GoodControlBtn, statisticsBtn);
        root.setRight(rightBox);

        // 底部区域(返回与声明)
        HBox bottomBox = new HBox(10);
        bottomBox.setAlignment(Pos.CENTER);
        Button backBtn = new Button("返回");
        backBtn.setOnAction(_ -> stage.setScene(createHomeScene()));
        bottomBox.getChildren().addAll(backBtn, new Label("二手交易平台管理员，主张公正，公开，公平！"));
        root.setBottom(bottomBox);

        return new Scene(root, 900, 700);
    }

    //用户管理员审核卡片
    private VBox createUserCard(User author, User admin) {
        VBox card = new VBox(10);
        card.setPrefWidth(220);
        Label nameLabel = new Label("用户名：" + author.getUsername());
        Label passwordLabel = new Label("密码：" + author.getPassword());
        Separator separator = new Separator();
        if(author.getStatus().equals("自由")){
            Button deleteBtn = new Button("封号");
            deleteBtn.setOnAction(_ -> {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("封号");
                alert.setHeaderText("封号");
                alert.setContentText("确定要封号吗？");
                alert.showAndWait().ifPresent(result -> {
                    if (result == ButtonType.OK) {
                        // 修改用户状态为封号
                        author.setStatus("封号");
                        UserManager.updateUser(author);

                        Alert success = new Alert(Alert.AlertType.INFORMATION);
                        success.setTitle("成功");
                        success.setHeaderText("封号成功！");
                        success.setContentText("用户 " + author.getUsername() + " 已被封号");
                        success.showAndWait();

                        // 刷新用户管理界面
                        stage.setScene(createUserControlScene(admin));
                    }
                });
            });
            card.getChildren().addAll(nameLabel, passwordLabel, separator, deleteBtn);
        } else if (author.getStatus().equals("封号")) {
            Button unblockBtn = new Button("解封");
            unblockBtn.setOnAction(_ -> {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("解封");
                alert.setHeaderText("解封");
                alert.setContentText("确定要解封吗？");
                alert.showAndWait().ifPresent(result -> {
                    if (result == ButtonType.OK) {
                        // 修改用户状态为自由
                        author.setStatus("自由");
                        UserManager.updateUser(author);

                        Alert success = new Alert(Alert.AlertType.INFORMATION);
                        success.setTitle("成功");
                        success.setHeaderText("解封成功！");
                        success.setContentText("用户 " + author.getUsername() + " 已被解封");
                        success.showAndWait();

                        stage.setScene(createUserControlScene(admin));
                    }
                });
            });
            card.getChildren().addAll(nameLabel, passwordLabel, separator, unblockBtn);
        }

        return card;
    }

    //数据统计界面
    private Scene createStatisticsScene(User user) {
        BorderPane root = new BorderPane();
        // 顶部区域(标题)
        HBox topBox = new HBox(10);
        topBox.setAlignment(Pos.CENTER);
        topBox.getChildren().add(new Label(user.getUsername()+"的管理员页面"));
        root.setTop(topBox);

        // 中间区域
        VBox stasBox = new VBox(10);
        stasBox.setAlignment(Pos.CENTER);

        HBox middleBox = new HBox(10);
        middleBox.setAlignment(Pos.CENTER);
        middleBox.getChildren().add(new Label("数据统计"));

        HBox statisticsBox = new HBox(10);
        statisticsBox.setAlignment(Pos.CENTER);
        VBox goodsBox = new VBox(10);
        goodsBox.getChildren().add(new Label("商品总数量：" + GoodManager.loadAllGoods().size()));
        VBox usersBox = new VBox(10);
        usersBox.getChildren().add(new Label("用户总数量：" + UserManager.loadAllUsers().size()));
        VBox soldGoodsBox = new VBox(10);
        soldGoodsBox.getChildren().add(new Label("今日成交量：" + GoodManager.loadAllSoldGoods().size()));
        statisticsBox.getChildren().addAll(goodsBox, usersBox, soldGoodsBox);

        stasBox.getChildren().addAll(middleBox, statisticsBox);
        root.setCenter(stasBox);

        // 右边区域(功能选择)
        VBox rightBox = new VBox(10);
        rightBox.setAlignment(Pos.CENTER);

        Button auditBtn = new Button("退款审核");
        auditBtn.setOnAction(_ -> stage.setScene(createAuditControlScene(user)));

        Button GoodControlBtn = new Button("商品审核");
        GoodControlBtn.setOnAction(_ -> stage.setScene(createAdminScene(user)));

        Button userManagementBtn = new Button("用户管理");
        userManagementBtn.setOnAction(_ -> stage.setScene(createUserControlScene(user)));
        rightBox.getChildren().addAll(auditBtn, GoodControlBtn, userManagementBtn);
        root.setRight(rightBox);

        // 底部区域(返回与声明)
        HBox bottomBox = new HBox(10);
        bottomBox.setAlignment(Pos.CENTER);
        Button backBtn = new Button("返回");
        backBtn.setOnAction(_ -> stage.setScene(createHomeScene()));
        bottomBox.getChildren().addAll(backBtn, new Label("二手交易平台管理员，主张公正，公开，公平！"));
        root.setBottom(bottomBox);

        return new Scene(root, 900, 700);
    }

    //退款审核界面
    private Scene createAuditControlScene(User user) {
        BorderPane root = new BorderPane();
        // 顶部区域(标题)
        HBox topBox = new HBox(10);
        topBox.setAlignment(Pos.CENTER);
        topBox.getChildren().add(new Label(user.getUsername()+"的管理员页面"));
        root.setTop(topBox);

        //中间区域(商品审核)
        HBox middleBox = new HBox(10);
        middleBox.setAlignment(Pos.CENTER);
        middleBox.getChildren().add(new Label("退款审核"));

        // 创建退款审核容器(滚动网状布局)
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        FlowPane auditsContainer = new FlowPane(10, 10);
        auditsContainer.setHgap(15);
        auditsContainer.setVgap(15);
        auditsContainer.setAlignment(Pos.CENTER);
        for(Audit audit : AuditManager.loadAllRefundAudits()){
            //创建商品卡片
            if(!audit.getApproved().equals("退款成功")){
                VBox card = createRefundCardForAdmin(audit, user);
                auditsContainer.getChildren().add(card);
            }
        }
        scrollPane.setContent(auditsContainer);
        VBox auditsBox = new VBox(10);
        auditsBox.getChildren().addAll(middleBox, scrollPane);
        root.setCenter(auditsBox);

        //右边区域(功能选择)
        VBox rightBox = new VBox(10);
        rightBox.setAlignment(Pos.CENTER);

        Button goodBtn = new Button("商品审核");
        goodBtn.setOnAction(_ -> stage.setScene(createAdminScene(user)));

        Button userManagementBtn = new Button("用户管理");
        userManagementBtn.setOnAction(_ -> stage.setScene(createUserControlScene(user)));

        Button statisticsBtn = new Button("数据统计");
        statisticsBtn.setOnAction(_ -> stage.setScene(createStatisticsScene(user)));
        rightBox.getChildren().addAll(goodBtn, userManagementBtn, statisticsBtn);
        root.setRight(rightBox);

        //底部区域(返回与声明)
        HBox bottomBox = new HBox(10);
        bottomBox.setAlignment(Pos.CENTER);
        Button backBtn = new Button("返回");
        backBtn.setOnAction(_ -> stage.setScene(createHomeScene()));
        bottomBox.getChildren().addAll(backBtn, new Label("二手交易平台管理员，主张公正，公开，公平！"));
        root.setBottom(bottomBox);

        return new Scene(root, 900, 700);
    }

    //退款审核卡片
    private VBox createRefundCardForAdmin(Audit audit, User user) {
        VBox card = new VBox(10);
        card.setPrefWidth(220);

        //商品名称
        Label nameLabel = new Label(audit.getName());

        //商品描述
        Label descriptionLabel = new Label(audit.getDescription());

        //商品分类
        Label categoryLabel = new Label("分类: " + audit.getCategory());

        //商品新旧程度
        Label conditionLabel = new Label("新旧程度: " + generateStars(audit.getCondition()));

        //商品价格
        Label priceLabel = new Label(String.format("¥%.2f", audit.getPrice()));

        //卖家信息
        Label sellerLabel = new Label("卖家: " + audit.getSeller().getUsername());

        //分割线
        Separator separator = new Separator();

        //底部按钮/信息
        HBox buttonBox = new HBox(10);

        if(audit.getApproved().equals("正在退款")){
            Button approveBtn = new Button("通过");
            approveBtn.setOnAction(_ -> {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("通过审核");
                alert.setHeaderText("通过审核");
                alert.setContentText("确认通过吗？");
                alert.showAndWait().ifPresent(result -> {
                    if (result == ButtonType.OK) {
                        AuditManager.refundSuccess(audit.getId());
                        stage.setScene(createAuditControlScene(user));
                    }
                });
            });
            Button rejectBtn = new Button("否决");
            rejectBtn.setOnAction(_ -> {
                //删除原因
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("否决退款");
                alert.setHeaderText("否决退款");
                alert.setContentText("请输入否决原因：");
                TextField reasonField = new TextField();
                alert.getDialogPane().setContent(reasonField);
                alert.showAndWait().ifPresent(result -> {
                    if (result == ButtonType.OK) {
                        try {
                            AuditManager.refundFailed(audit.getId(), reasonField.getText(), user);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                        stage.setScene(createAuditControlScene(user));
                    }
                });
            });
            buttonBox.getChildren().addAll(approveBtn, rejectBtn);
        }else{
            buttonBox.getChildren().add(new Label(audit.getApproved()));
        }

        card.getChildren().addAll(nameLabel, descriptionLabel, categoryLabel, conditionLabel, priceLabel, sellerLabel, separator, buttonBox);
        return card;
    }
}