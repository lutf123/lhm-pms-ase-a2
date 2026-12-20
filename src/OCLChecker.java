import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Runtime checks for the OCL preconditions, invariants, and postconditions
 * of Request Appointment and Initiate Treatment.
 */
public class OCLChecker {

    public static void checkPrePatientRegistered(Map<String, Patient> patients, String patientId) {
        if (patientId == null || !patients.containsKey(patientId)) {
            throw new OCLConstraintViolationException(
                "Precondition failed (PatientMustBeRegistered): Patient ID '" + patientId + "' is not registered.");
        }
    }

    public static void checkPreValidDuration(int estimatedDays) {
        if (estimatedDays <= 0) {
            throw new OCLConstraintViolationException(
                "Precondition failed (ValidDurationInput): Duration must be greater than 0 days.");
        }
    }

    public static void checkPreAvailablePractitioner(List<Practitioner> practitioners, LocalDateTime dateTime) {
        if (dateTime == null) {
            throw new OCLConstraintViolationException(
                "Precondition failed (AvailablePractitionerExists): Date and time cannot be null.");
        }
        boolean anyFree = false;
        for (Practitioner p : practitioners) {
            if (p.checkAvailability(dateTime)) {
                anyFree = true;
                break;
            }
        }
        if (!anyFree) {
            throw new OCLConstraintViolationException(
                "Precondition failed (AvailablePractitionerExists): No practitioner available at " + dateTime);
        }
    }

    public static void checkPrePatientAgrees(CostAgreement agreement) {
        if (agreement == null || !agreement.isAccepted()) {
            throw new OCLConstraintViolationException(
                "Precondition failed (PatientAgrees): Patient has not accepted the cost agreement.");
        }
    }

    public static void checkInvNoDoubleBooking(Practitioner practitioner, LocalDateTime dateTime) {
        if (practitioner == null || dateTime == null) {
            throw new OCLConstraintViolationException(
                "Invariant failed (NoDoubleBooking): Practitioner and date/time must not be null.");
        }
        for (Appointment a : practitioner.getAppointments()) {
            if (a.getStatus() == AppointmentStatus.CONFIRMED && a.getDateTime().equals(dateTime)) {
                throw new OCLConstraintViolationException(
                    "Invariant failed (NoDoubleBooking): Practitioner " + practitioner.getName()
                    + " already has a CONFIRMED appointment at " + dateTime);
            }
        }
    }

    public static void checkPostAppointmentConfirmed(Appointment appointment) {
        if (appointment == null
                || appointment.getStatus() != AppointmentStatus.CONFIRMED
                || appointment.getTreatmentCourse().getStatus() != TreatmentStatus.ACTIVE) {
            throw new OCLConstraintViolationException(
                "Postcondition failed (AppointmentCreatedAndConfirmed): Appointment must be CONFIRMED and course ACTIVE.");
        }
    }

    public static void checkPostHistoryUpdated(int historySizeBefore, MedicalRecord record) {
        if (record == null || record.getTreatmentHistory().size() <= historySizeBefore) {
            throw new OCLConstraintViolationException(
                "Postcondition failed (MedicalHistoryUpdated): Medical record history was not updated.");
        }
    }

    public static void checkPostFinalCostIncludesSurcharge(Appointment appointment) {
        if (appointment == null) {
            throw new OCLConstraintViolationException(
                "Postcondition failed (FinalCostIncludesInsuranceSurcharge): Appointment cannot be null.");
        }
        TreatmentCourse course = appointment.getTreatmentCourse();
        Patient patient = appointment.getPatient();
        double expected = course.getEstimatedCost();
        if (patient.hasInsurance()) {
            expected += patient.getInsurancePolicy().calculateSurcharge(course.getEstimatedCost());
        }
        expected = Math.round(expected * 100.0) / 100.0;
        if (Math.abs(course.getFinalCost() - expected) > 0.001) {
            throw new OCLConstraintViolationException(
                "Postcondition failed (FinalCostIncludesInsuranceSurcharge): Expected £"
                + expected + " but got £" + course.getFinalCost());
        }
    }
}
