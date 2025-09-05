package nz.ac.canterbury.seng302.homehelper.repository.init;

// ChatGPT wrote this to solve our issue where some renovations had no timestamps
// This strategy can be implemented for any other changes we need to make to entities

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.repository.renovation.RenovationRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class RenovationTimestampFixer {

    private final RenovationRepository renovationRepository;

    public RenovationTimestampFixer(RenovationRepository renovationRepository) {
        this.renovationRepository = renovationRepository;
    }

    @PostConstruct
    public void fixNullTimestamps() {
        List<Renovation> renovations = renovationRepository.findAll();
        for (Renovation renovation : renovations) {
            if (renovation.getCreatedTimestamp() == null) {
                renovation.setCreatedTimestamp(LocalDateTime.now());
                renovationRepository.save(renovation);
            }
        }
    }
}