package demo.invoices.audit;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
public class AuditEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long invoiceId;
    private String invoiceNumber;
    private String action;
    private String changedBy;
    private Instant changedAt;
    private String details;

    protected AuditEntry() {}

    public AuditEntry(Long invoiceId, String invoiceNumber, String action, String changedBy, String details) {
        this.invoiceId = invoiceId;
        this.invoiceNumber = invoiceNumber;
        this.action = action;
        this.changedBy = changedBy;
        this.changedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
        this.details = details;
    }

    public Long getId() { return id; }
    public Long getInvoiceId() { return invoiceId; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public String getAction() { return action; }
    public String getChangedBy() { return changedBy; }
    public Instant getChangedAt() { return changedAt; }
    public String getDetails() { return details; }
}
