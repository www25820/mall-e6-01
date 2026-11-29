# E6-01 分类删除限制（规格驱动的需求变更）

学号 20244350112（姓名已做隐私化处理）

## 作品文件

| 文件 | 说明 |
|---|---|
| `E6-一页说明-20244350112.md` | 一页说明（讲清楚/有依据/验证过） |
| `E6-发言稿-20244350112.md` | 2 分钟录屏发言稿 |
| `PmsProductCategoryServiceImpl.java` | 改后产品代码（delete 加校验） |
| `PmsProductCategoryDeleteTest.java` | 单元测试（3 用例） |
| `PmsProductCategoryDeleteIntegrationTest.java` | 集成测试（真实 MySQL，2 用例） |
| `evidence/1_unit_test.log` | 单元测试输出（3 通过） |
| `evidence/2_integration_test.log` | 集成测试输出（2 通过） |
| `evidence/3_coverage.log` | 覆盖率生成日志 |
| `run_e6-01.bat` | 一键运行脚本 |

## 证据链接

- 单元测试：`evidence/1_unit_test.log`
- 集成测试：`evidence/2_integration_test.log`

## 实现摘要

在 `PmsProductCategoryServiceImpl.delete`（:106-120）增加前置校验：有子分类或有商品时抛 `ApiException` 拒绝删除；空分类正常删除。接口签名不变，走现有全局异常处理。详见一页说明。
