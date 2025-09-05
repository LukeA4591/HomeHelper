package nz.ac.canterbury.seng302.homehelper.service.renovation;

import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.RenovationMember;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

import static nz.ac.canterbury.seng302.homehelper.validation.Validation.isMember;

/**
 * Service for checking if a user is a member of a renovation.
 */
@Service
public class MemberService {

    private final RenovationService renovationService;

    /**
     * Creates a new MemberService.
     *
     * @param renovationService service for retrieving renovation data
     */
    @Autowired
    public MemberService(RenovationService renovationService) {
        this.renovationService = renovationService;
    }

    /**
     * Checks whether the given user is a member of the specified renovation.
     *
     * @param user       the user to check
     * @param renovation the renovation to check against
     * @return true if the user is a member
     * @throws NoResourceFoundException if the user is not a member
     */
    public boolean checkMembership(User user, Renovation renovation) throws NoResourceFoundException {
        List<RenovationMember> members = renovationService.getRenovationMembers(renovation);

        boolean member = isMember(members, user);

        if (!member) {
            throw new NoResourceFoundException(HttpMethod.GET, "Renovation not found");
        }

        return member;
    }
}
