package com.team.task_manager.repository.tag;

import static com.team.task_manager.jooq.generated.Tables.TAGS;
import static com.team.task_manager.jooq.generated.Tables.TASK_MEMBERS;
import static com.team.task_manager.jooq.generated.Tables.TASK_TAGS;
import static org.jooq.Records.mapping;

import com.team.task_manager.repository.tag.entity.TagDto;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class JooqTagRepository implements TagRepository {
    private final DSLContext dsl;

    @Override
    public List<TagDto> findAll(
            Long userId
    ) {
        return dsl.select(TAGS.ID, TAGS.NAME, TAGS.OWNER_USER_ID)
                .from(TAGS)
                .where(TAGS.OWNER_USER_ID.isNull())
                .or(TAGS.OWNER_USER_ID.eq(userId))
                .orderBy(TAGS.ID)
                .fetch(mapping(TagDto::new));
    }

    @Override
    public List<TagDto> findVisible(
            Long userId
    ) {
        return dsl.select(TAGS.ID, TAGS.NAME, TAGS.OWNER_USER_ID)
                .from(TAGS)
                .where(TAGS.OWNER_USER_ID.isNull())
                .or(TAGS.OWNER_USER_ID.eq(userId))
                .orExists(
                        dsl.selectOne()
                                .from(TASK_TAGS)
                                .join(TASK_MEMBERS)
                                .on(TASK_MEMBERS.TASK_ID.eq(TASK_TAGS.TASK_ID))
                                .where(TASK_TAGS.TAG_ID.eq(TAGS.ID))
                                .and(TASK_MEMBERS.USER_ID.eq(userId))
                )
                .orderBy(TAGS.ID)
                .fetch(mapping(TagDto::new));
    }

    @Override
    public Optional<TagDto> findById(
            Long tagId
    ) {
        return dsl.select(TAGS.ID, TAGS.NAME, TAGS.OWNER_USER_ID)
                .from(TAGS)
                .where(TAGS.ID.eq(tagId))
                .fetchOptional(mapping(TagDto::new));
    }
}
