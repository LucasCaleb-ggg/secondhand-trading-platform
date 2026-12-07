# 二手交易平台（JavaFX 课程设计）

《Java 程序设计》课程设计作品。桌面端二手交易平台，JavaFX 做界面，数据用本地文本文件保存，不依赖数据库。

## 功能

- 注册与登录，区分普通用户和管理员
- 商品：发布、分类浏览、按关键字搜索、查看详情（新旧程度、描述、卖家）
- 购物车：加入、移除、批量结算购买
- 订单：我的订单、购买记录、申请退款；管理员审核退款
- 管理员：商品审核（通过 / 不通过）、下架商品、封号与解封

## 技术

- Java 21 + JavaFX 21.0.6
- Maven 构建，自带 mvnw
- 数据持久化：`data/*.txt`，每行一条记录，字段用 `|` 分隔

## 目录

```
src/main/java/edu/finalwork/platform/
  App.java            主界面与全部交互逻辑
  UserManager.java    用户注册、登录、封号
  GoodManager.java    商品发布、审核、下架、查询
  CartManager.java    购物车增删改查
  OrderManager.java   下单、订单查询、退款
  AuditManager.java   审核记录
data/                 演示数据
img.png               IntelliJ 里的项目结构截图
```

## 运行

```bash
mvn clean javafx:run
```

需要 JDK 21 或更高版本，第一次运行会自动下载 JavaFX 依赖。

也可以直接用 IntelliJ IDEA 打开项目，运行 `edu.finalwork.platform.App`。

## 说明

`data/` 下是演示数据，用户和密码都是虚构的，可以直接换成自己的测试数据。
