package org.example.lfrs_group_4_oop.feature.claims.api.controller;
import org.example.lfrs_group_4_oop.feature.claims.api.model.ClaimModel;

import org.example.lfrs_group_4_oop.feature.claims.api.dto.ClaimSubmissionDto;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/claims")
public class ClaimApiController {

    private final ClaimModel claimModel;
    private final ItemRepository itemRepository;

    public ClaimApiController(ClaimModel claimModel, ItemRepository itemRepository) {
        this.claimModel = claimModel;
        this.itemRepository = itemRepository;
    }

    @PostMapping
    public ResponseEntity<Void> processClaim(@RequestBody ClaimSubmissionDto submission) {
        try {
            Item item = itemRepository.findById(submission.claim().getItemId());
            if (item == null) {
                return ResponseEntity.notFound().build();
            }
            claimModel.processClaim(item, submission.claimant(), submission.claim());
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (Exception _) {
            return ResponseEntity.badRequest().build();
        }
    }
}
