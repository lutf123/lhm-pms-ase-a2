import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 25 JUnit 5 tests covering booking flows, OCLChecker methods,
 * edge cases, and rollback safety when validation fails.
 */
public class LHMSystemTest {
    private LHMPracticeManager manager;
    private Practitioner drSmith;
    private Practitioner drPatel;
    private Patient insuredPatient;
    private Patient selfPayPatient;
    private LocalDateTime testSlot;

    @BeforeEach
    void setUp() {
        manager = new LHMPracticeManager();
        drSmith = new Practitioner("PR-01", "Dr. Sarah Smith", "s.smith@lhm.co.uk", "Orthopaedics");
        drPatel = new Practitioner("PR-02", "Dr. Arjun Patel", "a.patel@lhm.co.uk", "General Medicine");
        manager.addPractitioner(drSmith);
        manager.addPractitioner(drPatel);

        insuredPatient = new Patient("PT-01", "James Carter", "j@mail.com",
                new MedicalRecord("MR-101", "Penicillin"));
        insuredPatient.setInsurancePolicy(new InsurancePolicy("BUPA-99421", "Bupa UK", 0.10));

        selfPayPatient = new Patient("PT-02", "Amina Rahman", "a@mail.com",
                new MedicalRecord("MR-102", "None"));

        manager.registerPatient(insuredPatient);
        manager.registerPatient(selfPayPatient);
        testSlot = LocalDateTime.of(2026, 12, 23, 11, 0);
    }

    @Test
    void testInsuredBookingCalculatesSurchargeAndConfirms() {
        Appointment appt = manager.requestAppointmentAndInitiateTreatment(
                "PT-01", "Minor knee fracture", testSlot, 14, true);
        assertEquals(AppointmentStatus.CONFIRMED, appt.getStatus());
        assertEquals(TreatmentStatus.ACTIVE, appt.getTreatmentCourse().getStatus());
        assertEquals(1320.0, appt.getTreatmentCourse().getFinalCost(), 0.01);
        assertEquals(1, insuredPatient.getMedicalRecord().getTreatmentHistory().size());
    }

    @Test
    void testSelfPayBookingNoSurcharge() {
        Appointment appt = manager.requestAppointmentAndInitiateTreatment(
                "PT-02", "Flu vaccine", testSlot, 1, true);
        assertEquals(AppointmentStatus.CONFIRMED, appt.getStatus());
        assertEquals(150.0, appt.getTreatmentCourse().getFinalCost(), 0.01);
    }

    @Test
    void testUnregisteredPatientThrowsOCLViolation() {
        assertThrows(OCLConstraintViolationException.class, () ->
            manager.requestAppointmentAndInitiateTreatment("PT-99", "Check-up", testSlot, 1, true));
    }

    @Test
    void testAllPractitionersBookedThrowsOCLViolation() {
        manager.requestAppointmentAndInitiateTreatment("PT-01", "Fracture", testSlot, 7, true);
        manager.requestAppointmentAndInitiateTreatment("PT-02", "Vaccine", testSlot, 1, true);
        Patient p3 = new Patient("PT-03", "Ali Khan", "ali@mail.com", new MedicalRecord("MR-103", "None"));
        manager.registerPatient(p3);

        assertThrows(OCLConstraintViolationException.class, () ->
            manager.requestAppointmentAndInitiateTreatment("PT-03", "Check-up", testSlot, 1, true));
    }

    @Test
    void testNoDoubleBookingDirect() {
        TreatmentCourse tc1 = new TreatmentCourse("TC-1", LocalDate.now(), insuredPatient.getMedicalRecord(), 5);
        Appointment a1 = new Appointment("A-1", testSlot, insuredPatient, drSmith, tc1);
        a1.confirmAppointment();
        drSmith.addAppointment(a1);

        TreatmentCourse tc2 = new TreatmentCourse("TC-2", LocalDate.now(), selfPayPatient.getMedicalRecord(), 3);
        Appointment a2 = new Appointment("A-2", testSlot, selfPayPatient, drSmith, tc2);
        drSmith.addAppointment(a2); // added while PENDING

        assertThrows(OCLConstraintViolationException.class, a2::confirmAppointment);
    }

