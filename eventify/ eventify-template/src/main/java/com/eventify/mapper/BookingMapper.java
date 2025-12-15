package com.eventify.mapper;

import com.eventify.dto.booking.BookingResponse;
import com.eventify.entity.Booking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", uses = {EventMapper.class})
public interface BookingMapper {
    BookingMapper INSTANCE = Mappers.getMapper(BookingMapper.class);

    @Mapping(source = "event", target = "event")
    @Mapping(source = "customerEmail", target = "customerEmail")
    @Mapping(source = "ticketCount", target = "ticketCount")
    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "expiryTime", target = "expiryTime")
    @Mapping(source = "confirmed", target = "confirmed")
    @Mapping(source = "timezone", target = "timezone")
    BookingResponse toDto(Booking booking);
}
