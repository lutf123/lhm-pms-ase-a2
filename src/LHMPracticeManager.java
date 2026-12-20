import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Controller for Request Appointment and Initiate Treatment.
 * Checks all preconditions before creating or updating any objects.
 */
public class LHMPracticeManager {
    private static final Logger LOGGER = Logger.getLogger(LHMPracticeManager.class.getName());

    private final Map<String, Patient> patients = new HashMap<>();
    private final List<Practitioner> practitioners = new ArrayList<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private int courseCounter = 100;
    private int appointmentCounter = 500;

    public void registerPatient(Patient patient) {
        if (patient == null) {
            throw new OCLConstraintViolationException("Patient cannot be null.");
        }
        if (patients.containsKey(patient.getId())) {
            throw new OCLConstraintViolationException("Duplicate patient ID: " + patient.getId());
        }
        patients.put(patient.getId(), patient);
    }

    public void addPractitioner(Practitioner practitioner) {
        if (practitioner == null) {
            throw new OCLConstraintViolationException("Practitioner cannot be null.");
        }
        practitioners.add(practitioner);
    }

    public MedicalRecord retrieveMedicalHistory(String patientId) {
        OCLChecker.checkPrePatientRegistered(patients, patientId);
        return patients.get(patientId).getMedicalRecord();
    }

    public Appointment requestAppointmentAndInitiateTreatment(
            String patientId, String symptoms, LocalDateTime requestedDateTime,
            int estimatedDays, boolean patientAcceptsCost) {

        // Step 1: check preconditions before creating any state
        OCLChecker.checkPrePatientRegistered(patients, patientId);
        OCLChecker.checkPreValidDuration(estimatedDays);
        OCLChecker.checkPreAvailablePractitioner(practitioners, requestedDateTime);

        Patient patient = patients.get(patientId);
        MedicalRecord record = patient.getMedicalRecord();
        int historySizeBefore = record.getTreatmentHistory().size();

        Practitioner assigned = null;
        for (Practitioner p : practitioners) {
            if (p.checkAvailability(requestedDateTime)) {
                assigned = p;
                break;
            }
        }
        if (assigned == null) {
            throw new OCLConstraintViolationException(
                "Precondition failed (AvailablePractitionerExists): No practitioner available at " + requestedDateTime);
        }

        // Work out the cost and check consent before saving anything
        double baseEstimate = assigned.estimateTreatmentCost(symptoms);
        double surcharge = patient.hasInsurance()
                ? patient.getInsurancePolicy().calculateSurcharge(baseEstimate)
                : 0.0;

        CostAgreement agreement = patient.reviewCostEstimate(baseEstimate, surcharge, patientAcceptsCost);
        OCLChecker.checkPrePatientAgrees(agreement);

        // Step 2: create and link objects now that validation has passed
        String courseId = "TC-" + (++courseCounter);
        TreatmentCourse course = new TreatmentCourse(courseId, requestedDateTime.toLocalDate(), record, estimatedDays);
        course.setPractitioner(assigned);
        course.setEstimatedCost(baseEstimate);
        double totalFee = course.calculateFinalCost(surcharge);

        Payment payment = patient.hasInsurance()
                ? new InsurancePayment(new InsuranceClaimProcessor(patient.getInsurancePolicy().getPolicyNumber()))
                : new SelfPayment(new CreditCardProcessor());

        String apptId = "APT-" + (++appointmentCounter);
        Appointment appointment = new Appointment(apptId, requestedDateTime, patient, assigned, course);
        appointment.confirmAppointment();

        assigned.assignCourse(course);
        assigned.addAppointment(appointment);
        patient.addAppointment(appointment);
        appointments.add(appointment);
        record.addHistoryEntry(courseId + ": " + symptoms + " (Status: " + course.getStatus()
                + ", Total: £" + String.format("%.2f", totalFee) + ")");

        String receipt = payment.makePayment(totalFee);
        LOGGER.info(receipt);

        // Step 3: verify postconditions
        OCLChecker.checkPostAppointmentConfirmed(appointment);
        OCLChecker.checkPostHistoryUpdated(historySizeBefore, record);
        OCLChecker.checkPostFinalCostIncludesSurcharge(appointment);

        return appointment;
    }

    public List<Appointment> getAppointments() {
        return Collections.unmodifiableList(appointments);
    }

    public List<Practitioner> getPractitioners() {
        return Collections.unmodifiableList(practitioners);
    }
}
