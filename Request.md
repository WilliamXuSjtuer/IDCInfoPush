# IDC信息管理系统 - 详细需求规格说明书

## 一、项目概述

### 1.1 架构设计
- **核心架构**：分层细化的 MVC 架构（后端）+ 前后端分离
- **前端**：Vue3 + ElementPlus
- **核心框架**：Spring Boot 3 + Spring MVC
- **数据访问**：MyBatis-Plus + MySQL
- **网关**：Spring Cloud Gateway（处理跨域、鉴权）
- **工具**：Redis、Lombok

### 1.2 需求背景
1. 客户需要一个统一的平台，来管理和维护自己的IDC信息。
2. 客户需要一个自动化的系统，来更新和维护自己的IDC信息。
3. 客户需要一个可视化的界面，来查询和管理自己的IDC信息。

---

## 二、模块详细设计

### 模块一：用户管理模块

#### 1.1 功能需求
- 用户注册、登录、登出
- 用户信息管理（查看、修改个人信息）
- 权限管理（角色、菜单权限）
- 部门管理

#### 1.2 实现方案

##### 1.2.1 后端实现
| 功能点 | 技术方案 | 涉及文件 |
|--------|----------|----------|
| 用户认证 | JWT Token + Spring Security | `idc-common/security/`, `idc-system/config/SecurityConfig.java` |
| 密码加密 | BCrypt加密算法 | `idc-system/config/UserDetailsServiceImpl.java` |
| 权限控制 | RBAC模型（用户-角色-菜单） | `SysUser`, `SysRole`, `SysMenu`, `SysUserRole`, `SysRoleMenu` |
| 登录状态 | Redis存储Token | `idc-common/utils/RedisUtils.java`, `JwtUtils.java` |

##### 1.2.2 前端实现
| 功能点 | 技术方案 | 涉及文件 |
|--------|----------|----------|
| 登录页面 | Vue3 + ElementPlus表单 | `idc-admin-ui/views/login/index.vue` |
| 路由守卫 | Vue Router导航守卫 | `idc-admin-ui/router/index.js` |
| 状态管理 | Pinia存储用户信息 | `idc-admin-ui/stores/user.js` |
| 请求拦截 | Axios请求拦截器添加Token | `idc-admin-ui/utils/request.js` |

##### 1.2.3 API设计
```
POST /api/auth/register    - 用户注册
POST /api/auth/login       - 用户登录
POST /api/auth/logout      - 用户登出
GET  /api/auth/info        - 获取当前用户信息
PUT  /api/auth/info        - 更新用户信息
PUT  /api/auth/password    - 修改密码

GET  /api/system/user/list     - 用户列表（分页）
POST /api/system/user          - 新增用户
PUT  /api/system/user          - 修改用户
DELETE /api/system/user/{id}   - 删除用户

GET  /api/system/role/list     - 角色列表
GET  /api/system/menu/list     - 菜单列表
GET  /api/system/dept/list     - 部门列表
```

#### 1.3 测试方案

##### 1.3.1 单元测试
```java
@SpringBootTest
class UserServiceTest {
    @Test
    void testRegister() {
        // 测试用户注册
        // 验证：用户数据正确插入、密码已加密
    }
    
    @Test
    void testLogin() {
        // 测试用户登录
        // 验证：返回有效Token、Redis存储正确
    }
    
    @Test
    void testLoginWithWrongPassword() {
        // 测试错误密码登录
        // 验证：抛出认证异常
    }
    
    @Test
    void testPermissionCheck() {
        // 测试权限校验
        // 验证：无权限用户访问受限资源被拒绝
    }
}
```

