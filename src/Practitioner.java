import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Doctor or consultant who handles bookings, cost estimates, and treatment courses.
 */
public class Practitioner extends User {
    private final String specialty;
    private final List<Appointment> appointments;       // 0..*
    private final List<TreatmentCourse> managedCourses; // 0..*

    public Practitioner(String id, String name, String contactDetails, String specialty) {
        super(id, name, contactDetails);
        if (specialty == null || specialty.isBlank()) {
            throw new OCLConstraintViolationException("Practitioner specialty must not be empty.");
        }
        this.specialty = specialty;
        this.appointments = new ArrayList<>();
        this.managedCourses = new ArrayList<>();
    }

    public String getSpecialty() { return specialty; }

    public boolean checkAvailability(LocalDateTime dateTime) {
        if (dateTime == null) {
            throw new OCLConstraintViolationException("Date and time cannot be null.");
        }
        for (Appointment appt : appointments) {
            if (appt.getStatus() == AppointmentStatus.CONFIRMED && appt.getDateTime().equals(dateTime)) {
                return false;
            }
        }
        return true;
    }

    public void addAppointment(Appointment appointment) {
        if (appointment == null) {
            throw new OCLConstraintViolationException("Cannot add a null appointment.");
        }
        if (appointment.getStatus() == AppointmentStatus.CONFIRMED) {
            OCLChecker.checkInvNoDoubleBooking(this, appointment.getDateTime());
        }
        appointments.add(appointment);
    }

    public List<Appointment> getAppointments() {
        return Collections.unmodifiableList(appointments);
    }

    public double estimateTreatmentCost(String symptoms) {
        if (symptoms == null || symptoms.isBlank()) {
            return 100.0;
        }
        String lower = symptoms.toLowerCase();
        if (lower.contains("surgery") || lower.contains("fracture")) {
            return 1200.0;
        } else if (lower.contains("vaccine") || lower.contains("check-up")) {
            return 150.0;
        }
        return 300.0;
    }

    public void assignCourse(TreatmentCourse course) {
        if (course == null) {
            throw new OCLConstraintViolationException("Cannot assign a null treatment course.");
        }
        managedCourses.add(course);
    }

    public List<TreatmentCourse> getManagedCourses() {
        return Collections.unmodifiableList(managedCourses);
    }

    @Override
    public String getRole() {
        return "Practitioner";
    }
}
