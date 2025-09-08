package com.example.serviceexercises.grading;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service layer for Student Grading logic.
 *
 * Responsibilities:
 * - Compute average score from multiple subjects.
 * - Assign grade based on thresholds.
 * - Apply business rules (attendance impact, cheating penalty).
 * - Return grade + remarks for transparency.
 */
@Service
public class GradingService {

    /**
     * Calculates the final grade of a student based on input rules.
     *
     * @param req GradingRequest containing scores, attendance, and cheating flag.
     * @return GradingResult with final grade and remarks.
     *
     * Business Rules:
     *  1. If student cheated → automatic Fail ("F").
     *  2. Else → calculate average score:
     *       - ≥ 90 → A
     *       - ≥ 75 → B
     *       - ≥ 50 → C
     *       - Else → F
     *  3. Attendance Adjustment:
     *       - If attendance < 75%, downgrade grade by one level
     *         (A → B, B → C, C → F).
     */
    public GradingResult calculateGrade(GradingRequest req) {

        // Rule #1: If cheating → immediate fail
        if (req.cheated) {
            return new GradingResult("F", "Cheating detected");
        }

        // Extract all scores for average calculation
        List<Integer> scores = req.scores;

        // Calculate average score safely (0.0 if no scores given)
        double avg = scores.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);

        // Assign initial grade based on score thresholds
        String grade;
        if (avg >= 90) grade = "A";
        else if (avg >= 75) grade = "B";
        else if (avg >= 50) grade = "C";
        else grade = "F";

        // Rule #3: Attendance < 75% → downgrade grade by one step
        if (req.attendance < 75 && !"F".equals(grade)) {
            if ("A".equals(grade)) grade = "B";
            else if ("B".equals(grade)) grade = "C";
            else if ("C".equals(grade)) grade = "F";
        }

        // Return result with grade + remarks for debugging/traceability
        return new GradingResult(
                grade,
                "Avg=" + avg + ", Attendance=" + req.attendance
        );
    }

    /**
     * DTO for input request.
     * - studentId: ID of student being graded.
     * - scores: list of subject scores.
     * - attendance: percentage attendance (0–100).
     * - cheated: flag if cheating occurred.
     */
    public static class GradingRequest {
        public Long studentId;
        public List<Integer> scores;
        public double attendance;
        public boolean cheated;
    }

    /**
     * DTO for output response.
     * - grade: final grade (A, B, C, F).
     * - remarks: supporting details (average score, attendance, etc.).
     */
    public static class GradingResult {
        public String grade;
        public String remarks;

        // Constructor initializes fields
        public GradingResult(String grade, String remarks) {
            this.grade = grade;
            this.remarks = remarks;
        }
    }
}
