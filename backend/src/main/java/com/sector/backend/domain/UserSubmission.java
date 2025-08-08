package com.sector.backend.domain;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.Instant; import java.util.HashSet; import java.util.Set;

@Entity @Table(name = "user_submission")
@Getter @Setter
public class UserSubmission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false)
    private Boolean agree;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @ManyToMany
    @JoinTable(name = "user_submission_sector",
            joinColumns = @JoinColumn(name = "submission_id"),
            inverseJoinColumns = @JoinColumn(name = "sector_id"))
    private Set<SectorEntity> sectors = new HashSet<>();

    @Column(columnDefinition = "text")
    private String agreementNote;

    private java.time.Instant agreedAt;
}