package com.homeenergy.user_service.repository;

import org.springframework.stereotype.Repository;
import com.homeenergy.user_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

}
