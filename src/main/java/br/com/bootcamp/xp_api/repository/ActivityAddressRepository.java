package br.com.bootcamp.xp_api.repository;

import br.com.bootcamp.xp_api.entity.ActivityAddress;
import br.com.bootcamp.xp_api.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ActivityAddressRepository extends JpaRepository<ActivityAddress, UUID> {
    Optional<ActivityAddress> findByActivity(Activity activity);
}
