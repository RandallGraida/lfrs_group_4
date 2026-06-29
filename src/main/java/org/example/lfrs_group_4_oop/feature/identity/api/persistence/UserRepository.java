package org.example.lfrs_group_4_oop.feature.identity.api.persistence;

import org.example.lfrs_group_4_oop.shared.persistence.support.BaseRepository;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;

/**
 * Contract for User-related data operations.
 */
public interface UserRepository extends BaseRepository<User> {
    User findByEmail(String email);
}
