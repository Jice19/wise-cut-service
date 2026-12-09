package com.jiangjiajun.wisecut.exception;

public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        /*
        40001项目名已存在
        40002项目不存在
        40003无权操作
        40004项目名不能为空
        */
        return code;
    }
}
