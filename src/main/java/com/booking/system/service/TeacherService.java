package com.booking.system.service;

import com.booking.system.dto.request.AddSessionRequest;
import com.booking.system.dto.request.BulkAddSessionsRequest;
import com.booking.system.dto.request.CreateOfferingRequest;
import com.booking.system.dto.request.CreateTeacherRequest;
import com.booking.system.dto.response.OfferingResponse;
import com.booking.system.dto.response.SessionResponse;
import com.booking.system.dto.response.TeacherResponse;

import java.util.List;

public interface TeacherService {

    TeacherResponse registerTeacher(CreateTeacherRequest request);

    OfferingResponse createOffering(Long teacherId, CreateOfferingRequest request);

    List<SessionResponse> addSessions(Long teacherId, Long offeringId, BulkAddSessionsRequest request);

    SessionResponse addSession(Long teacherId, Long offeringId, AddSessionRequest request);

    List<OfferingResponse> getTeacherOfferings(Long teacherId);
}
