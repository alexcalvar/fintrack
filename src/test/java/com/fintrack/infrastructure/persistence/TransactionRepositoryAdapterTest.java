package com.fintrack.infrastructure.persistence;

import com.fintrack.domain.model.category.Category;
import com.fintrack.domain.model.image.ImageUpload;
import com.fintrack.domain.model.image.ImageUploadStatus;
import com.fintrack.domain.model.transaction.Transaction;
import com.fintrack.domain.model.transaction.TransactionSource;
import com.fintrack.domain.model.transaction.TransactionType;
import com.fintrack.domain.query.PageQuery;
import com.fintrack.domain.query.TransactionFilter;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(TransactionRepositoryAdapter.class)
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TransactionRepositoryAdapterTest {

    @Autowired TransactionRepositoryAdapter adapter;
    @Autowired EntityManager em;

    private Transaction tx(String date, String amount, TransactionType type, Category category, ImageUpload upload) {
        Transaction t = new Transaction(LocalDate.parse(date), new BigDecimal(amount), "x", type,
                upload == null ? TransactionSource.MANUAL : TransactionSource.IMAGE);
        t.setCategory(category);
        t.setImageUpload(upload);
        em.persist(t);
        return t;
    }

    private Category category(String name) {
        return em.createQuery("select c from Category c where c.name = :n", Category.class)
                .setParameter("n", name).getSingleResult();
    }

    @Test
    void filtersPaginatesAndLoadsRelations() {
        Category ocio = category("Ocio");
        Category hogar = category("Hogar");
        ImageUpload upload = new ImageUpload("a.png", "OPENAI", ImageUploadStatus.SUCCESS);
        em.persist(upload);
        tx("2026-10-01", "10", TransactionType.EXPENSE, ocio, upload);
        tx("2026-10-15", "20", TransactionType.EXPENSE, hogar, null);
        Transaction latest = tx("2026-11-02", "30", TransactionType.INCOME, null, null);
        tx("2026-10-20", "5", TransactionType.EXPENSE, ocio, null);
        em.flush();
        em.clear();

        // paginación y orden: fecha descendente
        var all = adapter.findAll(new TransactionFilter(null, null, null, null), new PageQuery(0, 3));
        assertThat(all.totalElements()).isEqualTo(4);
        assertThat(all.content()).hasSize(3);
        assertThat(all.content().get(0).getId()).isEqualTo(latest.getId());
        assertThat(all.totalPages()).isEqualTo(2);

        // rango de fechas
        var october = adapter.findAll(
                new TransactionFilter(null, null, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)),
                new PageQuery(0, 20));
        assertThat(october.totalElements()).isEqualTo(3);

        // tipo + categoría (sin distinguir mayúsculas)
        var ocioExpenses = adapter.findAll(
                new TransactionFilter(TransactionType.EXPENSE, "ocio", null, null), new PageQuery(0, 20));
        assertThat(ocioExpenses.totalElements()).isEqualTo(2);

        // categoría inexistente: lista vacía
        assertThat(adapter.findAll(new TransactionFilter(null, "nope", null, null), new PageQuery(0, 20))
                .totalElements()).isZero();

        // la categoría llega cargada aunque la sesión ya no exista
        em.clear();
        var page = adapter.findAll(new TransactionFilter(null, null, null, null), new PageQuery(0, 20));
        em.clear();
        page.content().stream().filter(t -> t.getCategory() != null)
                .forEach(t -> assertThat(t.getCategory().getName()).isNotBlank());

        // detalle: categoría e imagen cargadas
        Long withImage = october.content().stream()
                .filter(t -> t.getImageUpload() != null).findFirst().orElseThrow().getId();
        em.clear();
        var detail = adapter.findById(withImage).orElseThrow();
        em.clear();
        assertThat(detail.getImageUpload().getFilename()).isEqualTo("a.png");
        assertThat(adapter.findById(999L)).isEmpty();
    }
}
