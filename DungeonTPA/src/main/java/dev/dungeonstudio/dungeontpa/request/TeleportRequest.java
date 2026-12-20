package dev.dungeonstudio.dungeontpa.request;

import java.util.UUID;

/** One pending teleport request from a sender to a target. */
public record TeleportRequest(
        UUID senderId,
        String senderName,
        UUID targetId,
        String targetName,
        TpaType type,
        long createdAt) {
}
