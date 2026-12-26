package demo.invoices.audit;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class AuditController {
    private final AuditRepository audit;

    AuditController(AuditRepository audit) {
        this.audit = audit;
    }

    @GetMapping("/api/audit")
    List<AuditEntry> latest() {
        return audit.findTop50ByOrderByIdDesc();
    }
}
