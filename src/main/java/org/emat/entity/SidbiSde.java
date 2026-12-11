package org.emat.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;
import lombok.*;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "SIDBI_SDE")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class SidbiSde extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_SIDBI_SDE")
    @SequenceGenerator(name = "SEQ_SIDBI_SDE", sequenceName = "SEQ_SIDBI_SDE", allocationSize = 1)
    @Column(name = "ID", nullable = false, updatable = false)
    private Long id;

    @Column(name = "SDE_ID", nullable = false, unique = true, length = 63)
    private String sdeId;

    @Column(name = "NAME", nullable = false, length = 250)
    private String name;

    @Column(name = "EMAIL", nullable = false, unique = true, length = 250)
    private String email;

    @Column(name = "MOBILE_NO", length = 25)
    private String mobileNo;

    // An SDE can serve many Regional Offices
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "SDE_RO_MAP",
            joinColumns = @JoinColumn(name = "SIDBI_SDE_ID", referencedColumnName = "ID"),
            inverseJoinColumns = @JoinColumn(name = "RO_ID", referencedColumnName = "ID"))
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<RegionalOffice> regionalOffices = new HashSet<>();
}
