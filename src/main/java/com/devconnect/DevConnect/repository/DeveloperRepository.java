package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // ─── Methods Inherited from JpaRepository ────────────────────
    // save, findById, findAll, existsById, deleteById, count ...

    // ─── Derived Query Methods ────────────────────────────────────

    /** SELECT * FROM developers WHERE developer_email = ? */
    Optional<Developer> findByEmail(String email);

    /** Duplicate check on create: is the email OR phone number already used? */
    boolean existsByEmailOrPhoneNumber(String email, String phoneNumber);

    /** Duplicate checks on update: used by a developer OTHER than this one? */
    boolean existsByEmailAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    // ─── Custom JPQL ──────────────────────────────────────────────

    /**
     * Skill-based search. JPQL uses entity and field names (Developer, skills, name),
     * not table/column names. DISTINCT stops a developer from appearing twice
     * when the join produces several matching rows.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> getDeveloperBySkill(@Param("skillName") String skill);
}
