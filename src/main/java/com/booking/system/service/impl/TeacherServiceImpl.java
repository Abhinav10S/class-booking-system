package com.booking.system.service.impl;

import com.booking.system.dto.request.AddSessionRequest;
import com.booking.system.dto.request.BulkAddSessionsRequest;
import com.booking.system.dto.request.CreateOfferingRequest;
import com.booking.system.dto.request.CreateTeacherRequest;
import com.booking.system.dto.response.OfferingResponse;
import com.booking.system.dto.response.SessionResponse;
import com.booking.system.dto.response.TeacherResponse;
import com.booking.system.entity.Course;
import com.booking.system.entity.Offering;
import com.booking.system.entity.Session;
import com.booking.system.entity.Teacher;
import com.booking.system.enums.BookingStatus;
import com.booking.system.exception.InvalidRequestException;
import com.booking.system.exception.ResourceNotFoundException;
import com.booking.system.repository.BookingRepository;
import com.booking.system.repository.CourseRepository;
import com.booking.system.repository.OfferingRepository;
import com.booking.system.repository.SessionRepository;
import com.booking.system.repository.TeacherRepository;
import com.booking.system.service.TeacherService;
import com.booking.system.util.TimezoneUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final OfferingRepository offeringRepository;
    private final SessionRepository sessionRepository;
    private final BookingRepository bookingRepository;

    @Override
    @Transactional
    public TeacherResponse registerTeacher(CreateTeacherRequest request) {
        TimezoneUtil.validate(request.timezone());

        if (teacherRepository.existsByEmail(request.email())) {
            throw new InvalidRequestException("A teacher with email '" + request.email() + "' already exists.");
        }

        Teacher teacher = Teacher.builder()
                .name(request.name())
                .email(request.email())
                .timezone(request.timezone())
                .build();

        return TeacherResponse.of(teacherRepository.save(teacher));
    }

    @Override
    @Transactional
    public OfferingResponse createOffering(Long teacherId, CreateOfferingRequest request) {
        Teacher teacher = findTeacher(teacherId);
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> ResourceNotFoundException.of("Course", request.courseId()));

        Offering offering = Offering.builder()
                .title(request.title())
                .description(request.description())
                .course(course)
                .teacher(teacher)
                .maxCapacity(request.maxCapacity())
                .build();

        Offering saved = offeringRepository.save(offering);
        return OfferingResponse.of(saved, teacher.getTimezone(), 0L);
    }

    @Override
    @Transactional
    public List<SessionResponse> addSessions(
            Long teacherId, Long offeringId, BulkAddSessionsRequest request) {

        Teacher teacher = findTeacher(teacherId);
        Offering offering = findOfferingForTeacher(offeringId, teacherId);

        List<Session> sessions = request.sessions().stream()
                .map(sr -> buildSession(sr, offering, teacher))
                .toList();

        List<Session> saved = sessionRepository.saveAll(sessions);
        return saved.stream()
                .map(s -> SessionResponse.of(s, teacher.getTimezone()))
                .toList();
    }

    @Override
    @Transactional
    public SessionResponse addSession(Long teacherId, Long offeringId, AddSessionRequest request) {
        Teacher teacher = findTeacher(teacherId);
        Offering offering = findOfferingForTeacher(offeringId, teacherId);

        Session session = buildSession(request, offering, teacher);
        Session saved = sessionRepository.save(session);
        return SessionResponse.of(saved, teacher.getTimezone());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OfferingResponse> getTeacherOfferings(Long teacherId) {
        findTeacher(teacherId); // validate existence
        return offeringRepository.findByTeacherIdWithSessions(teacherId).stream()
                .map(o -> {
                    long count = bookingRepository.countByOfferingIdAndStatus(
                            o.getId(), BookingStatus.CONFIRMED
                    );
                    return OfferingResponse.of(o, o.getTeacher().getTimezone(), count);
                })
                .toList();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Teacher findTeacher(Long teacherId) {
        return teacherRepository.findById(teacherId)
                .orElseThrow(() -> ResourceNotFoundException.of("Teacher", teacherId));
    }

    private Offering findOfferingForTeacher(Long offeringId, Long teacherId) {
        Offering offering = offeringRepository.findById(offeringId)
                .orElseThrow(() -> ResourceNotFoundException.of("Offering", offeringId));

        if (!offering.getTeacher().getId().equals(teacherId)) {
            throw new InvalidRequestException(
                    "Offering " + offeringId + " does not belong to teacher " + teacherId
            );
        }
        return offering;
    }

    private Session buildSession(AddSessionRequest req, Offering offering, Teacher teacher) {
        if (!req.startTime().isBefore(req.endTime())) {
            throw new InvalidRequestException(
                    "Session start time must be before end time. Got: " +
                    req.startTime() + " → " + req.endTime()
            );
        }
        return Session.builder()
                .offering(offering)
                .teacher(teacher)
                .startTime(req.startTime())
                .endTime(req.endTime())
                .build();
    }
}
