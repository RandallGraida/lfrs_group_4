package org.example.lfrs_group_4_oop.feature.identity.api.dto;

import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;

/**
 * Auth response envelope shared by the web and desktop clients.
 */
public record AuthSessionResponse(User user, String accessToken) {
}
