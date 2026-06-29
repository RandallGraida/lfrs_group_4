package org.example.lfrs_group_4_oop.feature.claims.api.dto;

import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claim;
import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claimant;

/**
 * Data Transfer Object capturing a claim transaction (the claimant profile and the linked claim record).
 */
public record ClaimSubmissionDto(Claim claim, Claimant claimant) {
}
