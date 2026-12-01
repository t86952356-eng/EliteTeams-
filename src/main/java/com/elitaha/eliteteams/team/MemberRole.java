package com.elitaha.eliteteams.team;

/**
 * One member's role inside a team: their rank plus the six individual
 * permission switches stored alongside it. Selecting a rank resets the
 * switches to that rank's defaults; the owner (or a Co-Owner) can then
 * flip individual switches on top of them.
 *
 * The switches are persisted as a small bitmask with the team itself.
 */
public record MemberRole(TeamRank rank, boolean blockMessages, boolean kick,
                         boolean mute, boolean settings, boolean accept, boolean invite) {

    public static final int MASK_BLOCK_MESSAGES = 1;
    public static final int MASK_KICK = 1 << 1;
    public static final int MASK_MUTE = 1 << 2;
    public static final int MASK_SETTINGS = 1 << 3;
    public static final int MASK_ACCEPT = 1 << 4;
    public static final int MASK_INVITE = 1 << 5;

    /**
     * The default role of the given rank: its default permission set
     * with the message block always off.
     */
    public static MemberRole of(TeamRank rank) {
        return new MemberRole(rank, false, rank.defaultKick(), rank.defaultMute(),
                rank.defaultSettings(), rank.defaultAccept(), rank.defaultInvite());
    }

    public int mask() {
        return (blockMessages ? MASK_BLOCK_MESSAGES : 0)
                | (kick ? MASK_KICK : 0)
                | (mute ? MASK_MUTE : 0)
                | (settings ? MASK_SETTINGS : 0)
                | (accept ? MASK_ACCEPT : 0)
                | (invite ? MASK_INVITE : 0);
    }

    /**
     * Rebuilds the role of the given rank from a permission bitmask.
     */
    public static MemberRole fromMask(TeamRank rank, int mask) {
        return new MemberRole(rank,
                (mask & MASK_BLOCK_MESSAGES) != 0,
                (mask & MASK_KICK) != 0,
                (mask & MASK_MUTE) != 0,
                (mask & MASK_SETTINGS) != 0,
                (mask & MASK_ACCEPT) != 0,
                (mask & MASK_INVITE) != 0);
    }
}
