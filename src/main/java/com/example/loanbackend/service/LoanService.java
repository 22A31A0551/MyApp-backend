package com.example.loanbackend.service;

import com.example.loanbackend.exception.ResourceNotFoundException;
import com.example.loanbackend.model.Loan;
import com.example.loanbackend.repository.LoanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class LoanService {

    private static final Logger logger = LoggerFactory.getLogger(LoanService.class);

    private final LoanRepository loanRepository;
    private final EmailService emailService;

    public LoanService(LoanRepository loanRepository, EmailService emailService) {
        this.loanRepository = loanRepository;
        this.emailService = emailService;
    }

    @Transactional
    public Loan saveLoan(Loan loan) {
        loan.setStatus("Active");
        Loan savedLoan = loanRepository.save(loan);

        if (loan.getEmail() != null && !loan.getEmail().isEmpty()) {
            emailService.sendEmail(
                    loan.getEmail(),
                    loan.getName(),
                    loan.getAmount(),
                    loan.getDate()
            );
        }

        return savedLoan;
    }

    @Transactional(readOnly = true)
    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Loan> searchLoans(String name) {
        return loanRepository.findByNameContainingAndStatus(name, "Active");
    }

    @Transactional
    public Loan editLoan(Long id, Loan updatedLoan) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        loan.setName(updatedLoan.getName());
        loan.setPhone(updatedLoan.getPhone());
        loan.setAmount(updatedLoan.getAmount());
        loan.setItem(updatedLoan.getItem());

        return loanRepository.save(loan);
    }

    @Transactional
    public Loan closeLoan(Long id, Loan updatedLoan) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        loan.setStatus("Closed");
        loan.setRepaymentDate(updatedLoan.getRepaymentDate());
        loan.setAmountPaid(updatedLoan.getAmountPaid());

        return loanRepository.save(loan);
    }

    @Transactional
    public void deleteLoan(Long id) {
        loanRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Loan> getExpiringLoans() {
        List<Loan> allLoans = loanRepository.findAll();
        List<Loan> expiringLoans = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Loan loan : allLoans) {
            if (loan.getDate() == null || loan.getStatus() == null) {
                continue;
            }

            try {
                String dateStr = loan.getDate().trim();
                if (dateStr.length() < 10) {
                    logger.warn("Skipping loan id {} due to short date string: '{}'", loan.getId(), dateStr);
                    continue;
                }

                LocalDate loanDate = LocalDate.parse(dateStr.substring(0, 10));
                LocalDate expiryDate = loanDate.plusMonths(11);

                if (!today.isBefore(expiryDate) && "Active".equalsIgnoreCase(loan.getStatus())) {
                    expiringLoans.add(loan);
                }
            } catch (Exception e) {
                logger.warn("Skipping loan id {} due to invalid date '{}': {}", loan.getId(), loan.getDate(), e.getMessage());
            }
        }

        return expiringLoans;
    }

    @Transactional(readOnly = true)
    public void sendReminder(Long id) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        if (loan.getEmail() != null && !loan.getEmail().isEmpty()) {
            emailService.sendReminderEmail(
                    loan.getEmail(),
                    loan.getName(),
                    loan.getAmount()
            );
        }
    }
}
