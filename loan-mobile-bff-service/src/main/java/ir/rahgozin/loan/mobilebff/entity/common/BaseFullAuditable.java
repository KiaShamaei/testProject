package ir.rahgozin.loan.mobilebff.entity.common;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.Column;
import javax.persistence.EntityListeners;
import javax.persistence.MappedSuperclass;

@EntityListeners({AuditingEntityListener.class})
@Getter
@Setter(AccessLevel.PROTECTED)
@Audited
@MappedSuperclass
public class BaseFullAuditable extends BaseAuditable {

    @CreatedBy
    @Column(name = "created_by_un", updatable = false)
    private String createdByUsername;
    @Audited
    @LastModifiedBy
    @Column(name = "last_modified_by_un")
    private String lastModifiedByUsername;
}
