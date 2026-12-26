package demo.invoices.invoice;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
class InvoiceController {
    record PageResult<T>(List<T> items, int page, int totalPages, long total) {}

    private final InvoiceService service;

    InvoiceController(InvoiceService service) {
        this.service = service;
    }

    @GetMapping("/invoices")
    PageResult<Invoice> list(@RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var result = service.search(q, status, page, size);
        return new PageResult<>(result.getContent(), result.getNumber(), result.getTotalPages(), result.getTotalElements());
    }

    @GetMapping("/invoices/{id}")
    Invoice get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping("/invoices")
    @ResponseStatus(HttpStatus.CREATED)
    Invoice create(@Valid @RequestBody InvoiceService.InvoiceForm form, Authentication auth) {
        return service.create(form, auth.getName());
    }

    @PutMapping("/invoices/{id}")
    Invoice update(@PathVariable Long id, @Valid @RequestBody InvoiceService.InvoiceForm form, Authentication auth) {
        return service.update(id, form, auth.getName());
    }

    @GetMapping("/overview")
    InvoiceService.Overview overview() {
        return service.overview();
    }
}