##### 1.3.2 集成测试
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthControllerIntegrationTest {
    @Test
    void testFullAuthFlow() {
        // 完整认证流程测试
        // 1. 注册新用户
        // 2. 登录获取Token
        // 3. 使用Token访问受保护资源
        // 4. 登出
    }
}
```

##### 1.3.3 前端测试
```javascript
describe('Login Component', () => {
    it('should submit login form', async () => {
        // 测试登录表单提交
    });
    
    it('should show error on invalid credentials', async () => {
        // 测试错误凭证提示
    });
});
```

---

### 模块二：IDC信息管理模块

#### 2.1 功能需求
- IDC信息的增删改查
- IDC信息批量导入/导出
- IDC信息详情查看
- IDC信息分页查询

#### 2.2 实现方案

##### 2.2.1 后端实现
| 功能点 | 技术方案 | 涉及文件 |
|--------|----------|----------|
| 数据操作 | MyBatis-Plus CRUD | `IdcInfoMapper.java`, `IdcInfoServiceImpl.java` |
| 分页查询 | MyBatis-Plus分页插件 | `idc-common/config/MybatisPlusConfig.java` |
| 数据校验 | JSR-303 Validation | `IdcInfo.java` 实体注解 |
| 批量导入 | EasyExcel解析 | 新增 `IdcImportService.java` |
| 批量导出 | EasyExcel导出 | 新增 `IdcExportService.java` |

##### 2.2.2 前端实现
| 功能点 | 技术方案 | 涉及文件 |
|--------|----------|----------|
| 列表页面 | ElementPlus Table | `idc-admin-ui/views/idc/list.vue` |
| 编辑页面 | ElementPlus Form | `idc-admin-ui/views/idc/edit.vue` |
| 文件上传 | ElementPlus Upload | 新增导入组件 |
| 数据导出 | Blob下载 | 新增导出功能 |

##### 2.2.3 API设计
```
GET    /api/idc/list           - IDC列表（分页）
GET    /api/idc/{id}           - IDC详情
POST   /api/idc                - 新增IDC
PUT    /api/idc                - 修改IDC
DELETE /api/idc/{id}           - 删除IDC
POST   /api/idc/import         - 批量导入
GET    /api/idc/export         - 批量导出
POST   /api/idc/batch-delete   - 批量删除
```

#### 2.3 测试方案

##### 2.3.1 单元测试
```java
@SpringBootTest
class IdcInfoServiceTest {
    @Test
    void testCreateIdc() {
        // 测试创建IDC信息
        // 验证：数据正确保存、字段校验通过
    }
    
    @Test
    void testUpdateIdc() {
        // 测试更新IDC信息
        // 验证：更新时间自动更新、数据正确修改
    }
    
    @Test
    void testDeleteIdc() {
        // 测试逻辑删除
        // 验证：deleted字段置为1
    }
    
    @Test
    void testPageQuery() {
        // 测试分页查询
        // 验证：返回正确的分页数据
    }
    
    @Test
    void testImportExcel() {
        // 测试Excel导入
        // 验证：数据正确解析并保存
    }
}
```

##### 2.3.2 性能测试
```java
@SpringBootTest
class IdcInfoPerformanceTest {
    @Test
    void testBatchInsert() {
        // 测试批量插入1000条数据性能
        // 预期：执行时间 < 5秒
    }
    
    @Test
    void testComplexQuery() {
        // 测试复杂条件查询性能
        // 预期：响应时间 < 500ms
    }
}
```

---

### 模块三：IDC动态AI搜索模块

#### 3.1 功能需求
- 根据关键词自动搜索IDC信息
- 自动更新相关IDC信息
- 搜索结果智能排序

#### 3.2 实现方案

##### 3.2.1 后端实现
| 功能点 | 技术方案 | 涉及文件 |
|--------|----------|----------|
| Agent配置 | Spring AI / LangChain4j | 新增 `idc-agent` 模块 |
| 搜索引擎 | 集成搜索引擎（Elasticsearch可选） | 新增 `SearchService.java` |
| AI模型 | OpenAI API / 本地模型 | 配置文件配置 |
| 任务调度 | Spring Task / XXL-Job | 新增 `SearchTask.java` |

##### 3.2.2 Agent工作流程
```
1. 用户输入关键词
2. Agent解析关键词意图
3. 调用搜索引擎/数据库检索
4. AI分析搜索结果
5. 自动更新/创建IDC信息
6. 返回搜索结果给用户
```

##### 3.2.3 API设计
```
POST /api/agent/search           - AI搜索
GET  /api/agent/tasks            - 获取搜索任务列表
POST /api/agent/task             - 创建搜索任务
DELETE /api/agent/task/{id}      - 取消搜索任务
```

#### 3.3 测试方案

##### 3.3.1 单元测试
```java
@SpringBootTest
class AgentSearchServiceTest {
    @Test
    void testKeywordParsing() {
        // 测试关键词解析
        // 输入："北京的数据中心"
        // 验证：正确提取地点和类型
    }
    
    @Test
    void testSearchResultAnalysis() {
        // 测试搜索结果分析
        // 验证：正确提取IDC信息字段
    }
    
