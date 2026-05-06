package com.pomodoro.util;

public class Constants {
    // 番茄钟时间设置（分钟）
    public static final int POMODORO_DURATION = 25;
    public static final int SHORT_BREAK_DURATION = 5;
    public static final int LONG_BREAK_DURATION = 15;
    public static final int POMODOROS_BEFORE_LONG_BREAK = 4;

    // 数据文件路径
    public static final String DATA_DIR = System.getProperty("user.home") + "/.pomodoro";
    public static final String TASKS_FILE = DATA_DIR + "/tasks.json";
    public static final String RECORDS_FILE = DATA_DIR + "/records.json";
    public static final String CONFIG_FILE = DATA_DIR + "/config.json";

    // 应用信息
    public static final String APP_NAME = "番茄时钟任务管理工具";
    public static final String APP_VERSION = "1.0.0";
}