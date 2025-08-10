package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationMember;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

import static nz.ac.canterbury.seng302.homehelper.validation.Validation.isMember;

@Service
public class MemberService {

    private final UserService userService;
    private final RenovationService renovationService;

    public MemberService(UserService userService, RenovationService renovationService) {
        this.userService = userService;
        this.renovationService = renovationService;
    }

    public boolean checkMembership(User user, Renovation renovation) throws NoResourceFoundException {
        List<RenovationMember> members = renovationService.getRenovationMembers(renovation);

        boolean member = isMember(members, user);

        if (!member) {
            throw new NoResourceFoundException(HttpMethod.GET, "Renovation not found");
        }

        return member;
    }
}
