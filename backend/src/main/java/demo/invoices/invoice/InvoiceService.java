package demo.invoices.invoice;

import demo.invoices.audit.AuditEntry;
import demo.invoices.audit.AuditRepository;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InvoiceService {
    public record InvoiceForm(
            @NotBlank @Size(max = 20) String number,
            @NotBlank @Size(max = 100) String customer,
            @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount,
            @NotNull LocalDate issueDate,
            @NotNull LocalDate dueDate,
            @NotNull Invoice.Status status,
            Long version) {

        @AssertTrue(message = "must not be before the issue date")
        public boolean isDueDateValid() {
            return issueDate == null || dueDate == null || !dueDate.isBefore(issueDate);
        }
    }

    public record Totals(BigDecimal paid, BigDecimal pending, BigDecimal overdue) {}
    public record Month(String month, BigDecimal revenue) {}
    public record Overview(Totals totals, List<Month> months) {}

    private static final LocalDate MIN = LocalDate.of(1970, 1, 1);
    private static final LocalDate MAX = LocalDate.of(9999, 1, 1);

    private final InvoiceRepository invoices;
    private final AuditRepository audit;

    InvoiceService(InvoiceRepository invoices, AuditRepository audit) {
        this.invoices = invoices;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public Page<Invoice> search(String q, String filter, int page, int size) {
        String like = "%" + q.toLowerCase(Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        LocalDate today = LocalDate.now();
        Invoice.Status status = null;
        LocalDate from = MIN;
        LocalDate before = MAX;
        switch (filter) {
            case "" -> {}
            case "PAID" -> status = Invoice.Status.PAID;
            case "PENDING" -> { status = Invoice.Status.PENDING; from = today; }
            case "OVERDUE" -> { status = Invoice.Status.PENDING; before = today; }
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown status filter");
        }
        var paging = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 100),
                Sort.by(Sort.Order.desc("issueDate"), Sort.Order.desc("id")));
        return invoices.search(like, status, from, before, paging);
    }

    @Transactional(readOnly = true)
    public Invoice get(Long id) {
        return invoices.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice not found"));
    }

    @Transactional
    public Invoice create(InvoiceForm form, String user) {
        Invoice invoice = new Invoice();
        apply(invoice, form);
        invoices.saveAndFlush(invoice);
        record(invoice, "CREATED", user, "Created for " + invoice.customer + ", " + invoice.amount.toPlainString());
        return invoice;
    }

    @Transactional
    public Invoice update(Long id, InvoiceForm form, String user) {
        Invoice invoice = get(id);
        if (!Objects.equals(invoice.version, form.version())) {
            throw new OptimisticLockingFailureException("stale version");
        }
        List<String> changes = new ArrayList<>();
        diff(changes, "number", invoice.number, form.number().trim());
        diff(changes, "customer", invoice.customer, form.customer().trim());
        if (invoice.amount.compareTo(form.amount()) != 0) {
            diff(changes, "amount", invoice.amount.toPlainString(), form.amount().toPlainString());
        }
        diff(changes, "issue date", invoice.issueDate, form.issueDate());
        diff(changes, "due date", invoice.dueDate, form.dueDate());
        diff(changes, "status", invoice.status, form.status());
        if (changes.isEmpty()) {
            return invoice;
        }
        apply(invoice, form);
        invoices.saveAndFlush(invoice);
        record(invoice, "UPDATED", user, String.join("; ", changes));
        return invoice;
    }

    @Transactional(readOnly = true)
    public Overview overview() {
        LocalDate today = LocalDate.now();
        LocalDate firstMonth = today.withDayOfMonth(1).minusMonths(5);
        List<Invoice> recent = invoices.openOrPaidSince(firstMonth);
        BigDecimal pending = sum(recent.stream().filter(i -> i.status == Invoice.Status.PENDING && !i.isOverdue()).toList());
        BigDecimal overdue = sum(recent.stream().filter(Invoice::isOverdue).toList());
        List<Month> months = new ArrayList<>();
        for (int n = 0; n < 6; n++) {
            LocalDate start = firstMonth.plusMonths(n);
            LocalDate end = start.plusMonths(1);
            months.add(new Month(start.toString().substring(0, 7), sum(recent.stream()
                    .filter(i -> i.paidDate != null && !i.paidDate.isBefore(start) && i.paidDate.isBefore(end))
                    .toList())));
        }
        return new Overview(new Totals(invoices.totalPaid(), pending, overdue), months);
    }

    private static BigDecimal sum(List<Invoice> list) {
        return list.stream().map(i -> i.amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static void apply(Invoice invoice, InvoiceForm form) {
        invoice.number = form.number().trim();
        invoice.customer = form.customer().trim();
        invoice.amount = form.amount().setScale(2);
        invoice.issueDate = form.issueDate();
        invoice.dueDate = form.dueDate();
        if (form.status() != Invoice.Status.PAID) {
            invoice.paidDate = null;
        } else if (invoice.paidDate == null) {
            invoice.paidDate = LocalDate.now();
        }
        invoice.status = form.status();
    }

    private static void diff(List<String> changes, String field, Object before, Object after) {
        if (!Objects.equals(before, after)) {
            changes.add(field + ": " + before + " → " + after);
        }
    }

    private void record(Invoice invoice, String action, String user, String details) {
        String trimmed = details.length() > 1000 ? details.substring(0, 1000) : details;
        audit.save(new AuditEntry(invoice.id, invoice.number, action, user, trimmed));
    }
}
