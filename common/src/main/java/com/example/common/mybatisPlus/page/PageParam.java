package com.example.common.mybatisPlus.page;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.utils.SqlUtil;
import com.example.common.core.utils.StringUtils;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description="分页查询参数类")
public class PageParam {

    @Schema(description = "当前页码",required = true,type = "integer")
    private int pageNum;

    @Schema(description = "每页显示记录数",required = true,type = "integer")
    private int pageSize;

    @Schema(description = "排序字段")
    private String orderByColumn;

    @Schema(description = "排序的方向",example = "asc,desc")
    private String isAsc;

    /**
     * 是否开启count查询优化
     */
    private boolean isOptimizeCountSql = true;

    /**
     * 当前记录起始索引 默认值
     */
    public static final int DEFAULT_PAGE_NUM = 1;

    /**
     * 每页显示记录数 默认值 默认查全部
     */
    public static final int DEFAULT_PAGE_SIZE = Integer.MAX_VALUE;

    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public String getOrderByColumn() {
        return orderByColumn;
    }

    public void setOrderByColumn(String orderByColumn) {
        this.orderByColumn = orderByColumn;
    }

    public String getIsAsc() {
        return isAsc;
    }

    public void setIsAsc(String isAsc) {
        this.isAsc = isAsc;
    }

    public boolean getIsOptimizeCountSql() {
        return isOptimizeCountSql;
    }

    public void setOptimizeCountSql(boolean optimizeCountSql) {
        isOptimizeCountSql = optimizeCountSql;
    }

    public <T> Page<T> build() {
        Integer pageNum = ObjectUtil.defaultIfNull(getPageNum(), DEFAULT_PAGE_NUM);
        Integer pageSize = ObjectUtil.defaultIfNull(getPageSize(), DEFAULT_PAGE_SIZE);
        if (pageNum <= 0) {
            pageNum = DEFAULT_PAGE_NUM;
        }
        if (pageSize <= 0) {
            pageSize = DEFAULT_PAGE_SIZE;
        }
        Page<T> page = new Page<>(pageNum, pageSize);
        OrderItem orderItem = buildOrderItem();
        if (ObjectUtil.isNotNull(orderItem)) {
            page.addOrder(orderItem);
        }
        page.setOptimizeCountSql(isOptimizeCountSql);
        return page;
    }

    private OrderItem buildOrderItem() {
        // 兼容前端排序类型
        if ("ascending".equalsIgnoreCase(isAsc)) {
            isAsc = "asc";
        } else if ("descending".equalsIgnoreCase(isAsc)) {
            isAsc = "desc";
        }
        if (StringUtils.isNotBlank(orderByColumn)) {
            String orderBy = SqlUtil.escapeOrderBySql(orderByColumn);
            orderBy = StringUtils.toUnderScoreCase(orderBy);
            if ("asc".equalsIgnoreCase(isAsc)) {
                return OrderItem.asc(orderBy);
            } else if ("desc".equalsIgnoreCase(isAsc)) {
                return OrderItem.desc(orderBy);
            }
        }
        return null;
    }
}
