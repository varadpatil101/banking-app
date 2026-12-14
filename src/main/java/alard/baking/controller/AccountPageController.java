package alard.baking.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import alard.baking.dto.AccountDto;
import alard.baking.dto.TransactionDto;
import alard.baking.dto.TransferFundDto;
import alard.baking.service.AccountService;

/**
 * Server-rendered pages for the banking application. The existing
 * AccountController remains the REST API at /api/accounts.
 */
@Controller
@RequestMapping("/accounts")
public class AccountPageController {

    private final AccountService accountService;

    public AccountPageController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public String listAccounts(Model model) {
        model.addAttribute("accounts", accountService.getAllAccounts());
        return "accounts";
    }

    @GetMapping("/new")
    public String newAccount() {
        return "create_account";
    }

    @PostMapping
    public String createAccount(@RequestParam String accountHolderName,
                                @RequestParam double balance) {
        accountService.createAccount(new AccountDto(null, accountHolderName, balance));
        return "redirect:/accounts";
    }

    @GetMapping("/{accountId}/view")
    public String viewAccount(@PathVariable Long accountId, Model model) {
        model.addAttribute("account", accountService.getAccountById(accountId));
        List<TransactionDto> transactions = accountService.getAccountTransaction(accountId);
        model.addAttribute("transactions", transactions);
        return "view_account";
    }

    @GetMapping("/{accountId}/delete")
    public String deleteAccount(@PathVariable Long accountId) {
        accountService.deleteAccount(accountId);
        return "redirect:/accounts";
    }

    @PostMapping("/{accountId}/deposit")
    public String deposit(@PathVariable Long accountId, @RequestParam double amount) {
        accountService.deposit(accountId, amount);
        return "redirect:/accounts/" + accountId + "/view";
    }

    @PostMapping("/{accountId}/withdraw")
    public String withdraw(@PathVariable Long accountId, @RequestParam double amount) {
        accountService.withdraw(accountId, amount);
        return "redirect:/accounts/" + accountId + "/view";
    }

    @GetMapping("/transfer")
    public String transferForm(Model model) {
        model.addAttribute("accounts", accountService.getAllAccounts());
        return "transfer_funds";
    }

    @PostMapping("/transfer")
    public String transfer(@RequestParam Long fromAccountId,
                           @RequestParam Long toAccountId,
                           @RequestParam double amount) {
        accountService.transferFunds(new TransferFundDto(fromAccountId, toAccountId, amount));
        return "redirect:/accounts";
    }
}
