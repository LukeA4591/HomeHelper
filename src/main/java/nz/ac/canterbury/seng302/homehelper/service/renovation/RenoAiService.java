package nz.ac.canterbury.seng302.homehelper.service.renovation;

import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.repository.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RenoAiService {

    public static final String RENO_AI_USER_EMAIL = "renoai@renoaimail.com";
    private final UserRepository userRepository;

    @Autowired
    public RenoAiService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // use with data initializer
    public void createAiUser() {
        User renoAi = new User("RenoAI", "", RENO_AI_USER_EMAIL, "", "");
        renoAi.setImage("images/RenoAI.png");
        userRepository.save(renoAi);
    }

    public User getAiUser() {
        return userRepository.findByEmail(RENO_AI_USER_EMAIL)
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Ai user not found"));
    }

    public boolean isAiUser(User user) {
        return user.getEmail().equals(RENO_AI_USER_EMAIL);
    }
}

