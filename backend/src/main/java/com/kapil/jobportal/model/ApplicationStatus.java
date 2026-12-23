package com.kapil.jobportal.model;

public enum ApplicationStatus {
    APPLIED, UNDER_REVIEW, SHORTLISTED, INTERVIEW, SELECTED, REJECTED;

    /** Allowed workflow: a status can only move forward, or to REJECTED. */
    public boolean canMoveTo(ApplicationStatus next) {
        return switch (this) {
            case APPLIED      -> next == UNDER_REVIEW || next == REJECTED;
            case UNDER_REVIEW -> next == SHORTLISTED  || next == REJECTED;
            case SHORTLISTED  -> next == INTERVIEW    || next == REJECTED;
            case INTERVIEW    -> next == SELECTED     || next == REJECTED;
            case SELECTED, REJECTED -> false;
        };
    }
}
