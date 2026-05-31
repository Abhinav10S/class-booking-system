package com.booking.system.service;

import com.booking.system.dto.request.BookOfferingRequest;
import com.booking.system.dto.request.CreateParentRequest;
import com.booking.system.dto.response.BookingResponse;
import com.booking.system.dto.response.OfferingResponse;
import com.booking.system.dto.response.ParentResponse;

import java.util.List;

public interface ParentService {

    ParentResponse registerParent(CreateParentRequest request);

    List<OfferingResponse> getAvailableOfferings(Long parentId);

    BookingResponse bookOffering(Long parentId, BookOfferingRequest request);

    List<BookingResponse> getBookings(Long parentId);
}
