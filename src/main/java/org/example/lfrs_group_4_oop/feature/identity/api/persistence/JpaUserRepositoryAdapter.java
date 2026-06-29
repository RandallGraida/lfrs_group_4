package org.example.lfrs_group_4_oop.feature.identity.api.persistence;

import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Adapter class that redirects UserRepository operations to JpaUserRepository on the server.
 * Marked as @Primary to override UserDao in Spring Boot server context.
 */
@Component
@Primary
public class JpaUserRepositoryAdapter implements UserRepository {

    private final JpaUserRepository jpaRepository;

    public JpaUserRepositoryAdapter(JpaUserRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(User user) {
        User saved = jpaRepository.save(user);
        user.setId(saved.getId());
    }

    @Override
    public void update(User user) {
        jpaRepository.save(user);
    }

    @Override
    public void delete(Integer id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public User findById(Integer id) {
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public List<User> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public User findByEmail(String email) {
        return jpaRepository.findByEmailIgnoreCase(email).orElse(null);
    }
}
