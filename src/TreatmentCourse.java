import java.time.LocalDate;

/**
 * Tracks a treatment course linked to a Patient's MedicalRecord.
 */
public class TreatmentCourse {
    private final String treatmentId;
    private final LocalDate startDate;
    private double estimatedCost;
    private double finalCost;
    private int durationDays;
    private TreatmentStatus status;
    private final MedicalRecord medicalRecord;
    private Practitioner practitioner;

    public TreatmentCourse(String treatmentId, LocalDate startDate, MedicalRecord medicalRecord, int durationDays) {
        if (treatmentId == null || treatmentId.isBlank()) {
            throw new OCLConstraintViolationException("TreatmentCourse id must not be empty.");
        }
        if (startDate == null) {
            throw new OCLConstraintViolationException("TreatmentCourse startDate must not be null.");
        }
        if (medicalRecord == null) {
            throw new OCLConstraintViolationException("TreatmentCourse must reference a MedicalRecord.");
        }
        if (durationDays <= 0) {
            throw new OCLConstraintViolationException("Duration must be greater than 0 days.");
        }
        this.treatmentId = treatmentId;
        this.startDate = startDate;
        this.medicalRecord = medicalRecord;
        this.durationDays = durationDays;
        this.status = TreatmentStatus.INITIATED;
        this.estimatedCost = 0.0;
        this.finalCost = 0.0;
    }

    public String getTreatmentId() { return treatmentId; }
    public LocalDate getStartDate() { return startDate; }
    public double getEstimatedCost() { return estimatedCost; }
    public double getFinalCost() { return finalCost; }
    public int getDurationDays() { return durationDays; }
    public TreatmentStatus getStatus() { return status; }
    public MedicalRecord getMedicalRecord() { return medicalRecord; }
    public Practitioner getPractitioner() { return practitioner; }

    public void setPractitioner(Practitioner practitioner) {
        if (practitioner == null) {
            throw new OCLConstraintViolationException("Practitioner cannot be null.");
        }
        this.practitioner = practitioner;
    }

    public void setEstimatedCost(double estimatedCost) {
        if (estimatedCost < 0.0) {
            throw new OCLConstraintViolationException("Estimated cost cannot be negative.");
        }
        this.estimatedCost = estimatedCost;
    }

    public double calculateFinalCost(double surchargeAmount) {
        if (surchargeAmount < 0.0) {
            throw new OCLConstraintViolationException("Surcharge cannot be negative.");
        }
        this.finalCost = Math.round((this.estimatedCost + surchargeAmount) * 100.0) / 100.0;
        return this.finalCost;
    }

    public void updateDuration(int newDurationDays) {
        if (newDurationDays <= 0) {
            throw new OCLConstraintViolationException("New duration must be positive.");
        }
        this.durationDays = newDurationDays;
    }

    public void setStatus(TreatmentStatus status) {
        if (status == null) {
            throw new OCLConstraintViolationException("Treatment status cannot be null.");
        }
        this.status = status;
    }
}
