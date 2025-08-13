package nz.ac.canterbury.seng302.homehelper.service;


import nz.ac.canterbury.seng302.homehelper.entity.ExpenseCategory;
import nz.ac.canterbury.seng302.homehelper.repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class ExpenseService {
    private final ExpenseRepository expenseRepository;

    @Autowired
    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public BigDecimal totalExpenseByRenovationAndCategory(long renovationId, ExpenseCategory expenseCategory) {
        return expenseRepository.getTotalExpenseCost(renovationId, expenseCategory);
    }
}
