package com.kapil.jobportal;

import com.kapil.jobportal.model.ApplicationStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplicationStatusTest {

    @Test
    void appliedCanMoveToUnderReview() {
        assertTrue(ApplicationStatus.APPLIED.canMoveTo(ApplicationStatus.UNDER_REVIEW));
    }

    @Test
    void anyActiveStatusCanBeRejected() {
        assertTrue(ApplicationStatus.APPLIED.canMoveTo(ApplicationStatus.REJECTED));
        assertTrue(ApplicationStatus.SHORTLISTED.canMoveTo(ApplicationStatus.REJECTED));
        assertTrue(ApplicationStatus.INTERVIEW.canMoveTo(ApplicationStatus.REJECTED));
    }

    @Test
    void cannotSkipSteps() {
        assertFalse(ApplicationStatus.APPLIED.canMoveTo(ApplicationStatus.SELECTED));
        assertFalse(ApplicationStatus.UNDER_REVIEW.canMoveTo(ApplicationStatus.INTERVIEW));
    }

    @Test
    void cannotGoBackwards() {
        assertFalse(ApplicationStatus.SHORTLISTED.canMoveTo(ApplicationStatus.APPLIED));
    }

    @Test
    void finalStatusesCannotChange() {
        for (ApplicationStatus s : ApplicationStatus.values()) {
            assertFalse(ApplicationStatus.SELECTED.canMoveTo(s));
            assertFalse(ApplicationStatus.REJECTED.canMoveTo(s));
        }
    }
}
