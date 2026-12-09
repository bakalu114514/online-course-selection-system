package com.elective.util;

import java.util.ArrayList;
import java.util.List;

/**
 * 上课时间编码工具。
 *
 * <p>按实训指导书 3.3 节的约定：course 表的 time_1 / time_2 是 char(2)，
 * 只存一个两位数，十位和个位取值都是 1~5：</p>
 * <ul>
 *   <li>十位：1~5 代表 星期一 ~ 星期五</li>
 *   <li>个位：1~5 代表 五个上课时段</li>
 * </ul>
 *
 * <p>例如 "31" 表示 星期三 第1大节（8:05~9:50）。</p>
 */
public final class TimeUtil {

    /** 星期中文名，下标 1~5 有效 */
    private static final String[] WEEK_NAMES = {"", "周一", "周二", "周三", "周四", "周五"};

    /** 五个上课时段 */
    private static final String[] PERIOD_NAMES = {
            "",
            "第1大节 8:05-9:50",
            "第2大节 10:15-12:00",
            "第3大节 13:35-15:20",
            "第4大节 15:45-17:30",
            "第5大节 18:30-20:45"
    };

    private TimeUtil() {
    }

    /**
     * 把两位编码翻译成中文描述。
     *
     * @param code 两位编码，如 "31"
     * @return 如 "周三 第1大节 8:05-9:50"；编码非法时原样返回
     */
    public static String decode(String code) {
        if (code == null || code.length() != 2) {
            return String.valueOf(code);
        }
        try {
            int day = code.charAt(0) - '0';
            int period = code.charAt(1) - '0';
            if (day < 1 || day > 5 || period < 1 || period > 5) {
                return code;
            }
            return WEEK_NAMES[day] + " " + PERIOD_NAMES[period];
        } catch (RuntimeException e) {
            return code;
        }
    }

    /**
     * 校验两位编码是否合法（十位、个位都在 1~5）。
     */
    public static boolean isValid(String code) {
        if (code == null || code.length() != 2) {
            return false;
        }
        int day = code.charAt(0) - '0';
        int period = code.charAt(1) - '0';
        return day >= 1 && day <= 5 && period >= 1 && period <= 5;
    }

    /**
     * 生成全部 25 种时间选项，供"添加课程"页面的下拉框使用。
     *
     * @return 每个元素是 {编码, 中文描述}，例如 {"31", "周三 第1大节 8:05-9:50"}
     */
    public static List<String[]> allOptions() {
        List<String[]> options = new ArrayList<String[]>();
        for (int day = 1; day <= 5; day++) {
            for (int period = 1; period <= 5; period++) {
                String code = "" + day + period;
                options.add(new String[]{code, decode(code)});
            }
        }
        return options;
    }
}
