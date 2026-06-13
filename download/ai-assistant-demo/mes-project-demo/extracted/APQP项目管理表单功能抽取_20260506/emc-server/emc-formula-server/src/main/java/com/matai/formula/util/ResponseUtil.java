package com.matai.formula.util;

import com.matai.core.domain.Page;
import com.matai.core.domain.R;

import java.util.Objects;

/**
 * @author LuoTao
 * @date 2025/5/29
 */
public class ResponseUtil {

    private ResponseUtil() {

    }

    public static <T> R<T> success(T result) {
        if (Objects.isNull(result)) {
            return success();
        }
        if (result instanceof com.github.pagehelper.Page<?> page) {
            Page pageResult = new Page();
            pageResult.setTotal(page.getTotal());
            pageResult.setPageNum(page.getPageNum());
            pageResult.setPageSize(page.getPageSize());
            return R.ok(result, pageResult);
        }
        return R.ok(result);
    }

    public static <T> R<T> success() {
        return R.ok();
    }
}
