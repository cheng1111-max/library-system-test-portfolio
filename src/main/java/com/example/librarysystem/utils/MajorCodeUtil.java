package com.example.librarysystem.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 读者学号（12位纯数字）规则工具
 * 分段结构： YYYY(注册年份4位) + CC(学院编号2位) + PP(专业编号2位) + KK(班级号2位) + NN(班内序号2位)
 * 班级前缀：前 8 位 = YYYY+CC+PP+KK 用于判断同班同学
 */
public class MajorCodeUtil {

    // 每班人数上限
    public static final int CLASS_CAPACITY = 20;

    // 未知/未分类
    public static final String UNKNOWN_CODE = "00";

    // 学院名 -> 2位学院编号
    private static final Map<String, String> COLLEGE_CODE_MAP = new HashMap<>();

    // "学院名,专业名" -> "2位专业编号"
    private static final Map<String, String> COLLEGE_MAJOR_CODE_MAP = new HashMap<>();

    // 专业名 -> 班级简称（用于生成"软件1班"这类班级名称，可多个专业共用简称，默认用专业名前2字兜底）
    private static final Map<String, String> MAJOR_SHORT_NAME_MAP = new HashMap<>();

    static {
        // ========== 学院编号 (01~20) ==========
        COLLEGE_CODE_MAP.put("计算机学院", "01");
        COLLEGE_CODE_MAP.put("外国语学院", "02");
        COLLEGE_CODE_MAP.put("机械学院", "03");
        COLLEGE_CODE_MAP.put("经济学院", "04");
        COLLEGE_CODE_MAP.put("管理学院", "05");
        COLLEGE_CODE_MAP.put("电气学院", "06");
        COLLEGE_CODE_MAP.put("艺术学院", "07");
        COLLEGE_CODE_MAP.put("材料学院", "08");
        COLLEGE_CODE_MAP.put("土木工程学院", "09");
        COLLEGE_CODE_MAP.put("化学学院", "10");
        COLLEGE_CODE_MAP.put("数学学院", "11");
        COLLEGE_CODE_MAP.put("物理学院", "12");
        COLLEGE_CODE_MAP.put("文学院", "13");
        COLLEGE_CODE_MAP.put("历史学院", "14");
        COLLEGE_CODE_MAP.put("法学院", "15");
        COLLEGE_CODE_MAP.put("新闻学院", "16");
        COLLEGE_CODE_MAP.put("体育学院", "17");
        COLLEGE_CODE_MAP.put("建筑学院", "18");
        COLLEGE_CODE_MAP.put("环境学院", "19");
        COLLEGE_CODE_MAP.put("生命科学学院", "20");

        // ========== 各学院专业编号（学院名,专业名 -> 2位专业编号） ==========
        // 01 计算机学院
        putMajor("计算机学院", "软件工程", "01");
        putMajor("计算机学院", "计算机科学与技术", "02");
        putMajor("计算机学院", "网络工程", "03");
        putMajor("计算机学院", "人工智能", "04");
        putMajor("计算机学院", "数据科学与大数据技术", "05");
        putMajor("计算机学院", "数据科学与大数据", "05");
        putMajor("计算机学院", "数据科学", "05");

        // 02 外国语学院
        putMajor("外国语学院", "英语", "01");
        putMajor("外国语学院", "日语", "02");
        putMajor("外国语学院", "法语", "03");
        putMajor("外国语学院", "德语", "04");
        putMajor("外国语学院", "翻译", "05");
        putMajor("外国语学院", "商务英语", "06");

        // 03 机械学院
        putMajor("机械学院", "机械设计制造", "01");
        putMajor("机械学院", "机械设计制造及其自动化", "01");
        putMajor("机械学院", "车辆工程", "02");
        putMajor("机械学院", "机械电子工程", "03");
        putMajor("机械学院", "工业设计", "04");

        // 04 经济学院
        putMajor("经济学院", "经济学", "01");
        putMajor("经济学院", "金融学", "02");
        putMajor("经济学院", "金融工程", "03");
        putMajor("经济学院", "国际经济与贸易", "04");
        putMajor("经济学院", "国际贸易", "04");
        putMajor("经济学院", "经济统计学", "05");
        putMajor("经济学院", "财政学", "06");
        putMajor("经济学院", "保险学", "07");

        // 05 管理学院
        putMajor("管理学院", "工商管理", "01");
        putMajor("管理学院", "会计学", "02");
        putMajor("管理学院", "财务管理", "03");
        putMajor("管理学院", "市场营销", "04");
        putMajor("管理学院", "电子商务", "05");
        putMajor("管理学院", "人力资源管理", "06");
        putMajor("管理学院", "物流管理", "07");
        putMajor("管理学院", "信息管理与信息系统", "08");

        // 06 电气学院
        putMajor("电气学院", "电气工程", "01");
        putMajor("电气学院", "电气工程及其自动化", "01");
        putMajor("电气学院", "自动化", "02");
        putMajor("电气学院", "测控技术", "03");
        putMajor("电气学院", "测控技术与仪器", "03");
        putMajor("电气学院", "电子信息工程", "04");
        putMajor("电气学院", "通信工程", "05");

        // 07 艺术学院
        putMajor("艺术学院", "视觉传达", "01");
        putMajor("艺术学院", "视觉传达设计", "01");
        putMajor("艺术学院", "环境设计", "02");
        putMajor("艺术学院", "产品设计", "03");
        putMajor("艺术学院", "动画", "04");
        putMajor("艺术学院", "数字媒体艺术", "05");

        // 08 材料学院
        putMajor("材料学院", "材料科学", "01");
        putMajor("材料学院", "材料科学与工程", "01");
        putMajor("材料学院", "金属材料", "02");
        putMajor("材料学院", "金属材料工程", "02");
        putMajor("材料学院", "高分子材料", "03");
        putMajor("材料学院", "高分子材料与工程", "03");
        putMajor("材料学院", "材料化学", "04");
        putMajor("材料学院", "无机非金属材料工程", "05");

        // 09 土木工程学院
        putMajor("土木工程学院", "土木工程", "01");
        putMajor("土木工程学院", "道路桥梁", "02");
        putMajor("土木工程学院", "道路桥梁与渡河工程", "02");
        putMajor("土木工程学院", "建筑工程", "03");
        putMajor("土木工程学院", "建筑环境", "04");
        putMajor("土木工程学院", "建筑环境与能源应用工程", "04");
        putMajor("土木工程学院", "给排水科学与工程", "05");
        putMajor("土木工程学院", "建筑电气与智能化", "06");

        // 10 化学学院
        putMajor("化学学院", "应用化学", "01");
        putMajor("化学学院", "化学", "02");
        putMajor("化学学院", "化学工程", "03");
        putMajor("化学学院", "化学工程与工艺", "03");
        putMajor("化学学院", "材料化学", "04");

        // 11 数学学院
        putMajor("数学学院", "数学与应用数学", "01");
        putMajor("数学学院", "统计学", "02");
        putMajor("数学学院", "信息与计算科学", "03");

        // 12 物理学院
        putMajor("物理学院", "物理学", "01");
        putMajor("物理学院", "应用物理", "02");
        putMajor("物理学院", "应用物理学", "02");
        putMajor("物理学院", "核物理", "03");

        // 13 文学院
        putMajor("文学院", "汉语言文学", "01");
        putMajor("文学院", "汉语国际教育", "02");
        putMajor("文学院", "秘书学", "03");
        putMajor("文学院", "网络与新媒体", "04");
        putMajor("文学院", "传播学", "05");

        // 14 历史学院
        putMajor("历史学院", "历史学", "01");
        putMajor("历史学院", "考古学", "02");
        putMajor("历史学院", "文物与博物馆学", "03");

        // 15 法学院
        putMajor("法学院", "法学", "01");
        putMajor("法学院", "知识产权", "02");
        putMajor("法学院", "社会工作", "03");

        // 16 新闻学院
        putMajor("新闻学院", "新闻学", "01");
        putMajor("新闻学院", "广告学", "02");
        putMajor("新闻学院", "广播电视学", "03");
        putMajor("新闻学院", "编辑出版学", "04");

        // 17 体育学院
        putMajor("体育学院", "运动训练", "01");
        putMajor("体育学院", "体育教育", "02");
        putMajor("体育学院", "运动人体科学", "03");
        putMajor("体育学院", "社会体育指导与管理", "04");

        // 18 建筑学院
        putMajor("建筑学院", "建筑学", "01");
        putMajor("建筑学院", "城乡规划", "02");
        putMajor("建筑学院", "风景园林", "03");

        // 19 环境学院
        putMajor("环境学院", "环境工程", "01");
        putMajor("环境学院", "环境科学", "02");
        putMajor("环境学院", "环境生态工程", "03");
        putMajor("环境学院", "资源环境科学", "04");

        // 20 生命科学学院
        putMajor("生命科学学院", "生物技术", "01");
        putMajor("生命科学学院", "生物科学", "02");
        putMajor("生命科学学院", "生物工程", "03");
        putMajor("生命科学学院", "生态学", "04");

        // ========== 专业简称（用于生成"软件1班"等班级名） ==========
        MAJOR_SHORT_NAME_MAP.put("软件工程", "软件");
        MAJOR_SHORT_NAME_MAP.put("计算机科学与技术", "计科");
        MAJOR_SHORT_NAME_MAP.put("网络工程", "网工");
        MAJOR_SHORT_NAME_MAP.put("人工智能", "智科");
        MAJOR_SHORT_NAME_MAP.put("数据科学与大数据技术", "数科");
        MAJOR_SHORT_NAME_MAP.put("数据科学与大数据", "数科");
        MAJOR_SHORT_NAME_MAP.put("数据科学", "数科");
        MAJOR_SHORT_NAME_MAP.put("英语", "英语");
        MAJOR_SHORT_NAME_MAP.put("日语", "日语");
        MAJOR_SHORT_NAME_MAP.put("法语", "法语");
        MAJOR_SHORT_NAME_MAP.put("德语", "德语");
        MAJOR_SHORT_NAME_MAP.put("翻译", "翻译");
        MAJOR_SHORT_NAME_MAP.put("商务英语", "商英");
        MAJOR_SHORT_NAME_MAP.put("机械设计制造", "机械");
        MAJOR_SHORT_NAME_MAP.put("机械设计制造及其自动化", "机械");
        MAJOR_SHORT_NAME_MAP.put("车辆工程", "车辆");
        MAJOR_SHORT_NAME_MAP.put("机械电子工程", "机电");
        MAJOR_SHORT_NAME_MAP.put("工业设计", "工设");
        MAJOR_SHORT_NAME_MAP.put("经济学", "经济");
        MAJOR_SHORT_NAME_MAP.put("金融学", "金融");
        MAJOR_SHORT_NAME_MAP.put("金融工程", "金工");
        MAJOR_SHORT_NAME_MAP.put("国际经济与贸易", "国贸");
        MAJOR_SHORT_NAME_MAP.put("国际贸易", "国贸");
        MAJOR_SHORT_NAME_MAP.put("经济统计学", "经统");
        MAJOR_SHORT_NAME_MAP.put("财政学", "财政");
        MAJOR_SHORT_NAME_MAP.put("保险学", "保险");
        MAJOR_SHORT_NAME_MAP.put("工商管理", "工商");
        MAJOR_SHORT_NAME_MAP.put("会计学", "会计");
        MAJOR_SHORT_NAME_MAP.put("财务管理", "财管");
        MAJOR_SHORT_NAME_MAP.put("市场营销", "营销");
        MAJOR_SHORT_NAME_MAP.put("电子商务", "电商");
        MAJOR_SHORT_NAME_MAP.put("人力资源管理", "人力");
        MAJOR_SHORT_NAME_MAP.put("物流管理", "物流");
        MAJOR_SHORT_NAME_MAP.put("信息管理与信息系统", "信管");
        MAJOR_SHORT_NAME_MAP.put("电气工程", "电气");
        MAJOR_SHORT_NAME_MAP.put("电气工程及其自动化", "电气");
        MAJOR_SHORT_NAME_MAP.put("自动化", "自动");
        MAJOR_SHORT_NAME_MAP.put("测控技术", "测控");
        MAJOR_SHORT_NAME_MAP.put("测控技术与仪器", "测控");
        MAJOR_SHORT_NAME_MAP.put("电子信息工程", "电信");
        MAJOR_SHORT_NAME_MAP.put("通信工程", "通信");
        MAJOR_SHORT_NAME_MAP.put("视觉传达", "视传");
        MAJOR_SHORT_NAME_MAP.put("视觉传达设计", "视传");
        MAJOR_SHORT_NAME_MAP.put("环境设计", "环设");
        MAJOR_SHORT_NAME_MAP.put("产品设计", "产品");
        MAJOR_SHORT_NAME_MAP.put("动画", "动画");
        MAJOR_SHORT_NAME_MAP.put("数字媒体艺术", "数艺");
        MAJOR_SHORT_NAME_MAP.put("材料科学", "材料");
        MAJOR_SHORT_NAME_MAP.put("材料科学与工程", "材料");
        MAJOR_SHORT_NAME_MAP.put("金属材料", "金材");
        MAJOR_SHORT_NAME_MAP.put("金属材料工程", "金材");
        MAJOR_SHORT_NAME_MAP.put("高分子材料", "高分");
        MAJOR_SHORT_NAME_MAP.put("高分子材料与工程", "高分");
        MAJOR_SHORT_NAME_MAP.put("材料化学", "材化");
        MAJOR_SHORT_NAME_MAP.put("土木工程", "土木");
        MAJOR_SHORT_NAME_MAP.put("道路桥梁", "道桥");
        MAJOR_SHORT_NAME_MAP.put("建筑工程", "建工");
        MAJOR_SHORT_NAME_MAP.put("应用化学", "化学");
        MAJOR_SHORT_NAME_MAP.put("化学工程", "化工");
        MAJOR_SHORT_NAME_MAP.put("数学与应用数学", "数学");
        MAJOR_SHORT_NAME_MAP.put("统计学", "统计");
        MAJOR_SHORT_NAME_MAP.put("信息与计算科学", "信计");
        MAJOR_SHORT_NAME_MAP.put("物理学", "物理");
        MAJOR_SHORT_NAME_MAP.put("应用物理", "应物");
        MAJOR_SHORT_NAME_MAP.put("汉语言文学", "中文");
        MAJOR_SHORT_NAME_MAP.put("汉语国际教育", "汉教");
        MAJOR_SHORT_NAME_MAP.put("历史学", "历史");
        MAJOR_SHORT_NAME_MAP.put("考古学", "考古");
        MAJOR_SHORT_NAME_MAP.put("法学", "法学");
        MAJOR_SHORT_NAME_MAP.put("知识产权", "知产");
        MAJOR_SHORT_NAME_MAP.put("新闻学", "新闻");
        MAJOR_SHORT_NAME_MAP.put("广告学", "广告");
        MAJOR_SHORT_NAME_MAP.put("运动训练", "体训");
        MAJOR_SHORT_NAME_MAP.put("体育教育", "体教");
        MAJOR_SHORT_NAME_MAP.put("建筑学", "建筑");
        MAJOR_SHORT_NAME_MAP.put("城乡规划", "规划");
        MAJOR_SHORT_NAME_MAP.put("环境工程", "环工");
        MAJOR_SHORT_NAME_MAP.put("环境科学", "环科");
        MAJOR_SHORT_NAME_MAP.put("生物技术", "生技");
        MAJOR_SHORT_NAME_MAP.put("生物科学", "生科");
        MAJOR_SHORT_NAME_MAP.put("生物工程", "生工");
    }

