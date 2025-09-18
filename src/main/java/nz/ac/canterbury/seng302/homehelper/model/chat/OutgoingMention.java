package nz.ac.canterbury.seng302.homehelper.model.chat;

import nz.ac.canterbury.seng302.homehelper.model.renovation.RenovationDto;
import nz.ac.canterbury.seng302.homehelper.model.user.PublicUserDetails;

import java.time.Instant;

public record OutgoingMention(RenovationDto renovationDetails, long channelId, String channelName, PublicUserDetails sender, String messageContent, Instant timestamp) {

    public long renovationId() {
        return renovationDetails.id();
    }
    public String renovationName() {
        return renovationDetails.name();
    }
}
