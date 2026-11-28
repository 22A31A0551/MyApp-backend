package com.example.loanbackend.controller;

import com.example.loanbackend.model.Loan;
import com.example.loanbackend.service.LoanService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanControllerTest {

    @Mock
    private LoanService loanService;

    @InjectMocks
    private LoanController loanController;

    @Test
    void testGetAllLoansDelegatesToService() {
        Loan loan = new Loan();
        loan.setName("Ravi");
        when(loanService.getAllLoans()).thenReturn(List.of(loan));

        List<Loan> result = loanController.getAllLoans();

        assertEquals(1, result.size());
        assertEquals("Ravi", result.get(0).getName());
        verify(loanService).getAllLoans();
    }

    @Test
    void testDeleteLoanDelegatesToService() {
        String response = loanController.deleteLoan(1L);

        assertEquals("Loan deleted successfully", response);
        verify(loanService).deleteLoan(1L);
    }

    @Test
    void testSendReminderDelegatesToService() {
        ResponseEntity<String> response = loanController.sendReminder(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Email sent successfully", response.getBody());
        verify(loanService).sendReminder(1L);
    }
}