    @Test
    void testAutoUpdate() {
        // 测试自动更新
        // 验证：数据库正确更新
    }
}
```

##### 3.3.2 集成测试
```java
@SpringBootTest
class AgentIntegrationTest {
    @Test
    void testFullSearchFlow() {
        // 完整搜索流程测试
        // 1. 提交搜索任务
        // 2. 等待任务完成
        // 3. 验证结果正确
    }
}
```

---

### 模块四：IDC附件内容解析模块

#### 4.1 功能需求
- 支持解析txt、pdf、docx、PPT、Excel等格式文件
- 解析文件内容，提取IDC相关信息
- 支持将提取信息保存到数据库
- 支持图片提取和保存
- 支持解析网页链接内容

#### 4.2 实现方案

##### 4.2.1 后端实现
| 功能点 | 技术方案 | 涉及文件 |
|--------|----------|----------|
| 文件存储 | MinIO对象存储 | `idc-admin/pom.xml` 已引入 |
| TXT解析 | Java IO | 新增 `TxtParser.java` |
| PDF解析 | Apache PDFBox | 新增 `PdfParser.java` |
| Word解析 | Apache POI | 新增 `DocxParser.java` |
| Excel解析 | Apache POI | 新增 `ExcelParser.java` |
| PPT解析 | Apache POI | 新增 `PptParser.java` |
| 网页解析 | Jsoup | 新增 `WebParser.java` |
| 图片提取 | PDFBox内嵌图片提取 | 集成到PDF解析器 |

##### 4.2.2 解析器架构
```
FileParserFactory
    ├── TxtParser
    ├── PdfParser
    ├── DocxParser
    ├── ExcelParser
    ├── PptParser
    └── WebParser
```

##### 4.2.3 API设计
```
POST /api/attachment/upload       - 上传附件
POST /api/attachment/parse        - 解析附件
GET  /api/attachment/list/{idcId} - 获取IDC附件列表
DELETE /api/attachment/{id}       - 删除附件
POST /api/attachment/parse-url    - 解析网页URL
```

#### 4.3 测试方案

##### 4.3.1 单元测试
```java
@SpringBootTest
class FileParserTest {
    @Test
    void testTxtParsing() {
        // 测试TXT文件解析
        // 验证：正确提取文本内容
    }
    
    @Test
    void testPdfParsing() {
        // 测试PDF文件解析
        // 验证：正确提取文本和图片
    }
    
    @Test
    void testDocxParsing() {
        // 测试Word文档解析
        // 验证：正确提取文本和表格
    }
    
    @Test
    void testExcelParsing() {
        // 测试Excel解析
        // 验证：正确提取表格数据
    }
    
    @Test
    void testPptParsing() {
        // 测试PPT解析
        // 验证：正确提取幻灯片内容
    }
    
    @Test
    void testWebParsing() {
        // 测试网页解析
        // 验证：正确提取网页文本
    }
    
    @Test
    void testImageExtraction() {
        // 测试图片提取
        // 验证：正确提取并保存图片
    }
}
```

##### 4.3.2 边界测试
```java
@SpringBootTest
class FileParserBoundaryTest {
    @Test
    void testEmptyFile() {
        // 测试空文件
        // 验证：正确处理不报错
    }
    
    @Test
    void testLargeFile() {
        // 测试大文件（>50MB）
        // 验证：正确处理或合理提示
    }
    
    @Test
    void testCorruptedFile() {
        // 测试损坏文件
        // 验证：正确捕获异常
    }
    
    @Test
    void testUnsupportedFormat() {
        // 测试不支持的格式
        // 验证：返回明确错误信息
    }
}
```

---

### 模块五：数据库维护模块

#### 5.1 功能需求
- 可视化界面，支持手动修改更新数据库信息
- 多源内容比对，自动识别并更新数据库信息
- 备份和恢复功能
- 相似内容识别和合并
- 矛盾内容识别，推送给管理员处理

#### 5.2 实现方案

##### 5.2.1 后端实现
| 功能点 | 技术方案 | 涉及文件 |
|--------|----------|----------|
| 数据备份 | MySQL Dump / mysqldump命令 | 新增 `BackupService.java` |
| 数据恢复 | SQL文件执行 | 新增 `RestoreService.java` |
| 相似度计算 | 文本相似度算法（余弦相似度/编辑距离） | 新增 `SimilarityService.java` |
| 数据比对 | 自定义比对逻辑 | 新增 `CompareService.java` |
| 冲突检测 | 数据版本控制 | 新增 `ConflictService.java` |

##### 5.2.2 相似度算法
```java
public class SimilarityService {
    // 余弦相似度计算
    public double cosineSimilarity(String text1, String text2);
    
