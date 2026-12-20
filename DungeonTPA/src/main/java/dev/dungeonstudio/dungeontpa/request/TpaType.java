package dev.dungeonstudio.dungeontpa.request;

/** The two kinds of teleport request. */
public enum TpaType {

    /** The sender teleports to the target. */
    TPA("type.tpa"),

    /** The target is asked to teleport to the sender. */
    TPA_HERE("type.tpahere");

    private final String messageKey;

    TpaType(String messageKey) {
        this.messageKey = messageKey;
    }

    public String messageKey() {
        return messageKey;
    }
}
