package com.codec.expensetracker.repository;

import com.codec.expensetracker.dto.CategoryTotal;
import com.codec.expensetracker.model.Transaction;
import com.codec.expensetracker.model.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {

    boolean existsByCategoryId(Long categoryId);

    long countByTransactionDateBetween(LocalDate from, LocalDate to);

    List<Transaction> findByTransactionDateBetween(LocalDate from, LocalDate to);

    @Query("select sum(t.amount) from Transaction t "
            + "where t.type = :type and t.transactionDate between :from and :to")
    BigDecimal sumByType(@Param("type") TransactionType type,
                         @Param("from") LocalDate from,
                         @Param("to") LocalDate to);

    @Query("select new com.codec.expensetracker.dto.CategoryTotal(c.name, sum(t.amount)) "
            + "from Transaction t join t.category c "
            + "where t.type = :type and t.transactionDate between :from and :to "
            + "group by c.name order by sum(t.amount) desc")
    List<CategoryTotal> totalsByCategory(@Param("type") TransactionType type,
                                         @Param("from") LocalDate from,
                                         @Param("to") LocalDate to);
}
