package nz.ac.canterbury.seng302.homehelper.service.renovation;

import nz.ac.canterbury.seng302.homehelper.entity.renovation.RenovationMember;
import nz.ac.canterbury.seng302.homehelper.repository.renovation.RenovationMemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RenovationMemberService {
    private final RenovationMemberRepository renovationMemberRepository;

    @Autowired
    public RenovationMemberService(RenovationMemberRepository renovationMemberRepository) {
        this.renovationMemberRepository = renovationMemberRepository;
    }

    @Transactional
    public void saveRenovationMember(RenovationMember renovationMember) {
        renovationMemberRepository.save(renovationMember);
    }
}
