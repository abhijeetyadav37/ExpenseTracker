package com.codec.expensetracker.service;

import com.codec.expensetracker.dto.TransactionRequest;
import com.codec.expensetracker.dto.TransactionResponse;
import com.codec.expensetracker.exception.NotFoundException;
import com.codec.expensetracker.model.Category;
import com.codec.expensetracker.model.Transaction;
import com.codec.expensetracker.model.TransactionType;
import com.codec.expensetracker.repository.CategoryRepository;
import com.codec.expensetracker.repository.TransactionRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    public TransactionService(TransactionRepository transactionRepository, CategoryRepository categoryRepository) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<TransactionResponse> search(TransactionType type, Long categoryId, LocalDate from, LocalDate to) {
        Specification<Transaction> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.<LocalDate>get("transactionDate"), from));
            }
            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.<LocalDate>get("transactionDate"), to));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Sort sort = Sort.by(Sort.Direction.DESC, "transactionDate").and(Sort.by(Sort.Direction.DESC, "id"));
        return transactionRepository.findAll(spec, sort).stream().map(this::toResponse).toList();
    }

    public TransactionResponse get(Long id) {
        return toResponse(find(id));
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        Transaction transaction = new Transaction();
        apply(transaction, request);
        return toResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponse update(Long id, TransactionRequest request) {
        Transaction transaction = find(id);
        apply(transaction, request);
        return toResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public void delete(Long id) {
        transactionRepository.delete(find(id));
    }

    private Transaction find(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Transaction " + id + " not found"));
    }

    private void apply(Transaction transaction, TransactionRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new NotFoundException("Category " + request.categoryId() + " not found"));
        transaction.setTitle(request.title().trim());
        transaction.setAmount(request.amount().setScale(2, RoundingMode.HALF_UP));
        transaction.setType(request.type());
        transaction.setTransactionDate(request.date());
        transaction.setNotes(request.notes() == null || request.notes().isBlank() ? null : request.notes().trim());
        transaction.setCategory(category);
    }

    private TransactionResponse toResponse(Transaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getTitle(),
                t.getAmount(),
                t.getType(),
                t.getTransactionDate(),
                t.getCategory().getId(),
                t.getCategory().getName(),
                t.getNotes());
    }
}