    private static void putMajor(String college, String major, String code) {
        COLLEGE_MAJOR_CODE_MAP.put(college + "," + major, code);
    }

    /** 根据学院名获取 2 位学院编号 */
    public static String getCollegeCode(String college) {
        if (college == null || college.trim().isEmpty()) return UNKNOWN_CODE;
        String code = COLLEGE_CODE_MAP.get(college.trim());
        return code != null ? code : UNKNOWN_CODE;
    }

    /** 根据"学院名+专业名"获取 2 位专业编号 */
    public static String getMajorCode(String college, String major) {
        if (major == null || major.trim().isEmpty()) return UNKNOWN_CODE;
        if (college == null) college = "";
        String code = COLLEGE_MAJOR_CODE_MAP.get(college.trim() + "," + major.trim());
        if (code != null) return code;
        // 兜底：用 hash 生成稳定 2 位数字（10~98）
        int hash = Math.abs((college + "," + major).hashCode()) % 89 + 10;
        return String.valueOf(hash);
    }

    /** 根据专业名获取班级使用的简称 */
    public static String getMajorShortName(String major) {
        if (major == null || major.trim().isEmpty()) return "";
        String shortName = MAJOR_SHORT_NAME_MAP.get(major.trim());
        if (shortName != null) return shortName;
        String m = major.trim();
        return m.length() >= 2 ? m.substring(0, 2) : m;
    }

