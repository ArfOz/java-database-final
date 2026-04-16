package com.project.code.Repo;

import com.project.code.Model.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StoreRepository extends JpaRepository<Store, Long> {

    public Optional<Store> findById(Long id);


    @Query("SELECT s FROM STORE s where lower(s.name) LIKE LOWER(CONCAT('%', name, '%'))")
    public List<Store> findBySubName(String name);


}
