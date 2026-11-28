package com.devcore.medup.repositories;

import com.devcore.medup.entities.Comments;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;


@Repository
public interface CommentsRepository extends JpaRepository<Comments, UUID> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select c from Comments c where c.commentsId = :id")
    java.util.Optional<Comments> lockById(@org.springframework.data.repository.query.Param("id") UUID id);


    
}