    /** 自动拼接班级名（专业简称+班号），输入"1班"或"1"都会返回"软件1班" */
    public static String buildClassName(String major, String className) {
        if (className == null || className.trim().isEmpty()) return "";
        String shortName = getMajorShortName(major);
        int classNo = parseClassNumber(className);
        if (classNo == 0) {
            String clean = className.trim();
            return shortName.isEmpty() ? clean : shortName + clean;
        }
        return shortName + classNo + "班";
    }

    /** 从班级名中提取班级号（1~99，纯数字，0代表未指定） */
    public static int parseClassNumber(String className) {
        if (className == null || className.trim().isEmpty() || className.trim().equals("无")) {
            return 0;
        }
        Matcher m = Pattern.compile("(\\d+)").matcher(className);
        if (m.find()) {
            try {
                int num = Integer.parseInt(m.group(1));
                return Math.min(Math.max(num, 0), 99);
            } catch (Exception e) {
                return 0;
            }
        }
        return 0;
    }

    /** 判断身份是否为教师 */
    public static boolean isTeacher(String identityType) {
        return identityType != null && (identityType.contains("教师")
                || identityType.contains("老师")
                || identityType.contains("教授"));
    }

    /** 判断是否为12位纯数字的规范学号 */
    public static boolean isValidReaderNo(String readerNo) {
        return readerNo != null && readerNo.matches("\\d{12}");
    }

