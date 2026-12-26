package com.taskflow.api.repository;
import com.taskflow.api.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.Set;

public interface TagRepository extends JpaRepository<Tag, Long> {
    Optional<Tag> findByUserIdAndName(Long userId, String name);
    Set<Tag> findByUserIdAndNameIn(Long userId, Set<String> names);
}
