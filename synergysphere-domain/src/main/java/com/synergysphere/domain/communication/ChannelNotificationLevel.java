package com.synergysphere.domain.communication;

/**
 * Channel notification level enumeration
 */
public enum ChannelNotificationLevel {
    ALL("all"),
    MENTIONS("mentions"),
    NONE("none");

    private final String value;

    ChannelNotificationLevel(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static ChannelNotificationLevel fromValue(String value) {
        for (ChannelNotificationLevel level : ChannelNotificationLevel.values()) {
            if (level.value.equals(value)) {
                return level;
            }
        }
        throw new IllegalArgumentException("Unknown channel notification level: " + value);
    }

    public boolean shouldNotifyForAllMessages() {
        return this == ALL;
    }

    public boolean shouldNotifyForMentions() {
        return this == ALL || this == MENTIONS;
    }

    public boolean shouldNotifyForNothing() {
        return this == NONE;
    }
}