    // 编辑距离计算
    public int levenshteinDistance(String text1, String text2);
    
    // 综合相似度评分
    public double calculateSimilarity(IdcInfo info1, IdcInfo info2);
}
```

##### 5.2.3 API设计
```
POST /api/maintenance/backup              - 创建备份
GET  /api/maintenance/backups             - 备份列表
POST /api/maintenance/restore             - 恢复数据
POST /api/maintenance/compare             - 多源比对
POST /api/maintenance/merge               - 合并数据
GET  /api/maintenance/conflicts           - 冲突列表
POST /api/maintenance/conflict/{id}/resolve - 解决冲突
GET  /api/maintenance/similar             - 相似数据检测
```

#### 5.3 测试方案

##### 5.3.1 单元测试
```java
@SpringBootTest
class MaintenanceServiceTest {
    @Test
    void testBackup() {
        // 测试数据备份
        // 验证：备份文件正确生成
    }
    
    @Test
    void testRestore() {
        // 测试数据恢复
        // 验证：数据正确恢复
    }
    
    @Test
    void testSimilarityCalculation() {
        // 测试相似度计算
        // 验证：相似度分数合理
    }
    
    @Test
    void testDataMerge() {
        // 测试数据合并
        // 验证：合并后数据正确
    }
    
    @Test
    void testConflictDetection() {
        // 测试冲突检测
        // 验证：正确识别冲突数据
    }
}
```

##### 5.3.2 集成测试
```java
@SpringBootTest
class BackupRestoreIntegrationTest {
    @Test
    void testFullBackupRestoreCycle() {
        // 完整备份恢复流程测试
        // 1. 创建测试数据
        // 2. 执行备份
        // 3. 清空数据
        // 4. 执行恢复
        // 5. 验证数据一致性
    }
}
```

---

### 模块六：标签管理模块

#### 6.1 功能需求
- 可视化界面，支持手动添加、删除、修改标签
- Agent自动为IDC信息添加、删除标签
- 根据标签查询IDC信息
- 根据标签统计IDC信息数量

#### 6.2 实现方案

##### 6.2.1 后端实现
| 功能点 | 技术方案 | 涉及文件 |
|--------|----------|----------|
| 标签CRUD | MyBatis-Plus | `IdcTagMapper.java`, `IdcTagServiceImpl.java` |
| 标签关联 | 关联表操作 | `IdcInfoTagMapper.java` |
| 自动标签 | Agent集成 | 新增 `AutoTagService.java` |
| 统计查询 | SQL聚合查询 | 新增统计方法 |

##### 6.2.2 自动标签逻辑
```java
public class AutoTagService {
    // 根据IDC内容自动推荐标签
    public List<String> recommendTags(IdcInfo idcInfo);
    
    // 批量自动打标签
    public void autoTagAll();
}
```

##### 6.2.3 API设计
```
GET    /api/tag/list              - 标签列表
POST   /api/tag                   - 新增标签
PUT    /api/tag                   - 修改标签
DELETE /api/tag/{id}              - 删除标签
POST   /api/tag/bind              - 绑定标签到IDC
DELETE /api/tag/unbind            - 解绑标签
GET    /api/tag/statistics        - 标签统计
POST   /api/tag/auto-tag/{idcId}  - 自动打标签
```

#### 6.3 测试方案

##### 6.3.1 单元测试
```java
@SpringBootTest
class TagServiceTest {
    @Test
    void testCreateTag() {
        // 测试创建标签
        // 验证：标签正确保存
    }
    
    @Test
    void testBindTag() {
        // 测试绑定标签
        // 验证：关联关系正确建立
    }
    
    @Test
    void testQueryByTag() {
        // 测试按标签查询
        // 验证：返回正确的IDC列表
    }
    
    @Test
    void testTagStatistics() {
        // 测试标签统计
        // 验证：统计数据正确
    }
    
