package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ─── Derived Query Methods ────────────────────────────────────

    /** Duplicate rule: one owner cannot have two projects with the same title. */
    boolean existsByProjectTitleIgnoreCaseAndOwner_DeveloperId(String projectTitle, Long ownerId);

    /** Same check on update, ignoring the project being updated. */
    boolean existsByProjectTitleIgnoreCaseAndOwner_DeveloperIdAndProjectIdNot(
            String projectTitle, Long ownerId, Long projectId);

    // ─── Custom JPQL ──────────────────────────────────────────────

    /** Projects whose tech stack contains the given skill (case-insensitive). */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s " +
            "WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findByTechStackSkill(@Param("skillName") String skill);

    /**
     * Projects a developer is involved in: projects they own, plus projects
     * where they appear in project_members. LEFT JOIN keeps owned projects
     * that have no members; DISTINCT removes duplicates.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId " +
            "OR m.developer.developerId = :developerId")
    List<Project> findAllByDeveloperId(@Param("developerId") Long developerId);
}
