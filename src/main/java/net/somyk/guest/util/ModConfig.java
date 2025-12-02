package net.somyk.guest.util;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ModConfig {
    private String suffix = " [Guest]";
    private boolean nonWhitelistedAreGuests = true;
    private String guestPermission = "guest";
    private String respawnCommandFailedMessage = "Only guests can perform this command";
    private boolean respawnAfterStatusChange = true;
    private boolean tickStatus = false;
    private boolean glowing = false;

    private boolean canInteractWithPlayer = true;
    private boolean canUseMinecart = false;
    private boolean canUseBoats = false;
    private boolean canUseHorsesDonkeysMules = false;
    private boolean canUsePigs = false;
}
