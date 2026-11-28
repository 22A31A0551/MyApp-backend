package com.example.loanbackend.controller;

import com.example.loanbackend.model.Loan;
import com.example.loanbackend.service.LoanService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    // ✅ CREATE LOAN
    @PostMapping
    public Loan saveLoan(@RequestBody Loan loan) {
        return loanService.saveLoan(loan);
    }

    // ✅ GET ALL LOANS
    @GetMapping
    public List<Loan> getAllLoans() {
        return loanService.getAllLoans();
    }

    // ✅ SEARCH LOANS
    @GetMapping("/search")
    public List<Loan> searchLoans(@RequestParam String name) {
        return loanService.searchLoans(name);
    }

    // ✅ EDIT LOAN
    @PutMapping("/edit/{id}")
    public Loan editLoan(@PathVariable Long id, @RequestBody Loan updatedLoan) {
        return loanService.editLoan(id, updatedLoan);
    }

    // ✅ CLOSE LOAN
    @PutMapping("/close/{id}")
    public Loan closeLoan(@PathVariable Long id, @RequestBody Loan updatedLoan) {
        return loanService.closeLoan(id, updatedLoan);
    }

    // ✅ DELETE LOAN
    @DeleteMapping("/{id}")
    public String deleteLoan(@PathVariable Long id) {
        loanService.deleteLoan(id);
        return "Loan deleted successfully";
    }

    // ✅ EXPIRING LOANS
    @GetMapping("/expiring")
    public List<Loan> getExpiringLoans() {
        return loanService.getExpiringLoans();
    }

    // ✅ SEND REMINDER (CLEAN VERSION)
    @GetMapping("/send-reminder/{id}")
    public ResponseEntity<String> sendReminder(@PathVariable Long id) {
        loanService.sendReminder(id);
        return ResponseEntity.ok("Email sent successfully");
    }
}