    @Test
    void testAutoTag() {
        // 测试自动打标签
        // 验证：标签推荐合理
    }
}
```

---

### 模块七：搜索功能模块

#### 7.1 功能需求
- 可视化界面，支持手动输入搜索关键词
- 根据IDC信息的名称、地址、联系人等字段搜索
- 根据标签进行搜索
- 多源内容搜索，自动合并结果

#### 7.2 实现方案

##### 7.2.1 后端实现
| 功能点 | 技术方案 | 涉及文件 |
|--------|----------|----------|
| 全文搜索 | MySQL LIKE / Elasticsearch | 新增 `SearchService.java` |
| 多条件搜索 | MyBatis-Plus动态条件 | 扩展 `IdcInfoMapper.java` |
| 标签搜索 | 关联查询 | 新增标签搜索方法 |
| 结果排序 | 相关度排序 | 新增排序逻辑 |

##### 7.2.2 搜索参数设计
```java
public class SearchRequest {
    private String keyword;        // 关键词
    private String province;       // 省份
    private String city;           // 城市
    private List<Long> tagIds;     // 标签ID列表
    private Integer minScore;      // 最低可靠性评分
    private String sortField;      // 排序字段
    private String sortOrder;      // 排序方向
}
```

##### 7.2.3 API设计
```
POST /api/search              - 综合搜索
GET  /api/search/suggest      - 搜索建议（自动补全）
GET  /api/search/hot          - 热门搜索词
```

#### 7.3 测试方案

##### 7.3.1 单元测试
```java
@SpringBootTest
class SearchServiceTest {
    @Test
    void testKeywordSearch() {
        // 测试关键词搜索
        // 验证：返回匹配结果
    }
    
    @Test
    void testMultiConditionSearch() {
        // 测试多条件搜索
        // 验证：条件正确组合
    }
    
    @Test
    void testTagSearch() {
        // 测试标签搜索
        // 验证：返回正确关联数据
    }
    
    @Test
    void testSearchSuggestion() {
        // 测试搜索建议
        // 验证：返回合理建议
    }
}
```

##### 7.3.2 性能测试
```java
@SpringBootTest
class SearchPerformanceTest {
    @Test
    void testSearchWithLargeData() {
        // 大数据量搜索测试
        // 预期：响应时间 < 1秒
    }
}
```

---

### 模块八：通知功能模块

#### 8.1 功能需求
- 用户注册后，收到相关IDC信息的通知
- 支持配置通知方式（邮箱、短信、微信等）
- 支持用户手动取消通知

#### 8.2 实现方案

##### 8.2.1 后端实现
| 功能点 | 技术方案 | 涉及文件 |
|--------|----------|----------|
| 邮件通知 | Spring Boot Mail | 已引入依赖 |
| 短信通知 | 阿里云SMS SDK | 新增 `SmsService.java` |
| 微信通知 | 企业微信/公众号API | 新增 `WechatService.java` |
| 通知模板 | 数据库存储 | 新增 `NotificationTemplate` 表 |
| 通知队列 | Redis消息队列 | 新增 `NotificationQueue` |

##### 8.2.2 通知流程
```
1. 系统检测到IDC信息更新
2. 查询订阅该IDC的用户
3. 获取用户通知配置
4. 组装通知内容
5. 发送到通知队列
6. 异步发送通知
7. 记录发送状态
```

##### 8.2.3 API设计
```
GET  /api/notification/list              - 通知列表
PUT  /api/notification/read/{id}         - 标记已读
POST /api/notification/config            - 配置通知方式
GET  /api/notification/config            - 获取通知配置
DELETE /api/notification/config/{id}     - 删除通知配置
POST /api/notification/subscribe/{idcId} - 订阅IDC通知
DELETE /api/notification/subscribe/{idcId} - 取消订阅
```

#### 8.3 测试方案

##### 8.3.1 单元测试
```java
@SpringBootTest
class NotificationServiceTest {
    @Test
    void testEmailNotification() {
        // 测试邮件发送
        // 验证：邮件正确发送
    }
    
    @Test
    void testNotificationConfig() {
        // 测试通知配置
        // 验证：配置正确保存
    }
    
