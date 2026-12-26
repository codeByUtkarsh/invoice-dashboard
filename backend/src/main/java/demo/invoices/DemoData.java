package demo.invoices;

import demo.invoices.invoice.Invoice;
import demo.invoices.invoice.InvoiceRepository;
import demo.invoices.invoice.InvoiceService;
import demo.invoices.security.AppUser;
import demo.invoices.security.AppUserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Random;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the demo accounts and, on an empty database, made-up invoices. */
@Component
class DemoData implements ApplicationRunner {
    private static final String[] CUSTOMERS = {
        "Blue Fern Studio", "Copper Kettle Cafe", "Northwind Cycles", "Paper Lantern Books",
        "Harbor Point Dental", "Maple & Stone Interiors", "Quiet Orbit Labs", "Sunbeam Bakery"};

    private final AppUserRepository users;
    private final InvoiceRepository invoices;
    private final InvoiceService service;
    private final PasswordEncoder passwords;
    private final JdbcTemplate jdbc;
    private final String viewerPassword;
    private final String adminPassword;
    private final boolean seed;

    DemoData(AppUserRepository users, InvoiceRepository invoices, InvoiceService service,
            PasswordEncoder passwords, JdbcTemplate jdbc,
            @Value("${app.viewer-password}") String viewerPassword,
            @Value("${app.admin-password}") String adminPassword,
            @Value("${app.seed}") boolean seed) {
        this.users = users;
        this.invoices = invoices;
        this.service = service;
        this.passwords = passwords;
        this.jdbc = jdbc;
        this.viewerPassword = viewerPassword;
        this.adminPassword = adminPassword;
        this.seed = seed;
    }

    @Override
    public void run(ApplicationArguments args) {
        account("viewer", viewerPassword, AppUser.Role.VIEWER);
        account("admin", adminPassword, AppUser.Role.ADMIN);
        if (seed && invoices.count() == 0) {
            seedInvoices();
        }
    }

    private void account(String name, String password, AppUser.Role role) {
        if (!password.isBlank() && users.findByUsername(name).isEmpty()) {
            users.save(new AppUser(name, passwords.encode(password), role));
        }
    }

    private void seedInvoices() {
        Random random = new Random(42);
        LocalDate today = LocalDate.now();
        for (int n = 0; n < 48; n++) {
            LocalDate issued = today.minusDays((47 - n) * 4L + 1);
            boolean paid = issued.isBefore(today.minusDays(45)) ? n % 11 != 0 : n % 3 == 0;
            var saved = service.create(new InvoiceService.InvoiceForm(
                    "INV-" + (1001 + n), CUSTOMERS[random.nextInt(CUSTOMERS.length)],
                    BigDecimal.valueOf(150 + random.nextInt(2850)), issued, issued.plusDays(30),
                    paid ? Invoice.Status.PAID : Invoice.Status.PENDING, null), "system");
            if (paid) {
                // Backdate payment so the revenue chart has history.
                LocalDate paidOn = issued.plusDays(5 + random.nextInt(20));
                jdbc.update("update invoice set paid_date = ? where id = ?",
                        paidOn.isAfter(today) ? today : paidOn, saved.getId());
            }
        }
    }
}