    /** 从学号中解析前4位年份 */
    public static int parseYearFromReaderNo(String readerNo) {
        if (readerNo == null || readerNo.length() < 4) return -1;
        try { return Integer.parseInt(readerNo.substring(0, 4)); }
        catch (NumberFormatException e) { return -1; }
    }

    /** 从学号中解析2位学院编号（第5-6位） */
    public static String parseCollegeCode(String readerNo) {
        if (readerNo == null || readerNo.length() < 6) return "";
        return readerNo.substring(4, 6);
    }

    /** 从学号中解析2位专业编号（第7-8位） */
    public static String parseMajorCode(String readerNo) {
        if (readerNo == null || readerNo.length() < 8) return "";
        return readerNo.substring(6, 8);
    }

    /** 从学号中解析2位班级号（第9-10位数字） */
    public static int parseClassNo(String readerNo) {
        if (readerNo == null || readerNo.length() < 10) return 0;
        try { return Integer.parseInt(readerNo.substring(8, 10)); }
        catch (NumberFormatException e) { return 0; }
    }

    /** 从学号中解析2位班内序号（第11-12位数字） */
    public static int parseSeqNo(String readerNo) {
        if (readerNo == null || readerNo.length() < 12) return 0;
        try { return Integer.parseInt(readerNo.substring(10, 12)); }
        catch (NumberFormatException e) { return 0; }
    }

