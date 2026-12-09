package com.elective.entity;

import java.io.Serializable;

/**
 * 选课操作的结果对象。
 * <p>用对象返回结果，比"返回 null 表示成功"更清晰，也方便在页面上直接取消息。</p>
 */
public class ChooseResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private final boolean success;
    private final String message;

    private ChooseResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public static ChooseResult ok(String message) {
        return new ChooseResult(true, message);
    }

    public static ChooseResult fail(String message) {
        return new ChooseResult(false, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return (success ? "[成功] " : "[失败] ") + message;
    }
}
