package nz.ac.canterbury.seng302.homehelper.integration.controller.renovation;

import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.Budget;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.BudgetRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.BudgetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@AutoConfigureMockMvc
@Transactional
@ExtendWith(MockitoExtension.class)
@SpringBootTest
//@Rollback
public class BudgetFormTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private RenovationRepository renovationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BudgetService budgetService;

    private Renovation renovation;

    @BeforeEach
    void setUp() {
        budgetRepository.deleteAll();
        renovationRepository.deleteAll();
        userRepository.deleteAll();

        renovation = new Renovation("Bathroom Remodel", "Remodeling bathroom");
        User testUser = new User("John", "Smith", "john.smith@gmail.com", "password", "password");
        userRepository.save(testUser);
        renovation.setOwner(testUser);
        renovation = renovationRepository.save(renovation);
        renovationRepository.save(renovation);
    }

    @Test
    void checkRenovationHasBudget() {
        budgetService.updateBudget(renovation.getBudget().getId(), new Budget(
                new BigDecimal("200.00"),
                new BigDecimal("300.00"),
                new BigDecimal("400.00"),
                new BigDecimal("500.00"),
                new BigDecimal("600.00"),
                new BigDecimal("700.00"),
                new BigDecimal("800.00"),
                new BigDecimal("900.00")
        ));
        assertEquals(new BigDecimal("4400.00"), renovation.getBudget().getBudgetSum());
    }


}
