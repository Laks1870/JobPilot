package com.example.jobpilot.repository;

import com.example.jobpilot.entities.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByActiveTrue();
    List<Job> findByRemoteAndActiveTrue(boolean remote);
    List<Job> findByLocationIgnoreCaseAndActiveTrue(String location);
    List<Job> findByRemoteAndLocationIgnoreCaseAndActiveTrue(boolean remote, String location);
}
