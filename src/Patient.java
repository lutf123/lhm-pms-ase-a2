import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Registered LHM patient who requests appointments and reviews treatment costs.
 */
public class Patient extends User {
    private final MedicalRecord medicalRecord;     // 1..1 mandatory
    private InsurancePolicy insurancePolicy;       // 0..1 optional
    private final List<Appointment> appointments;  // 0..*

    public Patient(String id, String name, String contactDetails, MedicalRecord medicalRecord) {
        super(id, name, contactDetails);
        if (medicalRecord == null) {
            throw new OCLConstraintViolationException("Patient must own a MedicalRecord (1..1).");
        }
        this.medicalRecord = medicalRecord;
        this.appointments = new ArrayList<>();
    }

    public MedicalRecord getMedicalRecord() { return medicalRecord; }
    public InsurancePolicy getInsurancePolicy() { return insurancePolicy; }
    public void setInsurancePolicy(InsurancePolicy insurancePolicy) { this.insurancePolicy = insurancePolicy; }
    public boolean hasInsurance() { return insurancePolicy != null; }

    public List<Appointment> getAppointments() {
        return Collections.unmodifiableList(appointments);
    }

    public void addAppointment(Appointment appointment) {
        if (appointment == null) {
            throw new OCLConstraintViolationException("Cannot add a null appointment.");
        }
        appointments.add(appointment);
    }

    public CostAgreement reviewCostEstimate(double baseEstimate, double surcharge, boolean accept) {
        return new CostAgreement(baseEstimate, surcharge, accept);
    }

    @Override
    public String getRole() {
        return "Patient";
    }
}
