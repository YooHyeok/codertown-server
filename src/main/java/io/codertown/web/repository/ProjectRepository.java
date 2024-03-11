package io.codertown.web.repository;

import io.codertown.web.dto.JoinedProjectSimpleConvertDto;
import io.codertown.web.entity.project.Project;
import io.codertown.web.entity.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

//    @Query("SELECT NEW io.codertown.web.dto.JoinedProjectSimpleConvertDto(p, up, pp) FROM Project p " +
//            "LEFT JOIN fetch UserProject up ON (up.project.id = p.id) " +
//            "LEFT JOIN fetch ProjectPart pp ON (pp.id = up.projectPart.id) " +
//            "where up.projectUser = :loginUser")

    /**
     * 참여중인 프로젝트 조회 (마이페이지)
     * @param loginUser
     * @param pageRequest
     * @return
     */
    @Query("""
        SELECT NEW io.codertown.web.dto.JoinedProjectSimpleConvertDto(p, up, pp) FROM Project p 
        LEFT JOIN FETCH UserProject up ON (up.project.id = p.id) 
        LEFT JOIN FETCH ProjectPart pp ON (pp.id = up.projectPart.id) 
        WHERE up.projectUser = :loginUser
    """)
    Page<JoinedProjectSimpleConvertDto> findJoinedProject(@Param("loginUser") User loginUser, PageRequest pageRequest);

//    @Query("SELECT NEW io.codertown.web.dto.JoinedProjectSimpleConvertDto(p, up, pp) FROM Project p " +
//            "LEFT JOIN fetch UserProject up ON (up.project.id = p.id) " +
//            "LEFT JOIN fetch ProjectPart pp ON (pp.id = up.projectPart.id) " +
//            "where up.projectUser = :loginUser AND up.personalStatus = 'JOIN'")

    /**
     * 참여중인 프로젝트 조회 (갯수조회)
     * 갯수조회 용 이므로 Page객체가 필요 없다.
     * 추후 COUNT 쿼리로 리팩토링 해야한다.
     * @param loginUser
     * @return
     */
    @Query("""
        SELECT NEW io.codertown.web.dto.JoinedProjectSimpleConvertDto(p, up, pp) FROM Project p 
        LEFT JOIN FETCH UserProject up ON (up.project.id = p.id) 
        LEFT JOIN FETCH ProjectPart pp ON (pp.id = up.projectPart.id) 
        WHERE up.projectUser = :loginUser AND up.personalStatus = 'JOIN'
    """)
    List<JoinedProjectSimpleConvertDto> findJoinedProject(@Param("loginUser") User loginUser);

}
