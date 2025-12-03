package org.example.repo;

import org.example.domain.User;
import org.example.dto.DuckFilterDTO;
import org.example.utils.paging.Page;
import org.example.utils.paging.Pageable;

public interface PagingRepo<E extends User> extends Repo<E> {
    Page<E> findAllOnPage(Pageable pageable);
    Page<E> findAllOnPage(Pageable pageable, DuckFilterDTO duckFilter);
}
