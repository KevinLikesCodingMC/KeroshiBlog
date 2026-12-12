package org.keroshi.keroshiblog.repository;

import org.keroshi.keroshiblog.domain.InviteCode;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InviteCodeRepository extends JpaRepository<InviteCode, String> {
	@EntityGraph(attributePaths = "usedBy")
	List<InviteCode> findAllByOrderByCreateTimeDescCodeAsc();
}
