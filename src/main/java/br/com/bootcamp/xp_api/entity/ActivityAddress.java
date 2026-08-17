package br.com.bootcamp.xp_api.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "tb_activity_address")
public class ActivityAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private Double latitude;
    private Double longitude;

    @OneToOne
    @JoinColumn(name = "activity_id")
    private Activity activity;
}
