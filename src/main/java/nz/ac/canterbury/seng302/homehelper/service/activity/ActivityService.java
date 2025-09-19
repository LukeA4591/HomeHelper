package nz.ac.canterbury.seng302.homehelper.service.activity;

import nz.ac.canterbury.seng302.homehelper.entity.activity.LiveUpdate;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.RenovationMember;
import nz.ac.canterbury.seng302.homehelper.model.activity.ActivityType;
import nz.ac.canterbury.seng302.homehelper.model.activity.LiveUpdateDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class ActivityService {

    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public ActivityService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Send a LiveUpdate to all applicable users.
     * @param liveUpdate        LiveUpdate object containing relevant update information
     */
    public void sendUpdate(LiveUpdate liveUpdate) {
        LiveUpdateDTO toSend = mapToDTO(liveUpdate);
        if (liveUpdate.getActivityType() == ActivityType.INVITE_ACCEPTED || liveUpdate.getActivityType() == ActivityType.INVITE_DECLINED) {
            // Send invite updates to renovation owner only
            messagingTemplate.convertAndSend("/topic/feed/" + liveUpdate.getRenovation().getOwner().getId(), toSend);
        } else {
            // Send other updates to all members
            for (RenovationMember member : liveUpdate.getRenovation().getMembers()) {
                messagingTemplate.convertAndSend("/topic/feed/" + member.getUser().getId(), toSend);
            }
        }
    }

    /**
     * Map LiveUpdate to LiveUpdateDTO.
     * @param liveUpdate        LiveUpdate object
     * @return                  DTO containing update information
     */
    public LiveUpdateDTO mapToDTO(LiveUpdate liveUpdate) {
        LiveUpdateDTO dto = new LiveUpdateDTO(liveUpdate.getUser().getId(), liveUpdate.getRenovation().getId(), liveUpdate.getActivityType(), liveUpdate.getTimestamp());

        if (liveUpdate.getTask() != null) {
            dto.setTaskId(liveUpdate.getTask().getId());
        }

        if (liveUpdate.getExpense() != null) {
            dto.setExpenseId(liveUpdate.getExpense().getId());
        }

        return dto;
    }


}
