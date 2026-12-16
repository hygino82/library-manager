package br.dev.hygino.controllers;

import br.dev.hygino.dto.*;
import br.dev.hygino.projections.LoanDetailsProjection;
import br.dev.hygino.services.BookLoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/v1/loan")
@Tag(name = "Empréstimos", description = "Operações relacionadas ao empréstimo de livros")
public class BookLoanController {

    private final BookLoanService service;

    public BookLoanController(BookLoanService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Buscar empréstimos de livros", description = "Busca paginada de empréstimos de livros")
    public ResponseEntity<Page<BookLoanReportDto>> findAllLoans(
            @ParameterObject Pageable pageable) {

        final Page<BookLoanReportDto> res = service.findAllLoans(pageable);
        return ResponseEntity.ok(res);
    }

    @PostMapping
    @Operation(summary = "Emprestar livro", description = "Realiza o empréstimo de um livro")
    public ResponseEntity<?> insert(@RequestBody @Valid RequestLoanDto dto) {
        try {
            final ResponseBookLoanDto res = service.insertUsingIds(dto);
            return ResponseEntity.ok(res);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PatchMapping("return/{bookId}")
    @Operation(summary = "Devolver livro", description = "Realiza a devolução de um livro")
    public ResponseEntity<?> returnBook(@PathVariable UUID bookId) {
        final ResponseBookLoanDto result = service.returnBook(bookId);
        return ResponseEntity.ok(result);
    }

    @PatchMapping("renew/{bookId}")
    @Operation(summary = "Renovar livro", description = "Realiza a renovação de um livro")
    public ResponseEntity<?> renewBook(@PathVariable UUID bookId) {
        final ResponseBookLoanDto result = service.renewBook(bookId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findLoanById(@PathVariable UUID id) {
        final ResponseBookLoanDto res = service.findLoanById(id);
        return ResponseEntity.ok(res);
    }

    @PostMapping("optional")
    @Operation(summary = "Emprestar livro", description = "Realiza o empréstimo de um livro com email e código pessoal")
    public ResponseEntity<?> borrowBookByEmailAndPersonalCode(@RequestBody @Valid RequestLoanWithEmailAndCodeDto dto) {
        try {
            final ResponseBookLoanDto res = service.insertUsingEmailAndCode(dto);
            return ResponseEntity.ok(res);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("active")
    public ResponseEntity<List<LoanDetailsProjection>> getActiveLoans() {
        List<LoanDetailsProjection> result = service.findActiveLoans();
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{loanId}")
    @Operation(summary = "Devolver livro", description = "Realiza a devolução de um livro")
    public ResponseEntity<BookLoanReportDto> returnedLoan(@PathVariable UUID loanId) {
        final var result = service.returnLoan(loanId);
        return ResponseEntity.ok(result);
    }
}
