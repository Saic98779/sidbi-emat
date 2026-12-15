package org.emat.entity;

import jakarta.persistence.*;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "REGIONAL_OFFICE")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class RegionalOffice extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_REGIONAL_OFFICE")
    @SequenceGenerator(
            name = "SEQ_REGIONAL_OFFICE",
            sequenceName = "SEQ_REGIONAL_OFFICE",
            allocationSize = 1)
    @Column(name = "ID", nullable = false, updatable = false)
    private Long id;

    @Column(name = "RO_ID", nullable = false, unique = true, length = 63)
    private String roId;

    @Column(name = "RO_NAME", nullable = false, length = 250)
    private String roName;

    @Column(name = "CITY", length = 125)
    private String city;

    @Column(name = "DISTRICT", length = 125)
    private String district;

    @Column(name = "STATE", length = 125)
    private String state;

    @Column(name = "ADDRESS", length = 625)
    private String address;

    @Column(name = "CONTACT_NO", length = 25)
    private String contactNo;

    @ManyToMany(mappedBy = "regionalOffices")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Branch> branches;

    @ManyToMany(mappedBy = "regionalOffices")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<SidbiSde> sdeList;
}
