package com.synergysphere.domain.communication;

/**
 * Channel member role enumeration with granular permissions
 */
public enum ChannelMemberRole {
    ADMIN("admin"),
    MEMBER("member"),
    GUEST("guest");

    private final String value;

    ChannelMemberRole(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static ChannelMemberRole fromValue(String value) {
        for (ChannelMemberRole role : ChannelMemberRole.values()) {
            if (role.value.equals(value)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown channel member role: " + value);
    }

    public boolean canManageChannel() {
        return this == ADMIN;
    }

    public boolean canManageMembers() {
        return this == ADMIN;
    }

    public boolean canAddMembers() {
        return this == ADMIN;
    }

    public boolean canRemoveMembers() {
        return this == ADMIN;
    }

    public boolean canArchiveChannel() {
        return this == ADMIN;
    }

    public boolean canPostMessages() {
        return true; // All roles can post messages by default
    }

    public boolean canDeleteMessages() {
        return this == ADMIN;
    }

    public boolean canPinMessages() {
        return this == ADMIN;
    }

    public boolean canUploadFiles() {
        return this == ADMIN || this == MEMBER;
    }

    public boolean canCreateThreads() {
        return true; // All roles can create threads by default
    }

    public boolean canReactToMessages() {
        return true; // All roles can react to messages by default
    }

    public boolean isHigherThan(ChannelMemberRole other) {
        return this.ordinal() < other.ordinal(); // Lower ordinal = higher privilege
    }
}
