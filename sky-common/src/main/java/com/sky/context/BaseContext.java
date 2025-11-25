package com.sky.context;

public class BaseContext {

    public static ThreadLocal<Long> threadLocal = new ThreadLocal<>();

    public static void setCurrentId(Long id) {
        threadLocal.set(id);
    }

    public static Long getCurrentId() {
        return threadLocal.get();
    }

    public static void removeCurrentId() {
        threadLocal.remove();
    }

}

//public class BaseContext {
//    // 单例模式
//    public static ThreadLocal<Long> USER_CONTEXT = new ThreadLocal<>();
//    // 存储数据
//    public static void setUserId(Long userId) {
//        USER_CONTEXT.set(userId);
//    }
//    // 取出数据
//    public static Long getUserId() {
//        return USER_CONTEXT.get();
//    }
//    // 删除数据
//    public static void clear() {
//        USER_CONTEXT.remove();
//    }
//}