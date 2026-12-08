package com.ssg.telcopulse.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.ssg.telcopulse.model.AppUser;


@Repository
public interface AppUserRepository extends JpaRepository<AppUser,Long>{

    public boolean existsByUserName(String userName);

    public Optional<AppUser> findByUserName(String userName);

    public boolean existsBySubscriber_Id(Long subscriberId);

    public Optional<AppUser> findBySubscriber_Msisdn(String msisdn);

}
