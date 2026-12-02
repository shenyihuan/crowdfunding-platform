package com.example.crowdfunding.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页返回结果类
 *
 * @author crowdfunding contributors
 * @date 2025-10-10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    
    /**
     * 总记录数
     */
    private Long total;
    
    /**
     * 数据列表
     */
    private List<T> list;
    
    /**
     * 当前页码（可选）
     */
    private Integer page;
    
    /**
     * 每页数量（可选）
     */
    private Integer size;
    
    /**
     * 总页数（可选）
     */
    private Integer pages;
    
    /**
     * 构造方法（仅total和list）
     */
    public PageResult(Long total, List<T> list) {
        this.total = total;
        this.list = list;
    }
    
    /**
     * 计算总页数
     */
    public void calculatePages() {
        if (this.size != null && this.size > 0) {
            this.pages = (int) ((this.total + this.size - 1) / this.size);
        }
    }
    
}

