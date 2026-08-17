package br.com.bootcamp.xp_api.repository;

import br.com.bootcamp.xp_api.entity.Activity;
import br.com.bootcamp.xp_api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, UUID> {

    @Query("SELECT a FROM Activity a " +
           "LEFT JOIN Preference p ON p.activityType = a.activityType AND p.user = :user " +
           "WHERE a.deletedAt IS NULL AND a.completedAt IS NULL " +
           "AND (:title IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%', :title, '%'))) " +
           "AND (:activityTypeId IS NULL OR a.activityType.id = :activityTypeId) " +
           "ORDER BY (CASE WHEN p IS NOT NULL AND :prioritize = true THEN 0 ELSE 1 END) ASC, a.scheduledDate ASC")
    List<Activity> listAvailableActivities(
            @Param("user") User user,
            @Param("title") String title,
            @Param("activityTypeId") UUID activityTypeId,
            @Param("prioritize") boolean prioritize);

    List<Activity> findByCreatorAndDeletedAtIsNull(User creator);
}