    @Test
    void testSubscribe() {
        // 测试订阅功能
        // 验证：订阅关系正确建立
    }
}
```

##### 8.3.2 集成测试
```java
@SpringBootTest
class NotificationIntegrationTest {
    @Test
    void testFullNotificationFlow() {
        // 完整通知流程测试
        // 1. 用户订阅IDC
        // 2. IDC信息更新
        // 3. 验证通知发送
    }
}
```

---

### 模块九：信息可靠性打分模块

#### 9.1 功能需求
- 为每个IDC信息添加可靠性打分
- 根据用户反馈和系统自动判断更新打分
- 可视化展示可靠性打分
- 支持按可靠性打分排序
- 用户评论、点赞、收藏

#### 9.2 实现方案

##### 9.2.1 后端实现
| 功能点 | 技术方案 | 涉及文件 |
|--------|----------|----------|
| 评分计算 | 加权平均算法 | `ScoreService.java` ✅ |
| 用户反馈 | 点赞/收藏表 | `IdcUserFavorite.java` ✅ |
| 评论功能 | 评论表 | `IdcComment.java` ✅ |
| 评分历史 | 历史记录表 | `idc_score_history` ✅ |

##### 9.2.2 前端实现
| 功能点 | 技术方案 | 涉及文件 |
|--------|----------|----------|
| 评论组件 | Vue3 + ElementPlus | `components/CommentSection.vue` ✅ |
| 点赞收藏组件 | Vue3 + ElementPlus | `components/ActionButtons.vue` ✅ |
| 评分详情组件 | Vue3 + ElementPlus | `components/ScoreDetail.vue` ✅ |
| IDC详情页面 | Vue3 + ElementPlus | `views/idc/detail.vue` ✅ |
| API接口 | Axios | `api/comment.js`, `api/favorite.js`, `api/score.js` ✅ |

##### 9.2.3 评分算法
```java
public class ScoreService {
    // 综合评分计算
    // 基础分(50) + 信息完整度(0-20) + 用户反馈(0-20) + 时效性(0-10)
    public int calculateScore(IdcInfo idcInfo);
    
    // 信息完整度计算
    public int calculateCompleteness(IdcInfo idcInfo);
    
    // 用户反馈评分
    public int calculateFeedbackScore(Long idcId);
}
```

##### 9.2.4 API设计
```
GET  /api/score/{idcId}           - 获取评分详情
POST /api/score/feedback          - 提交评分反馈
GET  /api/comment/list/{idcId}    - 评论列表
POST /api/comment/{idcId}         - 发表评论
DELETE /api/comment/{id}          - 删除评论
POST /api/comment/like/{id}       - 评论点赞
GET  /api/favorite/check/{idcId}  - 检查收藏状态
POST /api/favorite/{idcId}        - 添加收藏/点赞
DELETE /api/favorite/{idcId}      - 取消收藏/点赞
GET  /api/favorite/list           - 我的收藏列表
GET  /api/favorite/count/{idcId}  - 获取收藏/点赞数量
```

#### 9.3 测试方案

##### 9.3.1 单元测试
```java
@SpringBootTest
class ScoreServiceTest {
    @Test
    void testScoreCalculation() {
        // 测试评分计算
        // 验证：评分在0-100范围内
    }
    
    @Test
    void testCompletenessCalculation() {
        // 测试完整度计算
        // 验证：字段越多分数越高
    }
    
    @Test
    void testFeedbackScore() {
        // 测试用户反馈评分
        // 验证：点赞越多分数越高
    }
}
```

---

### 模块十：系统监控模块

#### 10.1 功能需求
- 可视化监控系统运行状态（CPU、内存、磁盘、网络等）
- 配置告警阈值
- 超过阈值自动发送告警通知

#### 10.2 实现方案

##### 10.2.1 后端实现
| 功能点 | 技术方案 | 涉及文件 |
|--------|----------|----------|
| 系统指标 | OSHI库 / Spring Actuator | 新增依赖 |
| 指标采集 | 定时任务 | 新增 `MonitorTask.java` |
| 数据存储 | 监控日志表 | `sys_monitor_log` |
| 告警判断 | 阈值比对 | 新增 `AlertService.java` |
| 告警通知 | 集成通知模块 | 复用通知服务 |

##### 10.2.2 监控指标
```java
public class SystemMetrics {
    private double cpuUsage;        // CPU使用率
    private double memoryUsage;     // 内存使用率
    private double diskUsage;       // 磁盘使用率
    private long networkIn;         // 网络入流量
    private long networkOut;        // 网络出流量
    private int threadCount;        // 线程数
    private long jvmMemoryUsed;     // JVM内存使用
}
```

##### 10.2.3 API设计
```
GET /api/monitor/current      - 当前系统状态
GET /api/monitor/history      - 历史监控数据
GET /api/monitor/alert/config - 告警配置
POST /api/monitor/alert/config - 设置告警配置
GET /api/monitor/alert/list   - 告警记录
```

#### 10.3 测试方案

##### 10.3.1 单元测试
```java
@SpringBootTest
class MonitorServiceTest {
    @Test
    void testCollectMetrics() {
        // 测试指标采集
        // 验证：指标数据合理
    }
    
