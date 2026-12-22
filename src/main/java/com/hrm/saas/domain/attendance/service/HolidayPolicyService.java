package com.hrm.saas.domain.attendance.service;

import com.hrm.saas.domain.attendance.dto.request.*;
import com.hrm.saas.domain.attendance.dto.response.*;

import java.util.List;
import java.util.UUID;

public interface HolidayPolicyService {

    List<HolidayCalendarResponse> listCalendars(UUID tenantId);

    HolidayCalendarResponse createCalendar(UUID tenantId, HolidayCalendarRequest request);

    List<HolidayResponse> listHolidays(UUID tenantId, UUID calendarId);

    HolidayResponse createHoliday(UUID tenantId, HolidayRequest request);

    void deleteHoliday(UUID tenantId, UUID holidayId);

    void assignCalendar(UUID tenantId, HolidayAssignmentRequest request);

    List<AttendancePolicyResponse> listAttendancePolicies(UUID tenantId);

    AttendancePolicyResponse createAttendancePolicy(UUID tenantId, AttendancePolicyRequest request);

    AttendancePolicyResponse updateAttendancePolicy(UUID tenantId, UUID policyId, AttendancePolicyRequest request);

    List<OvertimePolicyResponse> listOvertimePolicies(UUID tenantId);

    OvertimePolicyResponse createOvertimePolicy(UUID tenantId, OvertimePolicyRequest request);

    OvertimePolicyResponse updateOvertimePolicy(UUID tenantId, UUID policyId, OvertimePolicyRequest request);
}