    @Test
    void testCancelledAppointmentDoesNotBlockSlot() {
        TreatmentCourse tc1 = new TreatmentCourse("TC-C1", LocalDate.now(), insuredPatient.getMedicalRecord(), 2);
        Appointment a1 = new Appointment("A-C1", testSlot, insuredPatient, drSmith, tc1);
        a1.cancelAppointment();
        drSmith.addAppointment(a1);
        assertTrue(drSmith.checkAvailability(testSlot));
    }

    @Test
    void testNoPartialStateOnValidationFailure() {
        assertThrows(OCLConstraintViolationException.class, () ->
            manager.requestAppointmentAndInitiateTreatment("PT-02", "Check-up", testSlot, 1, false));
        assertTrue(manager.getAppointments().isEmpty());
        assertTrue(selfPayPatient.getAppointments().isEmpty());
        assertTrue(selfPayPatient.getMedicalRecord().getTreatmentHistory().isEmpty());
        assertTrue(drSmith.checkAvailability(testSlot));
    }

    @Test
    void testNegativeDurationRejected() {
        assertThrows(OCLConstraintViolationException.class, () ->
            new TreatmentCourse("TC-BAD", LocalDate.now(), selfPayPatient.getMedicalRecord(), -2));
    }

    @Test
    void testNegativeEstimatedCostRejected() {
        TreatmentCourse tc = new TreatmentCourse("TC-10", LocalDate.now(), selfPayPatient.getMedicalRecord(), 3);
        assertThrows(OCLConstraintViolationException.class, () -> tc.setEstimatedCost(-50.0));
    }

    @Test
    void testNegativeSurchargeRejected() {
        TreatmentCourse tc = new TreatmentCourse("TC-11", LocalDate.now(), selfPayPatient.getMedicalRecord(), 3);
        tc.setEstimatedCost(100.0);
        assertThrows(OCLConstraintViolationException.class, () -> tc.calculateFinalCost(-10.0));
    }

    @Test
    void testInvalidInsuranceSurchargeRateRejected() {
        assertThrows(OCLConstraintViolationException.class, () ->
            new InsurancePolicy("BAD-01", "TestInsurer", 1.5));
    }

    @Test
    void testPatientMustAgreeToCost() {
        assertThrows(OCLConstraintViolationException.class, () ->
            manager.requestAppointmentAndInitiateTreatment("PT-02", "Check-up", testSlot, 1, false));
    }

    @Test
    void testMedicalRecordNullAllergyDefaultsToNone() {
        MedicalRecord rec = new MedicalRecord("MR-900", null);
        assertEquals("None", rec.getAllergies());
        assertTrue(rec.formatHistory().contains("None recorded"));
    }

    @Test
    void testMedicalRecordBlankEntryRejected() {
        MedicalRecord rec = new MedicalRecord("MR-901", "Latex");
        assertThrows(IllegalArgumentException.class, () -> rec.addHistoryEntry("   "));
    }

    @Test
    void testPractitionerBlankSymptomsReturnsDefaultFee() {
        assertEquals(100.0, drSmith.estimateTreatmentCost("  "), 0.01);
    }

    @Test
    void testPrePatientRegisteredPassAndFail() {
        Map<String, Patient> map = new HashMap<>();
        map.put("PT-01", insuredPatient);
        assertDoesNotThrow(() -> OCLChecker.checkPrePatientRegistered(map, "PT-01"));
        assertThrows(OCLConstraintViolationException.class, () -> OCLChecker.checkPrePatientRegistered(map, "PT-99"));
    }

    @Test
    void testPreValidDurationPassAndFail() {
        assertDoesNotThrow(() -> OCLChecker.checkPreValidDuration(7));
        assertThrows(OCLConstraintViolationException.class, () -> OCLChecker.checkPreValidDuration(0));
    }

    @Test
    void testPreAvailablePractitionerPassAndFail() {
        assertDoesNotThrow(() -> OCLChecker.checkPreAvailablePractitioner(Collections.singletonList(drSmith), testSlot));
        TreatmentCourse tc = new TreatmentCourse("TC-1", LocalDate.now(), insuredPatient.getMedicalRecord(), 2);
        Appointment a = new Appointment("A-1", testSlot, insuredPatient, drSmith, tc);
        a.confirmAppointment();
        drSmith.addAppointment(a);
        assertThrows(OCLConstraintViolationException.class, () ->
            OCLChecker.checkPreAvailablePractitioner(Collections.singletonList(drSmith), testSlot));
    }

