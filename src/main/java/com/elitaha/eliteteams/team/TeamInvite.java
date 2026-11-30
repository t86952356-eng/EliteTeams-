package com.elitaha.eliteteams.team;

import java.util.UUID;

/**
 * In-memory pending join invitation. Only the latest invite per player is kept.
 */
public record TeamInvite(UUID teamId, UUID inviterId, String inviterName, String teamName, long timestamp) {
}
