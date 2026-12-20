import java.time.LocalDateTime;

/**
 * Links a Patient, Practitioner, and TreatmentCourse at a scheduled date and time.
 */
public class Appointment {
    private final String appointmentId;
    private final LocalDateTime dateTime;
    private AppointmentStatus status;
    private final Patient patient;
    private final Practitioner practitioner;
    private final TreatmentCourse treatmentCourse;

    public Appointment(String appointmentId, LocalDateTime dateTime, Patient patient,
                       Practitioner practitioner, TreatmentCourse treatmentCourse) {
        if (appointmentId == null || appointmentId.isBlank()) {
            throw new OCLConstraintViolationException("Appointment id must not be empty.");
        }
        if (dateTime == null) {
            throw new OCLConstraintViolationException("Appointment date and time must not be null.");
        }
        if (patient == null || practitioner == null || treatmentCourse == null) {
            throw new OCLConstraintViolationException(
                "Appointment must link a Patient, Practitioner, and TreatmentCourse.");
        }
        this.appointmentId = appointmentId;
        this.dateTime = dateTime;
        this.patient = patient;
        this.practitioner = practitioner;
        this.treatmentCourse = treatmentCourse;
        this.status = AppointmentStatus.PENDING;
    }

    public String getAppointmentId() { return appointmentId; }
    public LocalDateTime getDateTime() { return dateTime; }
    public AppointmentStatus getStatus() { return status; }
    public Patient getPatient() { return patient; }
    public Practitioner getPractitioner() { return practitioner; }
    public TreatmentCourse getTreatmentCourse() { return treatmentCourse; }

    public void confirmAppointment() {
        if (this.status == AppointmentStatus.CONFIRMED) {
            return;
        }
        OCLChecker.checkInvNoDoubleBooking(this.practitioner, this.dateTime);
        this.status = AppointmentStatus.CONFIRMED;
        this.treatmentCourse.setStatus(TreatmentStatus.ACTIVE);
    }

    public void cancelAppointment() {
        this.status = AppointmentStatus.CANCELLED;
        this.treatmentCourse.setStatus(TreatmentStatus.CANCELLED);
    }
}
