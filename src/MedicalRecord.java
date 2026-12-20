import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stores a patient's allergies and treatment history.
 */
public class MedicalRecord {
    private final String recordId;
    private final String allergies;
    private final List<String> treatmentHistory;

    public MedicalRecord(String recordId, String allergies) {
        if (recordId == null || recordId.isBlank()) {
            throw new OCLConstraintViolationException("MedicalRecord recordId must not be empty.");
        }
        this.recordId = recordId;
        this.allergies = (allergies == null || allergies.isBlank()) ? "None" : allergies;
        this.treatmentHistory = new ArrayList<>();
    }

    public String getRecordId() { return recordId; }
    public String getAllergies() { return allergies; }

    public List<String> getTreatmentHistory() {
        return Collections.unmodifiableList(treatmentHistory);
    }

    public void addHistoryEntry(String entry) {
        if (entry == null || entry.isBlank()) {
            throw new IllegalArgumentException("History entry must not be null or empty.");
        }
        treatmentHistory.add(entry);
    }

    public String formatHistory() {
        String historyText = treatmentHistory.isEmpty()
                ? "None recorded"
                : String.join("; ", treatmentHistory);
        return "Record ID: " + recordId
                + " | Allergies: " + allergies
                + " | Past Treatments: " + historyText;
    }
}
