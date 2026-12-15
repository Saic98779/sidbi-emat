package org.emat.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "VENDOR")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Vendor {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_VENDOR")
    @SequenceGenerator(name = "SEQ_VENDOR", sequenceName = "SEQ_VENDOR", allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @Column(name = "VENDOR_ID")
    private String vendorId;

    @Column(name = "VENDOR_NAME")
    private String vendorName;

    //Manpower Agency Name
    @Column(name = "COMPANY_NAME")
    private String companyName;

    @Column(name = "SPOC_NAME")
    private String spocName;

    @Column(name = "SPOC_MOBILE_NO")
    private String spocMobileNo;

    @Column(name = "EMAIL")
    private String email;

    @Column(name = "CONTACT_NO")
    private String contactNo;

    //GSTIN of the Agency
    @Column(name = "GST_NO")
    private String gstNo;

    @Column(name = "PAN_NO")
    private String panNo;

    @Column(name = "ADDRESS")
    private String address;

    @Column(name = "DISTRICT")
    private String district;

    @Column(name = "STATE")
    private String state;

    @Column(name = "PIN_CODE")
    private String pinCode;

    @Column(name = "BANK_NAME")
    private String bankName;

    @Column(name = "ACCOUNT_NUMBER")
    private String accountNumber;

    @Column(name = "IFSC_CODE")
    private String ifscCode;

    @Column(name = "BRANCH_NAME")
    private String branchName;

    @Column(name = "CREATED_BY")
    private String createdBy;

    @Column(name = "CREATED_DATE")
    private LocalDateTime createdDate;

    @Column(name = "UPDATED_BY")
    private String updatedBy;

    @Column(name = "UPDATED_DATE")
    private LocalDateTime updatedDate;

    @Column(name = "IS_ACTIVE")
    private Boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", referencedColumnName = "ID")
    private User user;

    @Column(name = "GST_APPLICABLE")
    private Boolean gstApplicable;

    // If TDS not applicable (Reason for not applicable)
    @Column(name = "GST_NOT_APPLICABLE_REASON", length = 2500)
    private String gstNotApplicableReason;

    /** BSEs hired under this vendor. Empty at vendor creation. */
    @OneToMany(mappedBy = "vendor", fetch = FetchType.LAZY)
    @Builder.Default
    private List<IndustryAssociationBseRecommendation> bseRecommendationList = new ArrayList<>();

}