    /**
     * 构建 12 位学号
     * @param year        注册年份（4位）
     * @param collegeCode 学院编号（2位字符串）
     * @param majorCode   专业编号（2位字符串）
     * @param classNo     班级号（1~99）
     * @param seqNo       班内序号（1~99）
     */
    public static String buildReaderNo(int year, String collegeCode, String majorCode, int classNo, int seqNo) {
        String y = String.format("%04d", Math.max(0, Math.min(year, 9999)));
        String cc = (collegeCode == null || collegeCode.isEmpty()) ? "00" : String.format("%2s", collegeCode).replace(' ', '0');
        if (cc.length() > 2) cc = cc.substring(0, 2);
        String pp = (majorCode == null || majorCode.isEmpty()) ? "00" : String.format("%2s", majorCode).replace(' ', '0');
        if (pp.length() > 2) pp = pp.substring(0, 2);
        String kn = String.format("%02d%02d", Math.min(Math.max(classNo, 0), 99), Math.min(Math.max(seqNo, 1), 99));
        return y + cc + pp + kn;
    }

    /** 从学号中提取"同班级前缀"（前 10 位=年份+学院编号+专业编号+班级号），用于统计班级人数 */
    public static String getClassPrefix(String readerNo) {
        if (readerNo == null || readerNo.length() < 10) return "";
        return readerNo.substring(0, 10);
    }

    /** 获取所有学院及其编号 */
    public static Map<String, String> getCollegeCodeMap() {
        return COLLEGE_CODE_MAP;
    }

    /** 获取所有学院-专业映射 */
    public static Map<String, String> getCollegeMajorCodeMap() {
        return COLLEGE_MAJOR_CODE_MAP;
    }
}
