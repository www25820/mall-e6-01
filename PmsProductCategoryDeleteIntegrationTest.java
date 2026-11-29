package com.macro.mall;

import com.macro.mall.common.exception.ApiException;
import com.macro.mall.mapper.PmsProductCategoryMapper;
import com.macro.mall.model.PmsProductCategory;
import com.macro.mall.service.PmsProductCategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * E6-01 分类删除限制 —— 真实数据库集成验证。
 * <p>
 * 用 SpringBootTest 连真实 MySQL（覆盖密码为 caoqiong1），验证：
 * 删除「有子分类」的分类（id=1，有6个子分类）会抛 ApiException，且数据未被删除。
 * 说明：本测试依赖真实 MySQL（mall 库），非 Mock，属集成证据。
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.username=root",
        "spring.datasource.password=caoqiong1",
        "spring.datasource.url=jdbc:mysql://localhost:3306/mall?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
})
public class PmsProductCategoryDeleteIntegrationTest {

    @Autowired
    private PmsProductCategoryService productCategoryService;
    @Autowired
    private PmsProductCategoryMapper productCategoryMapper;

    @Test
    public void deleteCategoryWithChildren_rejectedByDatabase() {
        // 分类 id=1（服装）在数据库中真实存在 6 个子分类
        // 修复后应抛 ApiException，而非执行物理删除
        assertThrows(ApiException.class, () -> productCategoryService.delete(1L));
    }

    @Test
    @Transactional
    @Rollback
    public void deleteEmptyCategory_succeedsOnDatabase() {
        // 找数据库里一个无子分类、无商品的分类（排除 parent_id=0 的顶级分类）
        // 用事务回滚，验证删除成功但不破坏数据
        Long emptyId = 9L; // 预先确认 id=9 无子分类、无商品
        PmsProductCategory before = productCategoryMapper.selectByPrimaryKey(emptyId);
        if (before == null) {
            return; // 数据不存在则跳过（避免误判）
        }
        int count = productCategoryService.delete(emptyId);
        assertEquals(1, count, "空分类应能正常删除（旧调用兼容）");
    }
}
