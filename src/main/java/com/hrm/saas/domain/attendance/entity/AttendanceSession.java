package com.hrm.saas.domain.attendance.entity;

import com.hrm.saas.common.entity.BaseEntity;
import com.hrm.saas.domain.attendance.enums.PunchSource;
import com.hrm.saas.domain.attendance.enums.SessionStatus;
import com.hrm.saas.domain.employee.entity.Employee;
import com.hrm.saas.domain.tenant.entity.Tenant;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "attendance_sessions", indexes = {
    @Index(name = "idx_att_session_record", columnList = "tenant_id, attendance_record_id"),
    @Index(name = "idx_att_session_emp_status", columnList = "tenant_id, employee_id, session_status"),
    @Index(name = "idx_att_session_idempotency", columnList = "tenant_id, employee_id, idempotency_key")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceSession extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attendance_record_id", nullable = false)
    private AttendanceRecord attendanceRecord;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "check_in_time", nullable = false)
    private Instant checkInTime;

    @Column(name = "check_out_time")
    private Instant checkOutTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "check_in_source", nullable = false, length = 20)
    @Builder.Default
    private PunchSource checkInSource = PunchSource.WEB;

    @Enumerated(EnumType.STRING)
    @Column(name = "check_out_source", length = 20)
    private PunchSource checkOutSource;

    @Column(name = "check_in_ip", length = 45)
    private String checkInIp;

    @Column(name = "check_out_ip", length = 45)
    private String checkOutIp;

    @Column(name = "check_in_latitude")
    private Double checkInLatitude;

    @Column(name = "check_in_longitude")
    private Double checkInLongitude;

    @Column(name = "check_out_latitude")
    private Double checkOutLatitude;

    @Column(name = "check_out_longitude")
    private Double checkOutLongitude;

    @Column(name = "worked_minutes", nullable = false)
    @Builder.Default
    private Integer workedMinutes = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "session_status", nullable = false, length = 20)
    @Builder.Default
    private SessionStatus sessionStatus = SessionStatus.OPEN;

    @Column(length = 500)
    private String notes;

    @Column(name = "idempotency_key", length = 100)
    private String idempotencyKey;
}
