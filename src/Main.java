import java.time.LocalDateTime;

/**
 * Sample console runner demonstrating insured and self-pay bookings.
 */
public class Main {
    public static void main(String[] args) {
        LHMPracticeManager manager = new LHMPracticeManager();

        Practitioner drSmith = new Practitioner("PR-01", "Dr. Sarah Smith", "s.smith@lhm.co.uk", "Orthopaedics");
        Practitioner drPatel = new Practitioner("PR-02", "Dr. Arjun Patel", "a.patel@lhm.co.uk", "General Medicine");
        manager.addPractitioner(drSmith);
        manager.addPractitioner(drPatel);

        MedicalRecord rec1 = new MedicalRecord("MR-101", "Penicillin");
        rec1.addHistoryEntry("TC-050: Annual Check-up (2025)");
        Patient p1 = new Patient("PT-01", "James Carter", "james.carter@mail.com", rec1);
        p1.setInsurancePolicy(new InsurancePolicy("BUPA-99421", "Bupa UK", 0.10));

        MedicalRecord rec2 = new MedicalRecord("MR-102", "None");
        Patient p2 = new Patient("PT-02", "Amina Rahman", "amina.rahman@mail.com", rec2);

        manager.registerPatient(p1);
        manager.registerPatient(p2);

        LocalDateTime slot = LocalDateTime.of(2026, 12, 22, 10, 0);

        System.out.println("=== Scenario 1: Insured Patient Booking ===");
        Appointment a1 = manager.requestAppointmentAndInitiateTreatment(
                "PT-01", "Minor knee fracture", slot, 14, true);
        System.out.println("Confirmed: " + a1.getAppointmentId()
                + " | Doctor: " + a1.getPractitioner().getName()
                + " | Status: " + a1.getStatus()
                + " | Total Fee: £" + String.format("%.2f", a1.getTreatmentCourse().getFinalCost()));
        System.out.println(manager.retrieveMedicalHistory("PT-01").formatHistory());

        System.out.println("\n=== Scenario 2: Self-Pay Patient Booking ===");
        Appointment a2 = manager.requestAppointmentAndInitiateTreatment(
                "PT-02", "Flu vaccine", slot, 1, true);
        System.out.println("Confirmed: " + a2.getAppointmentId()
                + " | Doctor: " + a2.getPractitioner().getName()
                + " | Status: " + a2.getStatus()
                + " | Total Fee: £" + String.format("%.2f", a2.getTreatmentCourse().getFinalCost()));
        System.out.println(manager.retrieveMedicalHistory("PT-02").formatHistory());
    }
}
