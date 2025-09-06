package com.synergysphere.domain.communication;

/**
 * Channel type enumeration
 */
public enum ChannelType {
    PUBLIC("public"),
    PRIVATE("private"),
    DIRECT("direct");

    private final String value;

    ChannelType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static ChannelType fromValue(String value) {
        for (ChannelType type : ChannelType.values()) {
            if (type.value.equals(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown channel type: " + value);
    }

    public boolean isPublic() {
        return this == PUBLIC;
    }

    public boolean isPrivate() {
        return this == PRIVATE;
    }

    public boolean isDirect() {
        return this == DIRECT;
    }
}
