package br.com.bootcamp.xp_api.repository;

import br.com.bootcamp.xp_api.entity.Preference;
import br.com.bootcamp.xp_api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PreferenceRepository extends JpaRepository<Preference, UUID> {
    List<Preference> findByUser(User user);
    void deleteByUser(User user);
}
