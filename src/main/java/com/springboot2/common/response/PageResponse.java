package com.springboot2.common.response;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * @description 分页返回参数对象
 * @author hhuabin
 * @date 2026-12-14 10:41
 * @param <T> 列表数据类型
 */
@Getter
@Setter
public class PageResponse<T> {

    /** 数据列表，空列表而非 null，避免调用方 NPE */
    private List<T> records = Collections.emptyList();

    /** 总记录数，无数据时为 0 */
    private Long total = 0L;

    /** 当前页码，从 1 开始 */
    private Long pageNum = 1L;

    /** 每页显示条数 */
    private Long pageSize = 10L;

    /** 是否存在下一页 */
    private boolean hasNextPage = false;

    public PageResponse() {
    }

    public PageResponse(List<T> records, long total, long pageNum, long pageSize) {
        this.records = records == null ? Collections.emptyList() : records;
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.hasNextPage = pageNum * pageSize < total;
    }

    /**
     * 转换列表元素类型，分页信息保持不变。
     *
     * @param mapper T -> R 元素转换函数
     * @param <R>    目标元素类型
     * @return 转换后的分页对象
     */
    public <R> PageResponse<R> map(Function<? super T, ? extends R> mapper) {
        List<R> mapped = new ArrayList<>(records.size());
        for (T record : records) {
            mapped.add(mapper.apply(record));
        }
        return new PageResponse<>(mapped, total, pageNum, pageSize);
    }

}
