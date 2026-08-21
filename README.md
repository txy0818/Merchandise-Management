# 商品管理 MVP

基于商品管理实践题实现的本地可运行演示服务，覆盖商品发布与商品管理（L0）。

## 技术与存储

- Java 11 + Spring Boot 2.7
- 原生 HTML / CSS / JavaScript 管理端，无组件库
- 商品数据：`data/products.json`
- 商品类型及属性 Schema：`data/product-types.json`
- 图片文件：`data/uploads/`
- 不依赖数据库、Redis、对象存储或任何外部服务

## 启动

确保本机有 Java 11 与 Maven 后，在项目根目录执行：

```bash
mvn spring-boot:run
```

启动成功后访问：<http://localhost:8080>

也可以先打包再运行：

```bash
mvn package
java -jar target/merchandise-management-0.0.1-SNAPSHOT.jar
```

## 已实现功能

- 商品管理：按状态与标题检索、列表展示、编辑、上架/下架。
- 商品发布：标题、短标题、商品详情、价格、库存、主图、副图、发货方式、退货规则和商品状态。
- 上传校验：仅允许图片，单文件最大 2 MB；副图最多 5 张。
- 字段校验：标题必填且最多 60 字，短标题最多 120 字，详情最多 2000 字，价格和库存不可为负。
- 文件持久化：每次创建或更新均写入 `data/products.json`，重启服务后数据保留。
- 类型配置：在页面维护商品类型、属性字段及发货限制，写入 `data/product-types.json`。

## API 概览

| 方法 | 地址 | 用途 |
| --- | --- | --- |
| `GET` | `/api/products` | 获取列表，支持 `status`、`keyword` 参数 |
| `GET` | `/api/products/{id}` | 获取商品详情 |
| `POST` | `/api/products` | 发布商品 |
| `PUT` | `/api/products/{id}` | 编辑商品 |
| `PATCH` | `/api/products/{id}/status` | 更新状态 |
| `GET` | `/api/products/types` | 获取商品类型及属性 Schema |
| `POST` | `/api/products/types` | 新建商品类型及属性 Schema |
| `PUT` | `/api/products/types/{type}` | 编辑商品类型及属性 Schema |
| `DELETE` | `/api/products/types/{type}` | 删除未被商品使用的类型 |
| `POST` | `/api/uploads` | 上传图片，表单字段名为 `file` |

## 重置演示数据

停止服务后删除 `data/products.json` 和 `data/uploads/` 下的文件，再重新启动即可恢复为空商品数据。
删除 `data/product-types.json` 后重启，会从 jar 内置 JSON 模板恢复三种默认类型。

## L1：多业务商品类型

商品在保留标题、价格、库存、图文、售后等公共字段的基础上，使用以下扩展字段：

- `productType`：商品类型。
- `attributes`：类型专属属性，以键值对保存到同一条商品 JSON 中。

首次启动会将以下默认类型写入 `data/product-types.json`：

| 类型枚举值 | 展示名称 | 场景 | 必填专属字段 | 规则 |
| --- | --- | --- | --- | --- |
| `PHYSICAL` | 电商实物 | 可物流配送的实体商品 | 品牌、规格 | 动态属性按本地 Schema 校验 |
| `VIRTUAL_SERVICE` | 生服虚拟商品 | 团购券、预约及本地生活服务 | 服务门店、有效期、核销方式 | 动态属性按本地 Schema 校验 |
| `AD_MATERIAL` | 商业化素材 | 广告投放使用的图片或视频素材 | 投放目标、素材格式、落地页 URL、素材文件 URL | URL 必须以 `http://` 或 `https://` 开头 |

管理端的「类型配置」页面可以新增、编辑和删除类型及属性字段。配置保存到
`data/product-types.json`，发布页通过 `GET /api/products/types` 动态渲染专属字段；
新增业务类型不需要修改 Java 枚举、商品实体或发布页代码。发货方式、退货规则和商品状态
是所有商品共有字段，不挂在某个类型配置上。商品实例及用户填写的 `attributes` 仍保存于
`data/products.json`。类型枚举值按用户填写内容原样保存，不依赖 Java `ProductType` 枚举；
旧商品未设置类型时按 `PHYSICAL` 兼容处理。

属性字段支持单行文本、多行文本、数字、URL 和枚举。枚举字段在类型配置中通过 `options`
维护可选值，发布商品时展示为下拉框，提交值必须在 `options` 中。
