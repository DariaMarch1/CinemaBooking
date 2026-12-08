
package org.example.service;

import org.example.model.Booking;
import org.example.model.Screening;
import org.example.model.Seat;
import org.example.storage.BookingStorage;
import org.example.storage.ScreeningStorage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BookingService {

    private static final int ROWS = 8;
    private static final int SEATS_PER_ROW = 10;

    private final BookingStorage bookingStorage;
    private final ScreeningStorage screeningStorage;

    public BookingService() {
        this.bookingStorage = new BookingStorage();
        this.screeningStorage = new ScreeningStorage();
    }

    public List<Seat> getSeatsForScreening(int screeningId)
            throws IOException {

        List<Screening> screenings = screeningStorage.readAll();

        Screening screening = screenings.stream()
                .filter(s -> s.getId() == screeningId)
                .findFirst()
                .orElse(null);

        if (screening == null) {
            throw new IllegalArgumentException("Сеанс не найден");
        }

        List<Booking> bookings = bookingStorage.readAll();

        List<Seat> seats = new ArrayList<>();

        int seatId = 1;

        for (int row = 1; row <= ROWS; row++) {

            for (int number = 1; number <= SEATS_PER_ROW; number++) {

                final int currentSeatId = seatId;

                boolean booked = bookings.stream()
                        .filter(b -> b.getScreeningId() == screeningId)
                        .anyMatch(b -> b.getSeatIds().contains(currentSeatId));

                seats.add(
                        new Seat(seatId, screeningId, row, number, booked)
                );

                seatId++;
            }
        }

        return seats;
    }

    // Создание одной брони сразу на несколько мест
    public Booking createBooking(int screeningId, List<Integer> seatIds)
            throws IOException {

        if (seatIds == null || seatIds.isEmpty()) {
            throw new IllegalArgumentException("Выберите хотя бы одно место");
        }

        List<Seat> seats = getSeatsForScreening(screeningId);

        for (Integer seatId : seatIds) {

            if (seatId == null) {
                throw new IllegalArgumentException("Некорректное место");
            }

            Seat selectedSeat = seats.stream()
                    .filter(seat -> seat.getId() == seatId)
                    .findFirst()
                    .orElse(null);

            if (selectedSeat == null) {
                throw new IllegalArgumentException("Место не найдено");
            }

            if (selectedSeat.isBooked()) {
                throw new IllegalArgumentException("Одно из выбранных мест уже занято");
            }
        }

        // Не допускаем повторения одного места в покупке
        List<Integer> uniqueSeatIds = new ArrayList<>(seatIds);

        if (uniqueSeatIds.size() != seatIds.size()) {
            throw new IllegalArgumentException("Место выбрано несколько раз");
        }

        List<Booking> bookings = bookingStorage.readAll();

        int newId = bookings.stream()
                .mapToInt(Booking::getId)
                .max()
                .orElse(0) + 1;

        Booking booking = new Booking(
                newId,
                screeningId,
                uniqueSeatIds,
                LocalDateTime.now()
        );

        bookings.add(booking);

        bookingStorage.writeAll(bookings);

        return booking;
    }

    public List<Booking> getAllBookings() throws IOException {
        return bookingStorage.readAll();
    }

    // Отмена всей брони вместе со всеми её местами
    public boolean cancelBooking(int bookingId) throws IOException {

        List<Booking> bookings = bookingStorage.readAll();

        boolean removed = bookings.removeIf(
                booking -> booking.getId() == bookingId
        );

        if (removed) {
            bookingStorage.writeAll(bookings);
        }

        return removed;
    }
}
