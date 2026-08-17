package br.com.bootcamp.xp_api.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "tb_activity")
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String title;
    private String description;
    private String confirmationCode;
    private String image;
    private LocalDateTime scheduledDate;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;
    private LocalDateTime completedAt;
    private Boolean isPrivate;

    @ManyToOne
    @JoinColumn(name = "activity_type_id")
    private ActivityType activityType;

    @ManyToOne
    @JoinColumn(name = "creator_id")
    private User creator;
}
