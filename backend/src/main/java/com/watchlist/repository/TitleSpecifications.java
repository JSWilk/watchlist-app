package com.watchlist.repository;

import com.watchlist.entity.ListEntry;
import com.watchlist.entity.Title;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

public class TitleSpecifications {

    private TitleSpecifications() {
    }

    public static Specification<Title> category(String category) {
        return (root, query, cb) -> (category == null || category.isBlank())
                ? null
                : cb.equal(root.get("category"), category);
    }

    public static Specification<Title> watched(Boolean watched) {
        return (root, query, cb) -> watched == null ? null : cb.equal(root.get("watched"), watched);
    }

    public static Specification<Title> nameContains(String search) {
        return (root, query, cb) -> (search == null || search.isBlank())
                ? null
                : cb.like(cb.lower(root.get("name")), "%" + search.toLowerCase() + "%");
    }

    public static Specification<Title> lengthBetween(Integer min, Integer max) {
        return (root, query, cb) -> {
            if (min == null && max == null) {
                return null;
            }
            if (min != null && max != null) {
                return cb.between(root.get("lengthMinutes"), min, max);
            }
            return min != null
                    ? cb.greaterThanOrEqualTo(root.get("lengthMinutes"), min)
                    : cb.lessThanOrEqualTo(root.get("lengthMinutes"), max);
        };
    }

    public static Specification<Title> inList(Long listId) {
        return (root, query, cb) -> {
            if (listId == null) {
                return null;
            }
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<ListEntry> listEntryRoot = subquery.from(ListEntry.class);
            subquery.select(listEntryRoot.get("title").get("id"))
                    .where(cb.equal(listEntryRoot.get("watchlist").get("id"), listId));
            return root.get("id").in(subquery);
        };
    }
}
