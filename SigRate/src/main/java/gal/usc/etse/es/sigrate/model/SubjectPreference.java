package gal.usc.etse.es.sigrate.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "signature_id"}))
@Getter
@Setter
public class SubjectPreference {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Signature signature;

    @Column(nullable = false)
    private boolean favorite;

    @Enumerated(EnumType.STRING)
    private SubjectStatus status;

    @Column(nullable = false)
    private LocalDateTime addedAt;
}