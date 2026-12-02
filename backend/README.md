# 毕业季文创众筹平台 - 后端项目

## 项目说明

这是基于Spring Boot的毕业季文创众筹平台后端项目。

## 技术栈

- **Java**: 8
- **Spring Boot**: 2.7.15
- **MyBatis**: 2.2.2
- **MySQL**: 5.7/8.0
- **Druid**: 1.2.8（连接池）
- **Lombok**: 1.18.24
- **Hutool**: 5.8.11（工具类库）
- **JWT**: 0.9.1（认证）

## 项目结构

```
src/main/java/com/example/crowdfunding/
├── controller/          # 控制器层
├── service/             # 业务逻辑层
├── mapper/              # 数据访问层
├── entity/              # 实体类
├── dto/                 # 数据传输对象
├── vo/                  # 视图对象
├── common/              # 公共类
│   ├── Result.java      # 统一返回结果
│   ├── ResultCode.java  # 响应码枚举
│   └── PageResult.java  # 分页结果
├── utils/               # 工具类
│   ├── MD5Utils.java    # MD5加密
│   └── JwtUtils.java    # JWT工具
├── config/              # 配置类
│   └── CorsConfig.java  # 跨域配置
├── exception/           # 异常处理
│   ├── BusinessException.java        # 业务异常
│   └── GlobalExceptionHandler.java   # 全局异常处理器
└── CrowdfundingApplication.java      # 主启动类
```

## 配置说明

### 数据库配置（application.yml）

请根据实际情况修改数据库连接信息：

```yaml
spring:
  datasource:
    druid:
      url: jdbc:mysql://localhost:3306/crowdfunding_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
      username: root
      password: ${DB_PASSWORD:your_password_here}  # 通过环境变量设置
```

### JWT配置

```yaml
jwt:
  secret: <通过 JWT_SECRET 环境变量设置>  # 生产环境请使用更复杂的密钥
  expiration: 604800  # Token过期时间（7天）
```

## 使用步骤

### 1. 导入项目

在IntelliJ IDEA中：
- File -> Open -> 选择backend文件夹
- 等待Maven依赖下载完成

### 2. 初始化数据库

在MySQL中执行项目根目录下的 `数据库设计.sql` 脚本：

```bash
mysql -u root -p < ../数据库设计.sql
```

或使用MySQL Workbench打开SQL文件并执行。

### 3. 修改配置

修改 `src/main/resources/application.yml` 中的数据库连接信息。

### 4. 启动项目

运行主启动类 `CrowdfundingApplication`，看到以下输出表示启动成功：

```
========================================
毕业季文创众筹平台启动成功！
访问地址: http://localhost:8080/api
========================================
```

### 5. 测试接口

访问测试接口验证项目是否正常运行：

```
GET http://localhost:8080/api/test/hello
```

预期返回：

```json
{
  "code": 200,
  "message": "测试成功",
  "data": {
    "message": "毕业季文创众筹平台API运行正常！",
    "time": "2025-10-11 01:49:00",
    "version": "1.0.0"
  }
}
```

## Maven命令

```bash
# 清理编译
mvn clean compile

# 打包（跳过测试）
mvn clean package -DskipTests

# 运行
java -jar target/crowdfunding-0.0.1-SNAPSHOT.jar
```

## 开发规范

1. **Controller层**：接收请求、参数校验、调用Service
2. **Service层**：业务逻辑处理、事务管理
3. **Mapper层**：数据库操作

4. **统一返回格式**：
   ```java
   // 成功
   return Result.success(data);
   
   // 失败
   return Result.error("错误消息");
   
   // 业务异常
   throw new BusinessException(ResultCode.USER_NOT_FOUND);
   ```

5. **异常处理**：业务异常使用 `BusinessException`，由全局异常处理器统一处理

## API文档

详见项目根目录下的 `API接口文档.md`

## 注意事项

1. 开发环境密码使用MD5加密：`e10adc3949ba59abbe56e057f20f883e`（对应密码：123456）
2. 文件上传路径：`<项目目录>/uploads/`
3. 跨域已配置，前端可直接调用
4. 所有接口（除登录注册外）需要携带Token

## 作者

crowdfunding contributors - 示例学院

## 日期

2025年10月

