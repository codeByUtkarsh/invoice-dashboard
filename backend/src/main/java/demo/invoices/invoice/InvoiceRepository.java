package demo.invoices.invoice;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    /** dueFrom and dueBefore let one query serve both the "pending" and "overdue" filters. */
    @Query("""
            select i from Invoice i
            where (lower(i.customer) like :q escape '!' or lower(i.number) like :q escape '!')
              and (:status is null or i.status = :status)
              and i.dueDate >= :dueFrom and i.dueDate < :dueBefore
            """)
    Page<Invoice> search(@Param("q") String q, @Param("status") Invoice.Status status,
            @Param("dueFrom") LocalDate dueFrom, @Param("dueBefore") LocalDate dueBefore, Pageable page);

    @Query("select i from Invoice i where i.status = demo.invoices.invoice.Invoice.Status.PENDING or i.paidDate >= :since")
    List<Invoice> openOrPaidSince(@Param("since") LocalDate since);

    @Query("select coalesce(sum(i.amount), 0) from Invoice i where i.status = demo.invoices.invoice.Invoice.Status.PAID")
    java.math.BigDecimal totalPaid();
}
