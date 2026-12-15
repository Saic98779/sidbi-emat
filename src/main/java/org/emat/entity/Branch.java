package org.emat.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;
import lombok.*;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "BRANCH")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Branch extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_BRANCH")
    @SequenceGenerator(name = "SEQ_BRANCH", sequenceName = "SEQ_BRANCH", allocationSize = 1)
    @Column(name = "ID", nullable = false, updatable = false)
    private Long id;

    @Column(name = "BO_ID", nullable = false, unique = true, length = 63)
    private String boId;

    // A branch can report to many Regional Offices
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "BRANCH_RO_MAP",
            joinColumns = @JoinColumn(name = "BRANCH_ID", referencedColumnName = "ID"),
            inverseJoinColumns = @JoinColumn(name = "RO_ID", referencedColumnName = "ID"))
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<RegionalOffice> regionalOffices = new HashSet<>();

    @Column(name = "BRANCH_NAME", nullable = false, length = 250)
    private String branchName;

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

    @Override
    public String toString() {
        return "Branch{"
                + "id="
                + id
                + ", boId='"
                + boId
                + '\''
                + ", branchName='"
                + branchName
                + '\''
                + ", city='"
                + city
                + '\''
                + ", district='"
                + district
                + '\''
                + ", state='"
                + state
                + '\''
                + ", address='"
                + address
                + '\''
                + ", contactNo='"
                + contactNo
                + '\''
                + '}';
    }
}
