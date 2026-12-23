package org.krish.learn.servlet;

import java.sql.SQLException;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Spring MVC endpoints showing JSP views alongside JSON responses. */
@Controller
@RequestMapping("/accounts")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /** Server-rendered collection page: GET /spring/accounts */
    @GetMapping
    public String accountList(Model model) throws SQLException {
        model.addAttribute("accounts", accountService.getAccounts());
        return "account/list";
    }

    /** Server-rendered form: GET /spring/accounts/new */
    @GetMapping("/new")
    public String accountForm() {
        return "account/form";
    }

    /** Form binding: POST /spring/accounts */
    @PostMapping
    public String createAccount(
            @RequestParam("customerId") long customerId,
            @RequestParam("accountNumber") String accountNumber,
            @RequestParam("accountType") AccountType accountType,
            @RequestParam("balance") long balance,
            RedirectAttributes redirectAttributes) throws SQLException {
        accountService.insertAccount(new Account(customerId, accountNumber, accountType, balance));
        redirectAttributes.addFlashAttribute("message", "Account created successfully.");
        return "redirect:/spring/accounts";
    }

    /** JSON collection: GET /spring/accounts/api */
    @GetMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<Account> accountsJson() throws SQLException {
        return accountService.getAccounts();
    }

    /** JSON item: GET /spring/accounts/api/123 */
    @GetMapping(value = "/api/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Account> accountJson(@PathVariable("id") long id) throws SQLException {
        Account account = accountService.getAccountById(id);
        return account == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(account);
    }
}
