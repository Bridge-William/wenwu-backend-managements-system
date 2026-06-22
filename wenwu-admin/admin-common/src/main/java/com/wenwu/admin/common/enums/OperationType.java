package com.wenwu.admin.common.enums;

public enum OperationType {
    CREATE("新增"),
    UPDATE("修改"),
    DELETE("删除"),
    LOGIN("登录"),
    LOGOUT("登出"),
    BACKUP("备份"),
    RESTORE("恢复"),
    IMPORT("导入"),
    EXPORT("导出"),
    OTHER("其他");

    private final String label;

    OperationType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