    @Test
    void testAlertTrigger() {
        // 测试告警触发
        // 验证：超过阈值触发告警
    }
    
    @Test
    void testAlertNotification() {
        // 测试告警通知
        // 验证：通知正确发送
    }
}
```

---

### 模块十一：文档管理模块

#### 11.1 功能需求
- API文档管理
- 用户手册管理
- 文档在线预览（支持Markdown渲染）
- 文档分类管理（用户手册/API文档/其他）

#### 11.2 实现方案

##### 11.2.1 后端实现
| 功能点 | 技术方案 | 涉及文件 |
|--------|----------|----------|
| API文档 | Swagger/OpenAPI 3 | `SwaggerConfig.java` |
| 用户手册 | 数据库存储+前端渲染 | `SysDocument.java`, `DocumentController.java` |
| 文档存储 | MySQL数据库 | `sys_document` 表 |

##### 11.2.2 API设计
```
GET    /api/system/document/list       - 文档列表
GET    /api/system/document/{id}      - 文档详情
POST   /api/system/document            - 新增文档
PUT    /api/system/document            - 修改文档
DELETE /api/system/document/{ids}      - 删除文档
GET    /api/system/document/manual     - 用户手册列表
GET    /api/system/document/api-doc    - API文档列表
```

##### 11.2.3 数据库表结构
```sql
CREATE TABLE `sys_document` (
    `id` BIGINT NOT NULL COMMENT '文档ID',
    `doc_title` VARCHAR(200) NOT NULL COMMENT '文档标题',
    `doc_type` VARCHAR(50) NOT NULL COMMENT '文档类型',
    `doc_content` LONGTEXT COMMENT '文档内容',
    `file_path` VARCHAR(500) DEFAULT NULL COMMENT '文件路径',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_doc_type` (`doc_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档管理表';
```

#### 11.3 测试方案

##### 11.3.1 测试要点
- API文档正确生成 ✅
- 文档CRUD操作测试 ✅
- 文档分类查询测试 ✅
- Markdown渲染测试 ✅

---

## 三、数据库设计补充

### 3.1 新增表结构

#### 评分历史表
```sql
CREATE TABLE `idc_score_history` (
    `id` BIGINT NOT NULL COMMENT '记录ID',
    `idc_id` BIGINT NOT NULL COMMENT 'IDC ID',
    `score` INT NOT NULL COMMENT '评分',
    `score_type` TINYINT DEFAULT 1 COMMENT '评分类型（1系统计算 2用户反馈）',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_idc_id` (`idc_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评分历史表';
```

#### 数据备份记录表
```sql
CREATE TABLE `sys_backup_record` (
    `id` BIGINT NOT NULL COMMENT '备份ID',
    `file_name` VARCHAR(200) NOT NULL COMMENT '备份文件名',
    `file_path` VARCHAR(500) NOT NULL COMMENT '备份文件路径',
    `file_size` BIGINT DEFAULT NULL COMMENT '文件大小',
    `backup_type` TINYINT DEFAULT 1 COMMENT '备份类型（1全量 2增量）',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0进行中 1成功 2失败）',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据备份记录表';
```

#### 数据冲突表
```sql
CREATE TABLE `idc_data_conflict` (
    `id` BIGINT NOT NULL COMMENT '冲突ID',
    `idc_id` BIGINT NOT NULL COMMENT 'IDC ID',
    `conflict_type` VARCHAR(50) NOT NULL COMMENT '冲突类型',
    `source_data` TEXT COMMENT '源数据',
    `conflict_data` TEXT COMMENT '冲突数据',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0待处理 1已解决 2已忽略）',
    `resolve_by` BIGINT DEFAULT NULL COMMENT '解决人',
    `resolve_time` DATETIME DEFAULT NULL COMMENT '解决时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_idc_id` (`idc_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据冲突表';
```

#### 告警配置表
```sql
CREATE TABLE `sys_alert_config` (
    `id` BIGINT NOT NULL COMMENT '配置ID',
    `metric_type` VARCHAR(50) NOT NULL COMMENT '指标类型（cpu/memory/disk/network）',
    `threshold` DECIMAL(5, 2) NOT NULL COMMENT '阈值',
    `alert_level` TINYINT DEFAULT 1 COMMENT '告警级别（1警告 2严重 3紧急）',
    `enabled` TINYINT DEFAULT 1 COMMENT '是否启用',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='告警配置表';
```

#### 告警记录表
```sql
CREATE TABLE `sys_alert_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '告警ID',
    `config_id` BIGINT DEFAULT NULL COMMENT '配置ID',
    `metric_type` VARCHAR(50) NOT NULL COMMENT '指标类型',
    `metric_value` DECIMAL(10, 2) DEFAULT NULL COMMENT '指标值',
    `threshold` DECIMAL(5, 2) DEFAULT NULL COMMENT '阈值',
    `alert_level` TINYINT DEFAULT 1 COMMENT '告警级别',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0未处理 1已处理）',
    `handle_by` BIGINT DEFAULT NULL COMMENT '处理人',
    `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='告警记录表';
```

---

## 四、部署方案

### 4.1 本地开发环境
| 组件 | 版本 | 说明 |
|------|------|------|
| JDK | 17+ | Java运行环境 |
| Node.js | 18+ | 前端构建环境 |
| MySQL | 8.0+ | 数据库 |
| Redis | 7.0+ | 缓存 |
| Maven | 3.8+ | 项目构建 |

### 4.2 生产环境（阿里云）
| 组件 | 推荐配置 | 说明 |
|------|----------|------|
| ECS | 4核8G | 应用服务器 |
| RDS MySQL | 2核4G | 数据库服务 |
| Redis | 1G | 缓存服务 |
| OSS | - | 文件存储 |
| Nginx | - | 反向代理 |

### 4.3 Docker部署（可选）
```yaml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: idc_info
    ports:
      - "3306:3306"
    volumes:
      - ./mysql-data:/var/lib/mysql
      - ./sql/init.sql:/docker-entrypoint-initdb.d/init.sql

  redis:
    image: redis:7.0
    ports:
      - "6379:6379"

  idc-admin:
    build: ./idc-admin
    ports:
      - "8080:8080"
    depends_on:
      - mysql
      - redis

  idc-gateway:
    build: ./idc-gateway
    ports:
      - "9000:9000"
    depends_on:
      - idc-admin

  idc-admin-ui:
    build: ./idc-admin-ui
    ports:
      - "80:80"
    depends_on:
      - idc-gateway
```

---

## 五、测试策略总结

### 5.1 测试层次
| 测试类型 | 覆盖范围 | 工具 |
|----------|----------|------|
| 单元测试 | Service层方法 | JUnit5 + Mockito |
| 集成测试 | 模块间交互 | SpringBootTest |
| API测试 | 接口正确性 | Postman / RestAssured |
| 前端测试 | 组件功能 | Vitest + Vue Test Utils |
| E2E测试 | 完整流程 | Cypress / Playwright |
| 性能测试 | 响应时间、并发 | JMeter |

### 5.2 测试覆盖率目标
- 单元测试覆盖率：≥ 80%
- 核心业务逻辑覆盖率：≥ 90%
- API接口覆盖率：100%

### 5.3 持续集成
```yaml
# .github/workflows/test.yml
name: Test
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
      - name: Run tests
        run: mvn test
      - name: Generate coverage report
        run: mvn jacoco:report
```

---

## 六、其他要求

### 6.1 前端扩展性
- 主要在网页端展示和操作
- 保留扩展性，后续可接入移动端
- API设计遵循RESTful规范，便于多端调用

### 6.2 安全要求
- 所有API接口需要认证（除登录注册）
- 敏感数据加密存储
- SQL注入防护
- XSS攻击防护
- CSRF防护

### 6.3 性能要求
- 页面加载时间 < 3秒
- API响应时间 < 500ms
- 支持并发用户数 ≥ 100

---

## 七、项目进度规划

| 阶段 | 模块 | 预计工作量 |
|------|------|------------|
| 第一阶段 | 用户管理、IDC信息管理 | 核心基础 |
| 第二阶段 | 标签管理、搜索功能 | 基础功能 |
| 第三阶段 | 附件解析、通知功能 | 扩展功能 |
| 第四阶段 | AI搜索、数据库维护 | 高级功能 |
| 第五阶段 | 可靠性打分、系统监控 | 辅助功能 |
| 第六阶段 | 文档管理、测试优化 | 收尾工作 |
