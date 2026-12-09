package com.elective.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * 一次性消息（Flash Message）工具。
 *
 * <p>Servlet 处理完用重定向（避免表单重复提交）去下一个页面时，
 * 消息没法直接放在 request 里，会丢。这里先存进 session，
 * 目标页面再取出来放进 request 并立刻从 session 删除 —— 这样消息只显示一次。</p>
 */
public final class Flash {

    private static final String KEY_ERROR = "flashError";
    private static final String KEY_MSG = "flashMsg";

    private Flash() {
    }

    /** 存一条成功/提示消息 */
    public static void message(HttpSession session, String text) {
        session.setAttribute(KEY_MSG, text);
    }

    /** 存一条错误消息 */
    public static void error(HttpSession session, String text) {
        session.setAttribute(KEY_ERROR, text);
    }

    /**
     * 取出消息并搬运到 request 的 error / msg 属性上，随后清空 session。
     * 页面上用 ${error} 和 ${msg} 显示。
     */
    public static void consume(HttpServletRequest request) {
        HttpSession session = request.getSession();
        Object err = session.getAttribute(KEY_ERROR);
        Object msg = session.getAttribute(KEY_MSG);
        if (err != null) {
            request.setAttribute("error", err);
            session.removeAttribute(KEY_ERROR);
        }
        if (msg != null) {
            request.setAttribute("msg", msg);
            session.removeAttribute(KEY_MSG);
        }
    }
}