    @Test
    void testPrePatientAgreesPassAndFail() {
        CostAgreement accepted = new CostAgreement(100.0, 10.0, true);
        CostAgreement rejected = new CostAgreement(100.0, 10.0, false);
        assertDoesNotThrow(() -> OCLChecker.checkPrePatientAgrees(accepted));
        assertThrows(OCLConstraintViolationException.class, () -> OCLChecker.checkPrePatientAgrees(rejected));
    }

    @Test
    void testInvNoDoubleBookingPassAndFail() {
        assertDoesNotThrow(() -> OCLChecker.checkInvNoDoubleBooking(drSmith, testSlot));
        TreatmentCourse tc = new TreatmentCourse("TC-1", LocalDate.now(), insuredPatient.getMedicalRecord(), 2);
        Appointment a = new Appointment("A-1", testSlot, insuredPatient, drSmith, tc);
        a.confirmAppointment();
        drSmith.addAppointment(a);
        assertThrows(OCLConstraintViolationException.class, () -> OCLChecker.checkInvNoDoubleBooking(drSmith, testSlot));
    }

    @Test
    void testPostAppointmentConfirmedPassAndFail() {
        TreatmentCourse tc = new TreatmentCourse("TC-1", LocalDate.now(), insuredPatient.getMedicalRecord(), 2);
        Appointment a = new Appointment("A-1", testSlot, insuredPatient, drSmith, tc);
        assertThrows(OCLConstraintViolationException.class, () -> OCLChecker.checkPostAppointmentConfirmed(a));
        a.confirmAppointment();
        assertDoesNotThrow(() -> OCLChecker.checkPostAppointmentConfirmed(a));
    }

    @Test
    void testPostHistoryUpdatedPassAndFail() {
        MedicalRecord rec = new MedicalRecord("MR-55", "None");
        assertThrows(OCLConstraintViolationException.class, () -> OCLChecker.checkPostHistoryUpdated(0, rec));
        rec.addHistoryEntry("TC-55: Check-up");
        assertDoesNotThrow(() -> OCLChecker.checkPostHistoryUpdated(0, rec));
    }

    @Test
    void testPostFinalCostIncludesSurchargePassAndFail() {
        TreatmentCourse tc = new TreatmentCourse("TC-9", LocalDate.now(), insuredPatient.getMedicalRecord(), 5);
        tc.setEstimatedCost(1000.0);
        tc.calculateFinalCost(100.0); // matches 10% Bupa surcharge
        Appointment a = new Appointment("A-9", testSlot, insuredPatient, drSmith, tc);
        assertDoesNotThrow(() -> OCLChecker.checkPostFinalCostIncludesSurcharge(a));

        tc.calculateFinalCost(0.0); // intentionally wrong
        assertThrows(OCLConstraintViolationException.class, () -> OCLChecker.checkPostFinalCostIncludesSurcharge(a));
    }

    @Test
    void testPostFinalCostWithoutSurchargePassAndFail() {
        TreatmentCourse tc = new TreatmentCourse("TC-12", LocalDate.now(), selfPayPatient.getMedicalRecord(), 1);
        tc.setEstimatedCost(150.0);
        tc.calculateFinalCost(0.0);
        Appointment a = new Appointment("A-12", testSlot, selfPayPatient, drPatel, tc);
        assertDoesNotThrow(() -> OCLChecker.checkPostFinalCostIncludesSurcharge(a));

        tc.calculateFinalCost(25.0); // unexpected surcharge on self-pay
        assertThrows(OCLConstraintViolationException.class, () -> OCLChecker.checkPostFinalCostIncludesSurcharge(a));
    }

    @Test
    void testBridgePatternPolymorphicProcessors() {
        Payment selfPay = new SelfPayment(new CreditCardProcessor());
        Payment insPay = new InsurancePayment(new InsuranceClaimProcessor("BUPA-99421"));
        assertTrue(selfPay.makePayment(150.0).contains("SelfPayment"));
        assertTrue(insPay.makePayment(1320.0).contains("InsuranceClaimProcessor"));
    }
}
