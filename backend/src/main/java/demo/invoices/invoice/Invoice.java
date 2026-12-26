package demo.invoices.invoice;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Invoice {
    public enum Status { PENDING, PAID }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String number;
    String customer;
    BigDecimal amount;
    LocalDate issueDate;
    LocalDate dueDate;
    LocalDate paidDate;
    @Enumerated(EnumType.STRING)
    Status status;
    @Version
    Long version;

    public Long getId() { return id; }
    public String getNumber() { return number; }
    public String getCustomer() { return customer; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getPaidDate() { return paidDate; }
    public Status getStatus() { return status; }
    public Long getVersion() { return version; }

    /** Overdue is derived, so it can never go stale in the database. */
    public boolean isOverdue() {
        return status == Status.PENDING && dueDate.isBefore(LocalDate.now());
    }
}
