package ir.rahgozin.loan.mobilebff.entity.common;

import ir.rahgozin.common.dateutils.CurrentDateUtils;
import ir.rahgozin.common.tokenmanager.SecurityUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import javax.persistence.Column;
import javax.persistence.MappedSuperclass;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import java.io.Serializable;
import java.time.ZonedDateTime;

@Getter
@Setter(AccessLevel.PROTECTED)
@Audited
@MappedSuperclass
public class BaseAuditable implements Serializable {

    @Column(name = "created_by")
    protected Long createdBy;

    @CreatedDate
    @Column(name = "created_date", updatable = false, nullable = false)
    protected ZonedDateTime createdDate;

    @Column(name = "last_modified_by")
    protected Long lastModifiedBy;

    @LastModifiedDate
    @Column(name = "last_modified_date", nullable = false)
    protected ZonedDateTime lastModifiedDate;

    @PrePersist
    protected void onCreate() {
        createdDate = CurrentDateUtils.getCurrentZonedDateTime();
        createdBy = SecurityUtils.getContextAppUser().getId();
        lastModifiedDate = CurrentDateUtils.getCurrentZonedDateTime();
        lastModifiedBy = SecurityUtils.getContextAppUser().getId();
    }

    @PreUpdate
    protected void onUpdate() {
        lastModifiedDate = CurrentDateUtils.getCurrentZonedDateTime();
        lastModifiedBy = SecurityUtils.getContextAppUser().getId();
    }
}
