package bankapp.repository;

import java.util.Optional;

public interface CrudRepository<T, ID> {

    Optional<T> findById(ID id);

    T update(T entity);

    void deleteById(ID id);
}