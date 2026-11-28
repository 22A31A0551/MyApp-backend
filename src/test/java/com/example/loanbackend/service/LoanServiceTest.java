package com.example.loanbackend.service;

import com.example.loanbackend.exception.ResourceNotFoundException;
import com.example.loanbackend.model.Loan;
import com.example.loanbackend.repository.LoanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private LoanService loanService;

    private Loan sampleLoan;

    @BeforeEach
    void setUp() {
        sampleLoan = new Loan();
        sampleLoan.setName("Ravi");
        sampleLoan.setPhone("9876543210");
        sampleLoan.setEmail("ravi@example.com");
        sampleLoan.setAmount("50000");
        sampleLoan.setItem("Gold Ring");
        sampleLoan.setDate(LocalDate.now().minusMonths(12).toString());
    }

    @Test
    void testSaveLoanSetsActiveAndSendsEmail() {
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        Loan saved = loanService.saveLoan(sampleLoan);

        assertEquals("Active", saved.getStatus());
        verify(loanRepository).save(sampleLoan);
        verify(emailService).sendEmail("ravi@example.com", "Ravi", "50000", sampleLoan.getDate());
    }

    @Test
    void testEditLoanUpdatesFields() {
        Loan updated = new Loan();
        updated.setName("Ravi Kumar");
        updated.setPhone("9999999999");
        updated.setAmount("60000");
        updated.setItem("Gold Chain");

        when(loanRepository.findById(1L)).thenReturn(Optional.of(sampleLoan));
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        Loan result = loanService.editLoan(1L, updated);

        assertEquals("Ravi Kumar", result.getName());
        assertEquals("9999999999", result.getPhone());
        assertEquals("60000", result.getAmount());
        assertEquals("Gold Chain", result.getItem());
    }

    @Test
    void testEditLoanThrowsWhenNotFound() {
        when(loanRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> loanService.editLoan(99L, sampleLoan));
    }

    @Test
    void testCloseLoanSetsClosedStatus() {
        Loan closeDetails = new Loan();
        closeDetails.setRepaymentDate("2026-11-28");
        closeDetails.setAmountPaid("55000");

        when(loanRepository.findById(1L)).thenReturn(Optional.of(sampleLoan));
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        Loan closed = loanService.closeLoan(1L, closeDetails);

        assertEquals("Closed", closed.getStatus());
        assertEquals("2026-11-28", closed.getRepaymentDate());
        assertEquals("55000", closed.getAmountPaid());
    }

    @Test
    void testGetExpiringLoansFiltersActiveOlderThan11Months() {
        Loan recentLoan = new Loan();
        recentLoan.setDate(LocalDate.now().minusMonths(2).toString());
        recentLoan.setStatus("Active");

        Loan closedOldLoan = new Loan();
        closedOldLoan.setDate(LocalDate.now().minusMonths(14).toString());
        closedOldLoan.setStatus("Closed");

        when(loanRepository.findAll()).thenReturn(List.of(sampleLoan, recentLoan, closedOldLoan));

        List<Loan> expiring = loanService.getExpiringLoans();

        assertEquals(1, expiring.size());
        assertEquals("Ravi", expiring.get(0).getName());
    }

    @Test
    void testSendReminderSendsEmailWhenPresent() {
        when(loanRepository.findById(1L)).thenReturn(Optional.of(sampleLoan));

        loanService.sendReminder(1L);

        verify(emailService).sendReminderEmail("ravi@example.com", "Ravi", "50000");
    }
}
