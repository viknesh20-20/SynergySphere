package com.synergysphere.infrastructure.persistence.adapters;

import com.synergysphere.application.ports.UserRepository;
import com.synergysphere.domain.identity.User;
import com.synergysphere.infrastructure.persistence.repositories.JpaUserRepository;
import com.synergysphere.infrastructure.persistence.mappers.UserMapper;
import com.synergysphere.infrastructure.persistence.entities.UserEntity;

import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class UserRepositoryImpl2 implements UserRepository {

    private final JpaUserRepository jpaUserRepository;
    private final UserMapper userMapper;

    public UserRepositoryImpl2(JpaUserRepository jpaUserRepository, UserMapper userMapper) {
        this.jpaUserRepository = jpaUserRepository;
        this.userMapper = userMapper;
    }

    @Override
    public User save(User user) {
        UserEntity entity = userMapper.toEntity(user);
        UserEntity savedEntity = jpaUserRepository.save(entity);
        return userMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jpaUserRepository.findById(id)
            .map(userMapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(com.synergysphere.domain.identity.valueobjects.Email email) {
        return jpaUserRepository.findByEmail(email.getValue())
            .map(userMapper::toDomain);
    }

    @Override
    public boolean existsByEmail(com.synergysphere.domain.identity.valueobjects.Email email) {
        return jpaUserRepository.existsByEmail(email.getValue());
    }

    @Override
    public void delete(User user) {
        if (user.getId() != null) {
            jpaUserRepository.deleteById(user.getId());
        }
    }
}
