package com.wenwu.admin.common.enums;

public enum ArtifactStatus {
    DRAFT("draft", "草稿"),
    PENDING_REVIEW("pending", "待审核"),
    PUBLISHED("published", "已发布"),
    REJECTED("rejected", "已驳回"),
    UNLISTED("unlisted", "已下架"),
    DELETED("deleted", "已删除");

    private final String code;
    private final String label;

    ArtifactStatus(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() { return code; }
    public String getLabel() { return label; }

    public static ArtifactStatus fromCode(String code) {
        for (ArtifactStatus s : values()) {
            if (s.code.equals(code)) return s;
        }
        throw new IllegalArgumentException("未知文物状态: " + code);
    }

    public boolean isEditable() {
        return this == DRAFT || this == REJECTED || this == PUBLISHED || this == UNLISTED;
    }

    public ArtifactStatus onEdit() {
        return this == PUBLISHED ? PENDING_REVIEW : this;
    }
}
