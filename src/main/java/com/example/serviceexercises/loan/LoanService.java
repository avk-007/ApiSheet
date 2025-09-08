package com.example.serviceexercises.loan;

import com.example.serviceexercises.common.BusinessException;
import com.example.serviceexercises.loan.dto.LoanRequest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * LoanService handles the end-to-end process of loan application:
 *  - Validates applicant eligibility (age & salary).
 *  - Calculates credit score based on salary.
 *  - Creates LoanApplication entity and persists it as "PENDING_APPROVAL".
 *  - Publishes a domain event (LoanAppliedEvent) for further asynchronous workflows.
 */
@Service
public class LoanService {

    // Repository for persisting LoanApplication entities
    private final LoanRepository repo;

    // Event publisher to notify other services about loan applications
    private final ApplicationEventPublisher events;

    // Constructor injection (preferred for immutability and testing)
    public LoanService(LoanRepository repo, ApplicationEventPublisher events) {
        this.repo = repo;
        this.events = events;
    }

    /**
     * Apply for a loan by validating business rules, persisting, and publishing event.
     *
     * @param req LoanRequest DTO containing applicant details.
     * @return LoanApplication entity that has been persisted.
     *
     * Business Rules:
     *  1. Age must be ≥ 21.
     *  2. Salary must be ≥ 30,000.
     *  3. Credit score must be ≥ 600 (calculated from salary).
     *  4. If all validations pass → persist LoanApplication with status "PENDING_APPROVAL".
     *  5. Publish LoanAppliedEvent for downstream processing (approval workflow, notifications, etc.).
     */
    @Transactional
    public LoanApplication apply(LoanRequest req) {

        // Rule #1: Validate minimum age
        if (req.getAge() < 21) {
            throw new BusinessException("Applicant must be at least 21");
        }

        // Rule #2: Validate minimum salary
        if (req.getSalary().compareTo(java.math.BigDecimal.valueOf(30000)) < 0) {
            throw new BusinessException("Salary too low");
        }

        // Rule #3: Calculate derived credit score from salary
        int score = calculateScore(req.getSalary());

        // Enforce minimum credit score requirement
        if (score < 600) {
            throw new BusinessException("Credit score too low: " + score);
        }

        // Create a new loan application entity
        LoanApplication app = new LoanApplication();
        app.setUserId(req.getUserId());
        app.setAge(req.getAge());
        app.setSalary(req.getSalary());
        app.setCreditScore(score);
        app.setStatus("PENDING_APPROVAL"); // Initial state until reviewed

        // Persist entity to database
        repo.save(app);

        // Publish domain event so other services (e.g., notification, approval engine) can react
        events.publishEvent(new LoanAppliedEvent(app.getId()));

        // Return the persisted application
        return app;
    }

    /**
     * Internal helper method to calculate credit score based on salary.
     *
     * @param salary Applicant's salary as BigDecimal.
     * @return calculated credit score (base + salary factor).
     *
     * Formula:
     *   - Start with base score = 500
     *   - Add (salary / 1000), capped at +400
     *   - Example: salary = 50,000 → 500 + 50 = 550
     *   - Example: salary = 200,000 → 500 + 200 = 700 (capped at 900 total)
     */
    private int calculateScore(java.math.BigDecimal salary) {
        int base = 500;
        // Add salary contribution but cap at 400
        int add = Math.min(400, salary.divide(java.math.BigDecimal.valueOf(1000)).intValue());
        return base + add;
    }
}
