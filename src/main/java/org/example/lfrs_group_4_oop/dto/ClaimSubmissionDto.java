package org.example.lfrs_group_4_oop.dto;

import org.example.lfrs_group_4_oop.entity.Claim;
import org.example.lfrs_group_4_oop.entity.Claimant;

/**
 * Data Transfer Object capturing a claim transaction (the claimant profile and the linked claim record).
 */
public record ClaimSubmissionDto(Claim claim, Claimant claimant) {
}
