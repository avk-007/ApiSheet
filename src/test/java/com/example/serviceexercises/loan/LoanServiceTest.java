//package com.example.serviceexercises.loan;
//
//import com.example.serviceexercises.loan.dto.LoanRequest;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.Mockito;
//import org.springframework.context.ApplicationEventPublisher;
//
//import java.math.BigDecimal;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.Mockito.any;
//import static org.mockito.Mockito.verify;
//
//public class LoanServiceTest {
//    private LoanRepository repo;
//    private ApplicationEventPublisher events;
//    private LoanService service;
//
//    @BeforeEach
//    void setup() {
//        repo = Mockito.mock(LoanRepository.class);
//        events = Mockito.mock(ApplicationEventPublisher.class);
//        service = new LoanService(repo, events);
//    }
//
//    @Test
//    void applySuccess() {
//        LoanRequest req = new LoanRequest();
//        req.setUserId(1L);
//        req.setAge(30);
//        req.setSalary(BigDecimal.valueOf(50000));
//        req.setAmount(BigDecimal.valueOf(100000));
//        var app = service.apply(req);
//        assertEquals("PENDING_APPROVAL", app.getStatus());
//        verify(repo).save(any(LoanApplication.class));
//        verify(events).publishEvent(any());
//    }
//
//    @Test
//    void salaryTooLow() {
//        LoanRequest req = new LoanRequest();
//        req.setUserId(1L);
//        req.setAge(30);
//        req.setSalary(BigDecimal.valueOf(20000));
//        req.setAmount(BigDecimal.valueOf(10000));
//        assertThrows(RuntimeException.class, () -> service.apply(req));
//    }
//}
