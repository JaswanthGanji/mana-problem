
package com.manaproblem.backend.bo;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "government_offices")
public class GovernmentOfficeBO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "office_code", nullable = false, unique = true)
    private String officeCode;

    @Column(name = "office_name", nullable = false)
    private String officeName;

    @Column(name = "office_level", nullable = false)
    private String officeLevel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_office_id")
    private GovernmentOfficeBO parentOffice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "state_id", nullable = false)
    private StateBO state;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id")
    private DistrictBO district;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mandal_id")
    private MandalBO mandal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "local_body_id")
    private LocalBodyBO localBody;

    @Column(name = "office_address", columnDefinition = "TEXT")
    private String officeAddress;

    @Column(name = "contact_number")
    private String contactNumber;

    @Column(name = "official_email")
    private String officialEmail;

    @Column(name = "office_status", nullable = false)
    private String officeStatus = "ACTIVE";

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOfficeCode() { return officeCode; }
    public void setOfficeCode(String officeCode) { this.officeCode = officeCode; }

    public String getOfficeName() { return officeName; }
    public void setOfficeName(String officeName) { this.officeName = officeName; }

    public String getOfficeLevel() { return officeLevel; }
    public void setOfficeLevel(String officeLevel) { this.officeLevel = officeLevel; }

    public GovernmentOfficeBO getParentOffice() { return parentOffice; }
    public void setParentOffice(GovernmentOfficeBO parentOffice) { this.parentOffice = parentOffice; }

    public StateBO getState() { return state; }
    public void setState(StateBO state) { this.state = state; }

    public DistrictBO getDistrict() { return district; }
    public void setDistrict(DistrictBO district) { this.district = district; }

    public MandalBO getMandal() { return mandal; }
    public void setMandal(MandalBO mandal) { this.mandal = mandal; }

    public LocalBodyBO getLocalBody() { return localBody; }
    public void setLocalBody(LocalBodyBO localBody) { this.localBody = localBody; }

    public String getOfficeAddress() { return officeAddress; }
    public void setOfficeAddress(String officeAddress) { this.officeAddress = officeAddress; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getOfficialEmail() { return officialEmail; }
    public void setOfficialEmail(String officialEmail) { this.officialEmail = officialEmail; }

    public String getOfficeStatus() { return officeStatus; }
    public void setOfficeStatus(String officeStatus) { this.officeStatus = officeStatus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
