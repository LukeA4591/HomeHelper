package nz.ac.canterbury.seng302.homehelper.service.renovation;

import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.RenovationMember;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.repository.renovation.RenovationMemberRepository;
import nz.ac.canterbury.seng302.homehelper.repository.renovation.RenovationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

import static nz.ac.canterbury.seng302.homehelper.validation.Validation.isMember;

@Service
public class RenovationMemberService {
    private final RenovationMemberRepository renovationMemberRepository;
    private final RenovationService renovationService;

    @Autowired
    public RenovationMemberService(RenovationMemberRepository renovationMemberRepository, RenovationService renovationService) {
        this.renovationMemberRepository = renovationMemberRepository;
        this.renovationService = renovationService;
    }

    @Transactional
    public void saveRenovationMember(RenovationMember renovationMember) {
        renovationMemberRepository.save(renovationMember);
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
