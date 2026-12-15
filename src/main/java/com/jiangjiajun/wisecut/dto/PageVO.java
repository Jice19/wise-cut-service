package com.jiangjiajun.wisecut.dto;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;
import java.util.function.Function;

public record PageVO<T>(
        List<T> list,
        long total,
        long page,
        long size,
        long pages
) {

    public static <E, T> PageVO<T> from(IPage<E> source, Function<E, T> converter) {
        // 返回 new PageVO<>(...)，五个参数：
        return new PageVO<>(
                source.getRecords().stream().map(converter).toList(),
                source.getTotal(),
                source.getCurrent(),
                source.getSize(),
                source.getPages()
        );
        //   list  → source.getRecords().stream().map(converter).toList()
        //   total → source.getTotal()
        //   page  → source.getCurrent()
        //   size  → source.getSize()
        //   pages → source.getPages()
    }
}
