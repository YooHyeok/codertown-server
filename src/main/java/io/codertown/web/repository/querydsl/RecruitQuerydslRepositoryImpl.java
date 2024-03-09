package io.codertown.web.repository.querydsl;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import io.codertown.web.entity.recruit.Cokkiri;
import io.codertown.web.entity.recruit.Mammoth;
import io.codertown.web.entity.recruit.QRecruit;
import io.codertown.web.entity.recruit.Recruit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.support.QuerydslRepositorySupport;
import org.springframework.data.support.PageableExecutionUtils;

import java.util.List;
import java.util.function.LongSupplier;

public class RecruitQuerydslRepositoryImpl extends QuerydslRepositorySupport implements RecruitQuerydslRepository {

    /**
     * 의존성 주입
     * QuerydslRepositorySupport에 대한 주입 추가 (super)
     * -> EntityManager와 querydsl 유틸리티를 함께 사용할 수 있다.
     */
    private final JPAQueryFactory queryFactory;
    public RecruitQuerydslRepositoryImpl(JPAQueryFactory queryFactory) {
        super(Recruit.class);
        this.queryFactory = queryFactory;
    }

    @Override
    public Page<Recruit> findByType(String dType, Pageable pageable, String keyword, String loginId, String url) {
        QRecruit recruit = QRecruit.recruit;
        /**
         *  and연산자로 묶기위한 최상위 BooleanExpression
         *  전체조회시 dType이 null일 경우 무시하기위함.
         */
        BooleanExpression  baseCondition = recruit.status.eq(false);

        /* 현재 페이지가 마이페이지라면 로그인된 ID로 조회
        마이페이지가 아니라면 로그인 ID와 상관없이 전체 조회. */
        if (url!=null && !url.equals("null") && !url.isBlank() && !url.isEmpty()) { // 문자열이 존재할때
            if (url.equals("myPost")) {
                /* 나의 게시글 / 일반 조회 - 로그인아이디 파라미터 여부 */
                if (!loginId.isBlank()) { /* 공백이 아니라면 and 조건 추가 */
                    baseCondition = baseCondition.and(recruit.recruitUser.email.eq(loginId));
                }
            }
        }

        /* 메인, 나의게시글 (코끼리/맘모스/전체) dType 조건 */
        BooleanExpression dTypeCondition = switch (dType) {
            case "Cokkiri" -> recruit.instanceOf(Cokkiri.class);
            case "Mammoth" -> recruit.instanceOf(Mammoth.class);
            default -> null;
        };
        baseCondition = baseCondition.and(dTypeCondition);

        /* 검색 키워드 조건 */
        if (!keyword.isBlank()) {
            BooleanExpression searchByKeword =
            recruit.title.like("%" + keyword + "%")
                         .or(recruit.recruitUser.nickname.like("%" + keyword + "%"))
                         .or(recruit.content.notLike("%<p><img src=\"%" + keyword + "%</img><p>%")
                                            .and(recruit.content.like("%" + keyword + "%"))
                         );
            baseCondition = baseCondition.and(searchByKeword);
        }
        
        /* 실제 QueryDSL 적용 */
        List<Recruit> content = queryFactory.selectFrom(recruit)
                .leftJoin(recruit.recruitUser).fetchJoin()
//                .where(dTypeCondition, recruit.status.eq(false) , searchByLeword)
                .where(baseCondition)
                .orderBy(recruit.id.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
        JPAQuery<Recruit> countQuery = queryFactory
                .selectFrom(recruit)
                .where(baseCondition)
                .orderBy(recruit.id.desc());
        return PageableExecutionUtils.getPage(content, pageable, new LongSupplier(){
            @Override
            public long getAsLong() {
                return countQuery.fetchCount();
            }
        });
    }
}
