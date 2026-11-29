package com.macro.mall;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.common.exception.ApiException;
import com.macro.mall.mapper.PmsProductCategoryMapper;
import com.macro.mall.mapper.PmsProductMapper;
import com.macro.mall.service.impl.PmsProductCategoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * E5-01 分类删除限制 —— 修复后的行为测试。
 * <p>
 * 验证 delete 的前置校验：
 *   1. 有子分类 → 抛 ApiException，不调用 deleteByPrimaryKey
 *   2. 有商品   → 抛 ApiException，不调用 deleteByPrimaryKey
 *   3. 空分类   → 正常删除，调用 deleteByPrimaryKey
 */
public class PmsProductCategoryDeleteTest {

    @Mock
    private PmsProductCategoryMapper productCategoryMapper;
    @Mock
    private PmsProductMapper productMapper;

    @InjectMocks
    private PmsProductCategoryServiceImpl service;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void delete_whenHasChildren_rejects() {
        // 有子分类：countByExample 返回 >0
        when(productCategoryMapper.countByExample(any())).thenReturn(1L);

        assertThrows(ApiException.class, () -> service.delete(1L));

        // 未执行删除
        verify(productCategoryMapper, never()).deleteByPrimaryKey(any());
    }

    @Test
    public void delete_whenHasProducts_rejects() {
        // 无子分类，但有商品
        when(productCategoryMapper.countByExample(any())).thenReturn(0L);
        when(productMapper.countByExample(any())).thenReturn(1L);

        assertThrows(ApiException.class, () -> service.delete(1L));

        verify(productCategoryMapper, never()).deleteByPrimaryKey(any());
    }

    @Test
    public void delete_whenEmpty_deletes() {
        // 无子分类、无商品
        when(productCategoryMapper.countByExample(any())).thenReturn(0L);
        when(productMapper.countByExample(any())).thenReturn(0L);
        when(productCategoryMapper.deleteByPrimaryKey(1L)).thenReturn(1);

        int count = service.delete(1L);

        assertEquals(1, count);
        verify(productCategoryMapper).deleteByPrimaryKey(1L);
    }
}
